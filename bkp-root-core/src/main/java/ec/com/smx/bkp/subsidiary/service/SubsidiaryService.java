package ec.com.smx.bkp.subsidiary.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.enterprise.repository.IEnterpriseRepository;
import ec.com.smx.bkp.subsidiary.entity.SubsidiaryEntity;
import ec.com.smx.bkp.subsidiary.repository.ISubsidiaryRepository;
import ec.com.smx.bkp.vo.subsidiary.SubsidiaryCreateRequest;
import ec.com.smx.bkp.vo.subsidiary.SubsidiaryUpdateRequest;
import ec.com.smx.bkp.vo.subsidiary.SubsidiaryResponse;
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
public class SubsidiaryService extends BaseService<SubsidiaryEntity, ISubsidiaryRepository> implements ISubsidiaryService {
    private final IEnterpriseRepository enterprises;
    private final CatalogDependencyGuard guard;
    public SubsidiaryService(ISubsidiaryRepository repository, IEnterpriseRepository enterprises, CatalogDependencyGuard guard) {
        super(repository);
        this.enterprises = enterprises;
        this.guard = guard;
    }
    @Override public Page<SubsidiaryResponse> list(CatalogContext context, UUID enterpriseId, Pageable pageable) {
        return repository.findActiveByEnterprise(enterpriseId, pageable).map(this::response);
    }
    @Override public SubsidiaryResponse get(CatalogContext context, UUID id) { return response(find(id)); }
    @Override @Transactional
    public SubsidiaryResponse create(CatalogContext context, SubsidiaryCreateRequest request) {
        var enterprise = enterprises.findGlobalActiveById(request.enterpriseId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid enterprise reference"));
        guard.lockActiveReferences(enterprise);
        SubsidiaryEntity entity = new SubsidiaryEntity();
        entity.setEnterprise(enterprise);
        apply(entity, request.code(), request.name());
        CorporateAudit.created(entity, context, Instant.now());
        repository.save(entity);
        repository.flush();
        return response(entity);
    }
    @Override @Transactional
    public SubsidiaryResponse update(CatalogContext context, UUID id, SubsidiaryUpdateRequest request) {
        SubsidiaryEntity entity = find(id);
        checkVersion(entity, request.version());
        apply(entity, request.code(), request.name());
        CorporateAudit.modified(entity, context, Instant.now());
        repository.update(entity);
        repository.flush();
        return response(entity);
    }
    @Override @Transactional
    public void deactivate(CatalogContext context, UUID id, Integer version) {
        SubsidiaryEntity entity = find(id);
        guard.lockParent(entity);
        checkVersion(entity, version);
        guard.assertNoActiveDependents(entity);
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now());
        repository.update(entity);
        repository.flush();
    }
    private SubsidiaryEntity find(UUID id) {
        return repository.findActive(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subsidiary not found"));
    }
    private void checkVersion(SubsidiaryEntity entity, Integer version) {
        if (version == null || !Objects.equals(version, entity.getVersion()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Subsidiary was modified; reload and retry");
    }
    private void apply(SubsidiaryEntity entity, String code, String name) {
        entity.setCode(code.trim());
        entity.setName(name.trim());
    }
    private SubsidiaryResponse response(SubsidiaryEntity entity) {
        return new SubsidiaryResponse(entity.getId(), entity.getEnterprise().getId(), entity.getVersion(),
                entity.getCode(), entity.getName(), CorporateAudit.response(entity));
    }
}
