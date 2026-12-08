package ec.com.smx.bkp.subsidiary.repository;

import ec.com.kruger.spring.orm.v3.repository.IQueryDslBaseRepository;
import ec.com.smx.bkp.subsidiary.entity.SubsidiaryEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ISubsidiaryRepository extends IQueryDslBaseRepository<SubsidiaryEntity> {
    Optional<SubsidiaryEntity> findActive(UUID id);
    Page<SubsidiaryEntity> findActiveByEnterprise(UUID enterpriseId, Pageable pageable);
    void flush();
}
