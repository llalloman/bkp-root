package ec.com.smx.bkp.enterprise.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.country.repository.ICountryRepository;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import ec.com.smx.bkp.enterprise.repository.IEnterpriseRepository;
import ec.com.smx.bkp.vo.enterprise.EnterpriseCreateRequest;
import ec.com.smx.bkp.vo.enterprise.EnterpriseResponse;
import ec.com.smx.bkp.vo.enterprise.EnterpriseUpdateRequest;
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

/** Enterprise use cases using corporate auditing, UUID keys and optimistic locking. */
@Service
@Transactional(readOnly = true)
public class EnterpriseService extends BaseService<EnterpriseEntity, IEnterpriseRepository>
        implements IEnterpriseService {
    private final ICountryRepository countryRepository;
    private final CatalogDependencyGuard dependencyGuard;
    private final Clock clock;

    @Autowired
    public EnterpriseService(IEnterpriseRepository repository, ICountryRepository countryRepository, CatalogDependencyGuard dependencyGuard) {
        this(repository, countryRepository, dependencyGuard, Clock.systemUTC());
    }

    EnterpriseService(IEnterpriseRepository repository, ICountryRepository countryRepository, CatalogDependencyGuard dependencyGuard, Clock clock) {
        super(repository);
        this.dependencyGuard = dependencyGuard;
        this.countryRepository = countryRepository;
        this.clock = clock;
    }

    @Override
    public Page<EnterpriseResponse> list(CatalogContext context, Pageable pageable) {
        return repository.findGlobalActive(pageable).map(this::toResponse);
    }

    @Override
    public EnterpriseResponse get(CatalogContext context, UUID id) {
        return toResponse(find(context, id));
    }

    @Override
    @Transactional
    public EnterpriseResponse create(CatalogContext context, EnterpriseCreateRequest request) {
        EnterpriseEntity entity = new EnterpriseEntity();
        apply(entity, context, request);
        CorporateAudit.created(entity, new CatalogContext(null, context.userId(), context.remoteAddress()), Instant.now(clock));
        repository.save(entity);
        repository.flush();
        return toResponse(entity);
    }

    @Override
    @Transactional
    public EnterpriseResponse update(CatalogContext context, UUID id, EnterpriseUpdateRequest request) {
        EnterpriseEntity entity = find(context, id);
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
        EnterpriseEntity entity = find(context, id);
        dependencyGuard.lockParent(entity);
        checkVersion(entity, version);
        dependencyGuard.assertNoActiveDependents(entity);
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
    }

    private void apply(EnterpriseEntity entity, CatalogContext context, EnterpriseCreateRequest request) {
        entity.setCompanyName(request.companyName());
        entity.setComplaintsLimitAnswerTime(request.complaintsLimitAnswerTime());
        entity.setGoalSurveys(request.goalSurveys());
        entity.setNpsGoalEnterprise(request.npsGoalEnterprise());
        entity.setNpsGoalEstablishment(request.npsGoalEstablishment());
        entity.setPhone(request.phone());
        entity.setLogoPath(request.logoPath());
        entity.setLogoMime(request.logoMime());
        entity.setLogoBase64(request.logoBase64());
        setCountry(entity, context, request.countryId());
    }

    private void apply(EnterpriseEntity entity, CatalogContext context, EnterpriseUpdateRequest request) {
        entity.setCompanyName(request.companyName());
        entity.setComplaintsLimitAnswerTime(request.complaintsLimitAnswerTime());
        entity.setGoalSurveys(request.goalSurveys());
        entity.setNpsGoalEnterprise(request.npsGoalEnterprise());
        entity.setNpsGoalEstablishment(request.npsGoalEstablishment());
        entity.setPhone(request.phone());
        entity.setLogoPath(request.logoPath());
        entity.setLogoMime(request.logoMime());
        entity.setLogoBase64(request.logoBase64());
        setCountry(entity, context, request.countryId());
    }

    private void setCountry(EnterpriseEntity entity, CatalogContext context, UUID countryId) {
        entity.setCountry(countryRepository.findActiveById(countryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid country reference")));
        dependencyGuard.lockActiveReferences(entity.getCountry());
    }

    private EnterpriseEntity find(CatalogContext context, UUID id) {
        return repository.findGlobalActiveById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enterprise not found"));
    }

    private void checkVersion(EnterpriseEntity entity, Integer requestedVersion) {
        if (requestedVersion == null || !Objects.equals(entity.getVersion(), requestedVersion)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Enterprise was modified; reload and retry");
        }
    }

    private EnterpriseResponse toResponse(EnterpriseEntity entity) {
        return new EnterpriseResponse(entity.getId(), entity.getVersion(), entity.getCompanyName(),
                entity.getComplaintsLimitAnswerTime(), entity.getGoalSurveys(), entity.getNpsGoalEnterprise(),
                entity.getNpsGoalEstablishment(), entity.getPhone(), entity.getLogoPath(), entity.getLogoMime(),
                entity.getLogoBase64(), entity.getCountry().getId(), CorporateAudit.response(entity));
    }
}
