package ec.com.smx.bkp.region.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.country.repository.ICountryRepository;
import ec.com.smx.bkp.region.entity.RegionEntity;
import ec.com.smx.bkp.region.repository.IRegionRepository;
import ec.com.smx.bkp.vo.region.RegionCreateRequest;
import ec.com.smx.bkp.vo.region.RegionResponse;
import ec.com.smx.bkp.vo.region.RegionUpdateRequest;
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

/** Region use cases using corporate auditing, UUID keys and optimistic locking. */
@Service
@Transactional(readOnly = true)
public class RegionService extends BaseService<RegionEntity, IRegionRepository> implements IRegionService {
    private final ICountryRepository countryRepository;
    private final CatalogDependencyGuard dependencyGuard;
    private final Clock clock;

    @Autowired
    public RegionService(IRegionRepository repository, ICountryRepository countryRepository, CatalogDependencyGuard dependencyGuard) {
        this(repository, countryRepository, dependencyGuard, Clock.systemUTC());
    }

    RegionService(IRegionRepository repository, ICountryRepository countryRepository, CatalogDependencyGuard dependencyGuard, Clock clock) {
        super(repository);
        this.dependencyGuard = dependencyGuard;
        this.countryRepository = countryRepository;
        this.clock = clock;
    }

    @Override
    public Page<RegionResponse> list(CatalogContext context, Pageable pageable) {
        return repository.findActive(context.companyCode(), pageable).map(this::toResponse);
    }

    @Override
    public RegionResponse get(CatalogContext context, UUID id) {
        return toResponse(find(context, id));
    }

    @Override
    @Transactional
    public RegionResponse create(CatalogContext context, RegionCreateRequest request) {
        RegionEntity entity = new RegionEntity();
        entity.setName(request.name());
        entity.setZoneId(request.zoneId());
        setCountry(entity, context, request.countryId());
        CorporateAudit.created(entity, context, Instant.now(clock));
        repository.save(entity);
        return toResponse(entity);
    }

    @Override
    @Transactional
    public RegionResponse update(CatalogContext context, UUID id, RegionUpdateRequest request) {
        RegionEntity entity = find(context, id);
        checkVersion(entity, request.version());
        entity.setName(request.name());
        entity.setZoneId(request.zoneId());
        setCountry(entity, context, request.countryId());
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
        repository.flush();
        return toResponse(entity);
    }

    @Override
    @Transactional
    public void deactivate(CatalogContext context, UUID id, Integer version) {
        RegionEntity entity = find(context, id);
        dependencyGuard.lockParent(entity);
        checkVersion(entity, version);
        dependencyGuard.assertNoActiveDependents(entity);
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
    }

    private void setCountry(RegionEntity entity, CatalogContext context, UUID countryId) {
        entity.setCountry(countryRepository.findActiveById(countryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid country reference")));
        dependencyGuard.lockActiveReferences(entity.getCountry());
    }

    private RegionEntity find(CatalogContext context, UUID id) {
        return repository.findActiveById(id, context.companyCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Region not found"));
    }

    private void checkVersion(RegionEntity entity, Integer requestedVersion) {
        if (requestedVersion == null || !Objects.equals(entity.getVersion(), requestedVersion)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Region was modified; reload and retry");
        }
    }

    private RegionResponse toResponse(RegionEntity entity) {
        return new RegionResponse(entity.getId(), entity.getVersion(), entity.getName(), entity.getZoneId(),
                entity.getCountry().getId(), CorporateAudit.response(entity));
    }
}
