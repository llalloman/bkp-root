package ec.com.smx.bkp.common.service;

import ec.com.smx.bkp.common.entity.CatalogAuditEntity;
import ec.com.smx.bkp.common.repository.ICatalogRepository;
import ec.com.smx.bkp.vo.common.VersionedRequest;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Common transaction and audit behavior for catalog services. */
@Transactional(readOnly = true)
public abstract class CatalogService<E extends CatalogAuditEntity, C, U extends VersionedRequest, R>
        implements ICatalogService<C, U, R> {
    private final ICatalogRepository<E> repository;

    protected CatalogService(ICatalogRepository<E> repository) { this.repository = repository; }
    protected abstract E newEntity(CatalogContext context, C request);
    protected abstract void apply(CatalogContext context, E entity, U request);
    protected abstract R toResponse(E entity);

    protected E find(CatalogContext context, Integer id) {
        return repository.findActiveById(id, context.companyCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
    }
    @Override public Page<R> list(CatalogContext context, Pageable pageable) {
        return repository.findActive(context.companyCode(), pageable).map(this::toResponse);
    }
    @Override public R get(CatalogContext context, Integer id) { return toResponse(find(context, id)); }
    @Override @Transactional public R create(CatalogContext context, C request) {
        E entity = newEntity(context, request);
        LocalDateTime now = LocalDateTime.now(Clock.systemUTC());
        entity.setStatus(1);
        entity.setCreatedByUser(context.userId());
        entity.setLastModifiedByUser(context.userId());
        entity.setCreatedFromIp(context.remoteAddress());
        entity.setUpdatedFromIp(context.remoteAddress());
        entity.setCreatedDate(now);
        entity.setLastModifiedDate(now);
        return toResponse(repository.save(entity));
    }
    @Override @Transactional public R update(CatalogContext context, Integer id, U request) {
        E entity = find(context, id);
        checkVersion(entity, request.version());
        apply(context, entity, request);
        modified(context, entity);
        return toResponse(repository.save(entity));
    }
    @Override @Transactional public void deactivate(CatalogContext context, Integer id, Integer version) {
        E entity = find(context, id);
        checkVersion(entity, version);
        entity.setStatus(0);
        modified(context, entity);
        repository.save(entity);
    }
    private void checkVersion(E entity, Integer version) {
        if (version == null || !Objects.equals(entity.getVersion(), version)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Record was modified; reload and retry");
        }
    }
    private void modified(CatalogContext context, E entity) {
        entity.setLastModifiedByUser(context.userId());
        entity.setUpdatedFromIp(context.remoteAddress());
        entity.setLastModifiedDate(LocalDateTime.now(Clock.systemUTC()));
    }
}
