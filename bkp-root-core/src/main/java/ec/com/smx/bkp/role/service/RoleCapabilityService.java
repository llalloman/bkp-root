package ec.com.smx.bkp.role.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.common.service.AuthorizationTransactionLock;
import ec.com.smx.bkp.role.entity.RoleCapabilityEntity;
import ec.com.smx.bkp.role.entity.RoleEntity;
import ec.com.smx.bkp.role.repository.IRoleCapabilityRepository;
import ec.com.smx.bkp.role.repository.IRoleRepository;
import ec.com.smx.bkp.vo.role.RoleCapabilityCreateRequest;
import ec.com.smx.bkp.vo.role.RoleCapabilityResponse;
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
public class RoleCapabilityService implements IRoleCapabilityService {
    private final IRoleCapabilityRepository capabilities;
    private final IRoleRepository roles;
    private final CatalogDependencyGuard guard;
    private final AuthorizationTransactionLock transactionLock;
    public RoleCapabilityService(IRoleCapabilityRepository capabilities, IRoleRepository roles, CatalogDependencyGuard guard,
            AuthorizationTransactionLock transactionLock) {
        this.capabilities = capabilities;
        this.roles = roles;
        this.guard = guard;
        this.transactionLock = transactionLock;
    }
    @Override public Page<RoleCapabilityResponse> list(CatalogContext context, UUID roleId, Pageable page) {
        findRole(roleId);
        return capabilities.findActiveByRole(roleId, page).map(this::response);
    }
    @Override @Transactional
    public RoleCapabilityResponse create(CatalogContext context, UUID roleId, RoleCapabilityCreateRequest request) {
        transactionLock.lockForAuthorizationChange();
        RoleEntity role = findRole(roleId);
        guard.lockParent(role);
        if (capabilities.existsActive(roleId, request.capability()))
            throw error(HttpStatus.CONFLICT, "Capability already assigned");
        RoleCapabilityEntity entity = new RoleCapabilityEntity();
        entity.setRole(role);
        entity.setCapability(request.capability());
        CorporateAudit.created(entity, context, Instant.now());
        capabilities.save(entity);
        capabilities.flush();
        return response(entity);
    }
    @Override @Transactional
    public void deactivate(CatalogContext context, UUID roleId, UUID id, Integer version) {
        transactionLock.lockForAuthorizationChange();
        RoleEntity role = findRole(roleId);
        guard.lockParent(role);
        RoleCapabilityEntity entity = capabilities.findActive(roleId, id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Capability assignment not found"));
        guard.lockParent(entity);
        if (version == null || !Objects.equals(version, entity.getVersion()))
            throw error(HttpStatus.CONFLICT, "Capability assignment was modified");
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now());
        capabilities.flush();
    }
    private RoleEntity findRole(UUID id) {
        return roles.findActiveById(id, null).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Role not found"));
    }
    private RoleCapabilityResponse response(RoleCapabilityEntity entity) {
        return new RoleCapabilityResponse(entity.getId(), entity.getRole().getId(), entity.getRole().getEnterprise().getId(),
                entity.getCapability(), entity.getVersion(), CorporateAudit.response(entity));
    }
    private ResponseStatusException error(HttpStatus status, String message) { return new ResponseStatusException(status, message); }
}
