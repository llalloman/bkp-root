package ec.com.smx.bkp.format.repository;

import ec.com.kruger.spring.orm.v3.repository.IQueryDslBaseRepository;
import ec.com.smx.bkp.format.entity.FormatEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** UUID based persistence contract for formats. */
public interface IFormatRepository extends IQueryDslBaseRepository<FormatEntity> {
    Optional<FormatEntity> findActiveById(UUID id, Integer companyCode);
    Page<FormatEntity> findActive(Integer companyCode, Pageable pageable);
    void flush();
}
