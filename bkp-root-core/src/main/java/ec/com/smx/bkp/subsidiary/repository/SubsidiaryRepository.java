package ec.com.smx.bkp.subsidiary.repository;

import static ec.com.smx.bkp.subsidiary.entity.QSubsidiaryEntity.subsidiaryEntity;

import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.subsidiary.entity.SubsidiaryEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class SubsidiaryRepository extends JPAQueryDslBaseRepository<SubsidiaryEntity> implements ISubsidiaryRepository {
    private final EntityManager entityManager;
    public SubsidiaryRepository(EntityManager entityManager) {
        super(SubsidiaryEntity.class);
        this.entityManager = entityManager;
    }
    @Override public Optional<SubsidiaryEntity> findActive(UUID id) {
        return Optional.ofNullable(from(subsidiaryEntity).where(subsidiaryEntity.id.eq(id),
                subsidiaryEntity.status.isTrue()).fetchFirst());
    }
    @Override public Page<SubsidiaryEntity> findActiveByEnterprise(UUID enterpriseId, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) throw new IllegalArgumentException("Invalid pagination");
        return findPagedData(from(subsidiaryEntity).where(subsidiaryEntity.enterprise.id.eq(enterpriseId),
                subsidiaryEntity.status.isTrue()).orderBy(subsidiaryEntity.id.asc()), pageable);
    }
    @Override public void flush() { entityManager.flush(); }
}
