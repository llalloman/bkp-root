package ec.com.smx.bkp.region.repository;

import static ec.com.smx.bkp.region.entity.QRegionEntity.regionEntity;

import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.region.entity.RegionEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

/** QueryDSL persistence for active regions accessible to global administrators. */
@Repository
public class RegionRepository extends JPAQueryDslBaseRepository<RegionEntity> implements IRegionRepository {
    private final EntityManager entityManager;

    public RegionRepository(EntityManager entityManager) {
        super(RegionEntity.class);
        this.entityManager = entityManager;
    }

    @Override
    public void flush() {
        entityManager.flush();
    }

    @Override
    public Optional<RegionEntity> findActiveById(UUID id, Integer companyCode) {
        return Optional.ofNullable(from(regionEntity)
                .where(regionEntity.regionId.eq(id), regionEntity.status.isTrue())
                .fetchFirst());
    }

    @Override
    public Page<RegionEntity> findActive(Integer companyCode, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("A page of at most 100 regions without custom sorting is required");
        }
        return findPagedData(from(regionEntity)
                .where(regionEntity.status.isTrue())
                .orderBy(regionEntity.regionId.asc()), pageable);
    }
}
