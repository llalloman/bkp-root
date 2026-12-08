package ec.com.smx.bkp.common.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Access to active catalog records within a company. */
public interface ICatalogRepository<T> {
    Optional<T> findActiveById(Integer id, Integer companyCode);
    Page<T> findActive(Integer companyCode, Pageable pageable);
    T save(T entity);
}
