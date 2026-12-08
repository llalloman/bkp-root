package ec.com.smx.bkp.role.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.enterprise.repository.IEnterpriseRepository;
import ec.com.smx.bkp.role.entity.RoleEntity;
import ec.com.smx.bkp.role.repository.IRoleRepository;
import ec.com.smx.bkp.vo.role.RoleCreateRequest;
import ec.com.smx.bkp.vo.role.RoleResponse;
import ec.com.smx.bkp.vo.role.RoleUpdateRequest;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Role use cases with corporate auditing, UUID keys and optimistic locking. */
@Service
@Transactional(readOnly = true)
public class RoleService extends BaseService<RoleEntity, IRoleRepository> implements IRoleService {
    private final IEnterpriseRepository enterpriseRepository;
    private final CatalogDependencyGuard dependencyGuard;
    private final Clock clock;

    @Autowired
    public RoleService(IRoleRepository repository, IEnterpriseRepository enterpriseRepository, CatalogDependencyGuard dependencyGuard) {
        this(repository, enterpriseRepository, dependencyGuard, Clock.systemUTC());
    }

    RoleService(IRoleRepository repository, IEnterpriseRepository enterpriseRepository, CatalogDependencyGuard dependencyGuard, Clock clock) {
        super(repository);
        this.dependencyGuard = dependencyGuard;
        this.enterpriseRepository = enterpriseRepository;
        this.clock = clock;
    }

    @Override
    public Page<RoleResponse> list(CatalogContext context, Pageable pageable) {
        return repository.findActive(context.companyCode(), pageable).map(this::toResponse);
    }

    @Override
    public RoleResponse get(CatalogContext context, UUID id) {
        return toResponse(find(context, id));
    }

    @Override
    @Transactional
    public RoleResponse create(CatalogContext context, RoleCreateRequest request) {
        RoleEntity entity = new RoleEntity();
        entity.setRoleName(request.roleName());
        setEnterprise(entity, context, request.enterpriseId());
        CorporateAudit.created(entity, context, Instant.now(clock));
        repository.save(entity);
        return toResponse(entity);
    }

    @Override
    @Transactional
    public RoleResponse update(CatalogContext context, UUID id, RoleUpdateRequest request) {
        RoleEntity entity = find(context, id);
        dependencyGuard.lockParent(entity);
        checkVersion(entity, request.version());
        dependencyGuard.assertNoActiveDependents(entity);
        entity.setRoleName(request.roleName());
        setEnterprise(entity, context, request.enterpriseId());
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
        repository.flush();
        return toResponse(entity);
    }

    @Override
    @Transactional
    public void deactivate(CatalogContext context, UUID id, Integer version) {
        RoleEntity entity = find(context, id);
        dependencyGuard.lockParent(entity);
        checkVersion(entity, version);
        dependencyGuard.assertNoActiveDependents(entity);
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
    }

    private void setEnterprise(RoleEntity entity, CatalogContext context, UUID enterpriseId) {
        entity.setEnterprise(enterpriseRepository.findGlobalActiveById(enterpriseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid enterprise reference")));
        dependencyGuard.lockActiveReferences(entity.getEnterprise());
    }

    private RoleEntity find(CatalogContext context, UUID id) {
        return repository.findActiveById(id, context.companyCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found"));
    }

    private void checkVersion(RoleEntity entity, Integer requestedVersion) {
        if (requestedVersion == null || !Objects.equals(entity.getVersion(), requestedVersion)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Role was modified; reload and retry");
        }
    }

    private RoleResponse toResponse(RoleEntity entity) {
        return new RoleResponse(entity.getId(), entity.getVersion(), entity.getRoleName(),
                entity.getEnterprise().getId(), CorporateAudit.response(entity));
    }
}
