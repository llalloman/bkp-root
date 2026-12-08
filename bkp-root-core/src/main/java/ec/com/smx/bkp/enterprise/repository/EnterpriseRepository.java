package ec.com.smx.bkp.enterprise.repository;

import static ec.com.smx.bkp.enterprise.entity.QEnterpriseEntity.enterpriseEntity;

import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

/** QueryDSL persistence for active enterprises scoped to the authenticated company. */
@Repository
public class EnterpriseRepository extends JPAQueryDslBaseRepository<EnterpriseEntity>
        implements IEnterpriseRepository {
    private final EntityManager entityManager;

    public EnterpriseRepository(EntityManager entityManager) {
        super(EnterpriseEntity.class);
        this.entityManager = entityManager;
    }

    @Override
    public void flush() {
        entityManager.flush();
    }

    @Override
    public Optional<EnterpriseEntity> findActiveById(UUID id, Integer companyCode) {
        return Optional.ofNullable(from(enterpriseEntity)
                .where(enterpriseEntity.id.eq(id), enterpriseEntity.companyCode.eq(companyCode),
                        enterpriseEntity.status.isTrue())
                .fetchFirst());
    }

    @Override
    public Optional<EnterpriseEntity> findGlobalActiveById(UUID id) {
        return Optional.ofNullable(from(enterpriseEntity)
                .where(enterpriseEntity.id.eq(id), enterpriseEntity.status.isTrue()).fetchFirst());
    }

    @Override
    public Page<EnterpriseEntity> findGlobalActive(Pageable pageable) {
        validatePage(pageable);
        return findPagedData(from(enterpriseEntity).where(enterpriseEntity.status.isTrue())
                .orderBy(enterpriseEntity.id.asc()), pageable);
    }

    @Override
    public Page<EnterpriseEntity> findActive(Integer companyCode, Pageable pageable) {
        validatePage(pageable);
        return findPagedData(from(enterpriseEntity)
                .where(enterpriseEntity.companyCode.eq(companyCode), enterpriseEntity.status.isTrue())
                .orderBy(enterpriseEntity.id.asc()), pageable);
    }

    private void validatePage(Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("A page of at most 100 enterprises without custom sorting is required");
        }
    }
}
