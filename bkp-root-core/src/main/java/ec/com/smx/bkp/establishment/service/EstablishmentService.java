package ec.com.smx.bkp.establishment.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import ec.com.smx.bkp.city.entity.CityEntity;
import ec.com.smx.bkp.city.repository.ICityRepository;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import ec.com.smx.bkp.enterprise.repository.IEnterpriseRepository;
import ec.com.smx.bkp.establishment.entity.EstablishmentEntity;
import ec.com.smx.bkp.establishment.repository.IEstablishmentRepository;
import ec.com.smx.bkp.format.entity.FormatEntity;
import ec.com.smx.bkp.format.repository.IFormatRepository;
import ec.com.smx.bkp.region.entity.RegionEntity;
import ec.com.smx.bkp.region.repository.IRegionRepository;
import ec.com.smx.bkp.user.entity.UserEntity;
import ec.com.smx.bkp.user.repository.IUserRepository;
import ec.com.smx.bkp.vo.establishment.EstablishmentCreateRequest;
import ec.com.smx.bkp.vo.establishment.EstablishmentResponse;
import ec.com.smx.bkp.vo.establishment.EstablishmentUpdateRequest;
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

/** Establishment use cases with corporate audit, UUID references and optimistic locking. */
@Service
@Transactional(readOnly = true)
public class EstablishmentService extends BaseService<EstablishmentEntity, IEstablishmentRepository>
        implements IEstablishmentService {
    private final ICityRepository cityRepository;
    private final IFormatRepository formatRepository;
    private final IEnterpriseRepository enterpriseRepository;
    private final IUserRepository userRepository;
    private final IRegionRepository regionRepository;
    private final CatalogDependencyGuard dependencyGuard;
    private final Clock clock;

    @Autowired
    public EstablishmentService(IEstablishmentRepository repository, ICityRepository cityRepository,
            IFormatRepository formatRepository, IEnterpriseRepository enterpriseRepository,
            IUserRepository userRepository, IRegionRepository regionRepository, CatalogDependencyGuard dependencyGuard) {
        this(repository, cityRepository, formatRepository, enterpriseRepository, userRepository,
                regionRepository, dependencyGuard, Clock.systemUTC());
    }

    EstablishmentService(IEstablishmentRepository repository, ICityRepository cityRepository,
            IFormatRepository formatRepository, IEnterpriseRepository enterpriseRepository,
            IUserRepository userRepository, IRegionRepository regionRepository, CatalogDependencyGuard dependencyGuard, Clock clock) {
        super(repository);
        this.dependencyGuard = dependencyGuard;
        this.cityRepository = cityRepository;
        this.formatRepository = formatRepository;
        this.enterpriseRepository = enterpriseRepository;
        this.userRepository = userRepository;
        this.regionRepository = regionRepository;
        this.clock = clock;
    }

    @Override
    public Page<EstablishmentResponse> list(CatalogContext context, Pageable pageable) {
        return repository.findActive(context.companyCode(), pageable).map(this::toResponse);
    }

    @Override
    public EstablishmentResponse get(CatalogContext context, UUID id) {
        return toResponse(find(context, id));
    }

    @Override
    @Transactional
    public EstablishmentResponse create(CatalogContext context, EstablishmentCreateRequest request) {
        EstablishmentEntity entity = new EstablishmentEntity();
        applyFields(entity, context, request.name(), request.address(), request.code(), request.regionName(),
                request.cityId(), request.formatId(), request.enterpriseId(), request.managerId(), request.regionId());
        CorporateAudit.created(entity, context, Instant.now(clock));
        repository.save(entity);
        repository.flush();
        return toResponse(entity);
    }

    @Override
    @Transactional
    public EstablishmentResponse update(CatalogContext context, UUID id, EstablishmentUpdateRequest request) {
        EstablishmentEntity entity = find(context, id);
        checkVersion(entity, request.version());
        applyFields(entity, context, request.name(), request.address(), request.code(), request.regionName(),
                request.cityId(), request.formatId(), request.enterpriseId(), request.managerId(), request.regionId());
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
        repository.flush();
        return toResponse(entity);
    }

    @Override
    @Transactional
    public void deactivate(CatalogContext context, UUID id, Integer version) {
        EstablishmentEntity entity = find(context, id);
        checkVersion(entity, version);
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
    }

    private void applyFields(EstablishmentEntity entity, CatalogContext context, String name, String address,
            String code, String regionName, UUID cityId, UUID formatId, UUID enterpriseId, UUID managerId,
            UUID regionId) {
        CityEntity city = cityRepository.findActiveById(cityId, context.companyCode())
                .orElseThrow(() -> invalidReference("city"));
        FormatEntity format = formatRepository.findActiveById(formatId, context.companyCode())
                .orElseThrow(() -> invalidReference("format"));
        EnterpriseEntity enterprise = enterpriseRepository.findGlobalActiveById(enterpriseId)
                .orElseThrow(() -> invalidReference("enterprise"));
        RegionEntity region = regionRepository.findActiveById(regionId, context.companyCode())
                .orElseThrow(() -> invalidReference("region"));
        UserEntity manager = managerId == null ? null : userRepository.findActiveById(managerId, context.companyCode())
                .orElseThrow(() -> invalidReference("manager"));

        dependencyGuard.lockActiveReferences(city, format, enterprise, manager, region);
        validateReferences(city, format, enterprise, region);
        entity.setName(name);
        entity.setAddress(address);
        entity.setCode(code);
        entity.setRegionName(regionName);
        entity.setCity(city);
        entity.setFormat(format);
        entity.setEnterprise(enterprise);
        entity.setManager(manager);
        entity.setRegion(region);
    }

    private void validateReferences(CityEntity city, FormatEntity format, EnterpriseEntity enterprise,
            RegionEntity region) {
        boolean formatBelongsToEnterprise = Objects.equals(format.getEnterprise().getId(), enterprise.getId());
        boolean cityAndRegionShareCountry = Objects.equals(city.getCountry().getId(), region.getCountry().getId());
        boolean enterpriseAndCityShareCountry = Objects.equals(enterprise.getCountry().getId(), city.getCountry().getId());
        boolean cityRegionMatches = city.getRegion() == null
                || Objects.equals(city.getRegion().getId(), region.getId());
        if (!formatBelongsToEnterprise || !cityAndRegionShareCountry || !enterpriseAndCityShareCountry
                || !cityRegionMatches) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Inconsistent establishment references");
        }
    }

    private ResponseStatusException invalidReference(String reference) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + reference + " reference");
    }

    private EstablishmentEntity find(CatalogContext context, UUID id) {
        return repository.findActiveById(id, context.companyCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Establishment not found"));
    }

    private void checkVersion(EstablishmentEntity entity, Integer requestedVersion) {
        if (requestedVersion == null || !Objects.equals(entity.getVersion(), requestedVersion)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Establishment was modified; reload and retry");
        }
    }

    private EstablishmentResponse toResponse(EstablishmentEntity entity) {
        return new EstablishmentResponse(entity.getId(), entity.getVersion(), entity.getName(), entity.getAddress(),
                entity.getCode(), entity.getRegionName(), entity.getCity().getId(), entity.getFormat().getId(),
                entity.getEnterprise().getId(), entity.getManager() == null ? null : entity.getManager().getId(),
                entity.getRegion().getId(), CorporateAudit.response(entity));
    }
}
