package ec.com.smx.bkp.role.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.common.service.AuthorizationTransactionLock;
import ec.com.smx.bkp.role.entity.UserRoleAssignmentEntity;
import ec.com.smx.bkp.role.repository.IRoleRepository;
import ec.com.smx.bkp.role.repository.IUserRoleAssignmentRepository;
import ec.com.smx.bkp.user.repository.IUserRepository;
import ec.com.smx.bkp.subsidiary.entity.SubsidiaryEntity;
import ec.com.smx.bkp.subsidiary.repository.ISubsidiaryRepository;
import ec.com.smx.bkp.vo.role.RoleScope;
import ec.com.smx.bkp.vo.role.UserRoleAssignmentCreateRequest;
import ec.com.smx.bkp.vo.role.UserRoleAssignmentResponse;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class UserRoleAssignmentService implements IUserRoleAssignmentService {
    private final IUserRoleAssignmentRepository assignments;
    private final IUserRepository users;
    private final IRoleRepository roles;
    private final CatalogDependencyGuard guard;
    private final AuthorizationTransactionLock transactionLock;
    private final ISubsidiaryRepository subsidiaries;
    public UserRoleAssignmentService(IUserRoleAssignmentRepository assignments, IUserRepository users,
            IRoleRepository roles, CatalogDependencyGuard guard, AuthorizationTransactionLock transactionLock,
            ISubsidiaryRepository subsidiaries) {
        this.assignments = assignments; this.users = users; this.roles = roles; this.guard = guard;
        this.transactionLock = transactionLock;
        this.subsidiaries = subsidiaries;
    }
    @Override public Page<UserRoleAssignmentResponse> list(CatalogContext context, UUID userId, Pageable page) {
        users.findActiveById(userId, null).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "User not found"));
        return assignments.findActiveByUser(userId, page).map(this::response);
    }
    @Override @Transactional
    public UserRoleAssignmentResponse create(CatalogContext context, UUID userId, UserRoleAssignmentCreateRequest request) {
        transactionLock.lockForAuthorizationChange();
        var user = users.findActiveById(userId, null).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "User not found"));
        var role = roles.findActiveById(request.roleId(), null).orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "Invalid role"));
        if (request.scope() == null || (request.scope() == RoleScope.ENTERPRISE && request.subsidiaryId() != null)
                || (request.scope() == RoleScope.SUBSIDIARY && request.subsidiaryId() == null))
            throw error(HttpStatus.BAD_REQUEST, "Invalid role scope");
        SubsidiaryEntity subsidiary = request.subsidiaryId() == null ? null : subsidiaries.findActive(request.subsidiaryId())
                .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "Invalid subsidiary"));
        guard.lockActiveReferences(user, role, subsidiary);
        if (subsidiary != null && !subsidiary.getEnterprise().getId().equals(role.getEnterprise().getId()))
            throw error(HttpStatus.BAD_REQUEST, "Subsidiary does not belong to the role enterprise");
        if (assignments.existsActive(userId, role.getId(), request.scope(), request.subsidiaryId()))
            throw error(HttpStatus.CONFLICT, "Role already assigned for this scope");
        var entity = new UserRoleAssignmentEntity();
        entity.setUser(user); entity.setRole(role);
        entity.setScope(request.scope()); entity.setSubsidiary(subsidiary);
        CorporateAudit.created(entity, context, Instant.now());
        assignments.save(entity); assignments.flush();
        return response(entity);
    }
    @Override @Transactional
    public void deactivate(CatalogContext context, UUID userId, UUID id, Integer version) {
        transactionLock.lockForAuthorizationChange();
        var entity = assignments.findActive(userId, id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Assignment not found"));
        guard.lockActiveReferences(entity.getUser(), entity.getRole());
        // Refresh after locking the parents so a concurrent revocation cannot be overwritten.
        guard.lockParent(entity);
        if (version == null || !Objects.equals(version, entity.getVersion())) throw error(HttpStatus.CONFLICT, "Assignment was modified");
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now());
        assignments.flush();
    }
    private UserRoleAssignmentResponse response(UserRoleAssignmentEntity entity) {
        return new UserRoleAssignmentResponse(entity.getId(), entity.getUser().getId(), entity.getRole().getId(),
                entity.getRole().getEnterprise().getId(), entity.getScope(),
                entity.getSubsidiary() == null ? null : entity.getSubsidiary().getId(), entity.getVersion(), CorporateAudit.response(entity));
    }
    private ResponseStatusException error(HttpStatus status, String message) { return new ResponseStatusException(status, message); }
}
