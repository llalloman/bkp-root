package ec.com.smx.bkp.format.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.enterprise.repository.IEnterpriseRepository;
import ec.com.smx.bkp.format.entity.FormatEntity;
import ec.com.smx.bkp.format.repository.IFormatRepository;
import ec.com.smx.bkp.subsidiary.repository.ISubsidiaryRepository;
import ec.com.smx.bkp.vo.format.FormatCreateRequest;
import ec.com.smx.bkp.vo.format.FormatResponse;
import ec.com.smx.bkp.vo.format.FormatUpdateRequest;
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

/** Format use cases with corporate auditing, UUID keys and optimistic locking. */
@Service
@Transactional(readOnly = true)
public class FormatService extends BaseService<FormatEntity, IFormatRepository> implements IFormatService {
    private final IEnterpriseRepository enterpriseRepository;
    private final ISubsidiaryRepository subsidiaryRepository;
    private final CatalogDependencyGuard dependencyGuard;
    private final Clock clock;

    @Autowired
    public FormatService(IFormatRepository repository, IEnterpriseRepository enterpriseRepository,
            ISubsidiaryRepository subsidiaryRepository, CatalogDependencyGuard dependencyGuard) {
        this(repository, enterpriseRepository, subsidiaryRepository, dependencyGuard, Clock.systemUTC());
    }

    FormatService(IFormatRepository repository, IEnterpriseRepository enterpriseRepository,
            ISubsidiaryRepository subsidiaryRepository, CatalogDependencyGuard dependencyGuard, Clock clock) {
        super(repository);
        this.dependencyGuard = dependencyGuard;
        this.enterpriseRepository = enterpriseRepository;
        this.subsidiaryRepository = subsidiaryRepository;
        this.clock = clock;
    }

    @Override
    public Page<FormatResponse> list(CatalogContext context, Pageable pageable) {
        return repository.findActive(context.companyCode(), pageable).map(this::toResponse);
    }

    @Override
    public FormatResponse get(CatalogContext context, UUID id) {
        return toResponse(find(context, id));
    }

    @Override
    @Transactional
    public FormatResponse create(CatalogContext context, FormatCreateRequest request) {
        FormatEntity entity = new FormatEntity();
        apply(entity, context, request);
        CorporateAudit.created(entity, context, Instant.now(clock));
        repository.save(entity);
        return toResponse(entity);
    }

    @Override
    @Transactional
    public FormatResponse update(CatalogContext context, UUID id, FormatUpdateRequest request) {
        FormatEntity entity = find(context, id);
        checkVersion(entity, request.version());
        apply(entity, context, request);
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
        repository.flush();
        return toResponse(entity);
    }

    @Override
    @Transactional
    public void deactivate(CatalogContext context, UUID id, Integer version) {
        FormatEntity entity = find(context, id);
        dependencyGuard.lockParent(entity);
        checkVersion(entity, version);
        dependencyGuard.assertNoActiveDependents(entity);
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
    }

    private void apply(FormatEntity entity, CatalogContext context, FormatCreateRequest request) {
        entity.setName(request.name());
        entity.setGoalComplaints(request.goalComplaints());
        entity.setGoalCongratulations(request.goalCongratulations());
        entity.setGoalSurveys(request.goalSurveys());
        entity.setLogo(request.logo());
        entity.setType(request.type());
        setReferencesForCreate(entity, request.enterpriseId(), request.subsidiaryId());
    }

    private void apply(FormatEntity entity, CatalogContext context, FormatUpdateRequest request) {
        entity.setName(request.name());
        entity.setGoalComplaints(request.goalComplaints());
        entity.setGoalCongratulations(request.goalCongratulations());
        entity.setGoalSurveys(request.goalSurveys());
        entity.setLogo(request.logo());
        entity.setType(request.type());
        setEnterprise(entity, context, request.enterpriseId());
    }

    private void setEnterprise(FormatEntity entity, CatalogContext context, UUID enterpriseId) {
        if (entity.getSubsidiary() != null && !entity.getSubsidiary().getEnterprise().getId().equals(enterpriseId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enterprise must match the format subsidiary");
        }
        entity.setEnterprise(enterpriseRepository.findGlobalActiveById(enterpriseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid enterprise reference")));
        dependencyGuard.lockActiveReferences(entity.getEnterprise());
    }

    private void setReferencesForCreate(FormatEntity entity, UUID enterpriseId, UUID subsidiaryId) {
        var enterprise = enterpriseRepository.findGlobalActiveById(enterpriseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid enterprise reference"));
        var subsidiary = subsidiaryRepository.findActive(subsidiaryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid subsidiary reference"));
        dependencyGuard.lockActiveReferences(enterprise, subsidiary);
        if (!subsidiary.getEnterprise().getId().equals(enterprise.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subsidiary does not belong to enterprise");
        }
        entity.setEnterprise(enterprise);
        entity.setSubsidiary(subsidiary);
    }

    private FormatEntity find(CatalogContext context, UUID id) {
        return repository.findActiveById(id, context.companyCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Format not found"));
    }

    private void checkVersion(FormatEntity entity, Integer requestedVersion) {
        if (requestedVersion == null || !Objects.equals(entity.getVersion(), requestedVersion)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Format was modified; reload and retry");
        }
    }

    private FormatResponse toResponse(FormatEntity entity) {
        return new FormatResponse(entity.getId(), entity.getVersion(), entity.getName(), entity.getGoalComplaints(),
                entity.getGoalCongratulations(), entity.getGoalSurveys(), entity.getLogo(), entity.getType(),
                entity.getEnterprise().getId(), entity.getSubsidiary() == null ? null : entity.getSubsidiary().getId(),
                CorporateAudit.response(entity));
    }
}
