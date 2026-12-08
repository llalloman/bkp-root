package ec.com.smx.bkp.enterprise.repository;

import ec.com.kruger.spring.orm.v3.repository.IQueryDslBaseRepository;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** UUID based persistence contract for enterprise. */
public interface IEnterpriseRepository extends IQueryDslBaseRepository<EnterpriseEntity> {
    Optional<EnterpriseEntity> findActiveById(UUID id, Integer companyCode);
    Page<EnterpriseEntity> findActive(Integer companyCode, Pageable pageable);
    Optional<EnterpriseEntity> findGlobalActiveById(UUID id);
    Page<EnterpriseEntity> findGlobalActive(Pageable pageable);
    void flush();
}
