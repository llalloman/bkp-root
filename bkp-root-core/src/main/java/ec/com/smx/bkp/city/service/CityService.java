package ec.com.smx.bkp.city.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import ec.com.smx.bkp.city.entity.CityEntity;
import ec.com.smx.bkp.city.repository.ICityRepository;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.country.repository.ICountryRepository;
import ec.com.smx.bkp.region.repository.IRegionRepository;
import ec.com.smx.bkp.vo.city.CityCreateRequest;
import ec.com.smx.bkp.vo.city.CityResponse;
import ec.com.smx.bkp.vo.city.CityUpdateRequest;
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

/** City use cases using corporate auditing, UUID keys and optimistic locking. */
@Service
@Transactional(readOnly = true)
public class CityService extends BaseService<CityEntity, ICityRepository> implements ICityService {
    private final ICountryRepository countryRepository;
    private final IRegionRepository regionRepository;
    private final CatalogDependencyGuard dependencyGuard;
    private final Clock clock;

    @Autowired
    public CityService(ICityRepository repository, ICountryRepository countryRepository,
            IRegionRepository regionRepository, CatalogDependencyGuard dependencyGuard) {
        this(repository, countryRepository, regionRepository, dependencyGuard, Clock.systemUTC());
    }

    CityService(ICityRepository repository, ICountryRepository countryRepository,
            IRegionRepository regionRepository, CatalogDependencyGuard dependencyGuard, Clock clock) {
        super(repository);
        this.dependencyGuard = dependencyGuard;
        this.countryRepository = countryRepository;
        this.regionRepository = regionRepository;
        this.clock = clock;
    }

    @Override
    public Page<CityResponse> list(CatalogContext context, Pageable pageable) {
        return repository.findActive(context.companyCode(), pageable).map(this::toResponse);
    }

    @Override
    public CityResponse get(CatalogContext context, UUID id) {
        return toResponse(find(context, id));
    }

    @Override
    @Transactional
    public CityResponse create(CatalogContext context, CityCreateRequest request) {
        CityEntity entity = new CityEntity();
        entity.setName(request.name());
        setReferences(entity, context, request.countryId(), request.regionId());
        CorporateAudit.created(entity, context, Instant.now(clock));
        repository.save(entity);
        return toResponse(entity);
    }

    @Override
    @Transactional
    public CityResponse update(CatalogContext context, UUID id, CityUpdateRequest request) {
        CityEntity entity = find(context, id);
        checkVersion(entity, request.version());
        entity.setName(request.name());
        setReferences(entity, context, request.countryId(), request.regionId());
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
        repository.flush();
        return toResponse(entity);
    }

    @Override
    @Transactional
    public void deactivate(CatalogContext context, UUID id, Integer version) {
        CityEntity entity = find(context, id);
        dependencyGuard.lockParent(entity);
        checkVersion(entity, version);
        dependencyGuard.assertNoActiveDependents(entity);
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
    }

    private void setReferences(CityEntity entity, CatalogContext context, UUID countryId, UUID regionId) {
        entity.setCountry(countryRepository.findActiveById(countryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid country reference")));
        entity.setRegion(regionId == null ? null : regionRepository.findActiveById(regionId, context.companyCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid region reference")));
        dependencyGuard.lockActiveReferences(entity.getCountry(), entity.getRegion());
        if (entity.getRegion() != null
                && !entity.getRegion().getCountry().getId().equals(entity.getCountry().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Region does not belong to country");
        }
    }

    private CityEntity find(CatalogContext context, UUID id) {
        return repository.findActiveById(id, context.companyCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "City not found"));
    }

    private void checkVersion(CityEntity entity, Integer requestedVersion) {
        if (requestedVersion == null || !Objects.equals(entity.getVersion(), requestedVersion)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "City was modified; reload and retry");
        }
    }

    private CityResponse toResponse(CityEntity entity) {
        return new CityResponse(entity.getId(), entity.getVersion(), entity.getName(), entity.getCountry().getId(),
                entity.getRegion() == null ? null : entity.getRegion().getId(), CorporateAudit.response(entity));
    }
}
