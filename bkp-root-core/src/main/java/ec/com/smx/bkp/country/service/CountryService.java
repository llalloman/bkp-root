package ec.com.smx.bkp.country.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.country.entity.CountryEntity;
import ec.com.smx.bkp.country.repository.ICountryRepository;
import ec.com.smx.bkp.vo.country.CountryCreateRequest;
import ec.com.smx.bkp.vo.country.CountryResponse;
import ec.com.smx.bkp.vo.country.CountryUpdateRequest;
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

/** Country use cases using the corporate base service and audit model. */
@Service
@Transactional(readOnly = true)
public class CountryService extends BaseService<CountryEntity, ICountryRepository> implements ICountryService {
    private final CatalogDependencyGuard dependencyGuard;
    private final Clock clock;

    @Autowired
    public CountryService(ICountryRepository repository, CatalogDependencyGuard dependencyGuard) {
        this(repository, dependencyGuard, Clock.systemUTC());
    }

    CountryService(ICountryRepository repository, CatalogDependencyGuard dependencyGuard, Clock clock) {
        super(repository);
        this.dependencyGuard = dependencyGuard;
        this.clock = clock;
    }

    @Override
    public Page<CountryResponse> list(CatalogContext context, Pageable pageable) {
        return repository.findActive(pageable).map(this::toResponse);
    }

    @Override
    public CountryResponse get(CatalogContext context, UUID id) {
        return toResponse(find(context, id));
    }

    @Override
    @Transactional
    public CountryResponse create(CatalogContext context, CountryCreateRequest request) {
        Instant now = Instant.now(clock);
        CountryEntity entity = CountryEntity.builder()
                .name(request.name())
                .code(request.code())
                .phoneCode(request.phoneCode())
                .build();
        CorporateAudit.created(entity, new CatalogContext(null, context.userId(), context.remoteAddress()), now);
        repository.save(entity);
        repository.flush();
        return toResponse(entity);
    }

    @Override
    @Transactional
    public CountryResponse update(CatalogContext context, UUID id, CountryUpdateRequest request) {
        CountryEntity entity = find(context, id);
        checkVersion(entity, request.version());
        entity.setName(request.name());
        entity.setCode(request.code());
        entity.setPhoneCode(request.phoneCode());
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
        repository.flush();
        return toResponse(entity);
    }

    @Override
    @Transactional
    public void deactivate(CatalogContext context, UUID id, Integer version) {
        CountryEntity entity = find(context, id);
        dependencyGuard.lockParent(entity);
        checkVersion(entity, version);
        dependencyGuard.assertNoActiveDependents(entity);
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
    }

    private CountryEntity find(CatalogContext context, UUID id) {
        return repository.findActiveById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Country not found"));
    }

    private void checkVersion(CountryEntity entity, Integer requestedVersion) {
        if (requestedVersion == null || !Objects.equals(entity.getVersion(), requestedVersion)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Country was modified; reload and retry");
        }
    }

    private CountryResponse toResponse(CountryEntity entity) {
        return new CountryResponse(entity.getId(), entity.getVersion(), entity.getName(), entity.getCode(),
                entity.getPhoneCode(), CorporateAudit.response(entity));
    }
}
