package ec.com.smx.bkp.common.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Application operations for a company-scoped catalog. */
public interface ICatalogService<C, U, R> {
    Page<R> list(CatalogContext context, Pageable pageable);
    R get(CatalogContext context, Integer id);
    R create(CatalogContext context, C request);
    R update(CatalogContext context, Integer id, U request);
    void deactivate(CatalogContext context, Integer id, Integer version);
}
