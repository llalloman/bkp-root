package ec.com.smx.bkp.city.repository;

import static ec.com.smx.bkp.city.entity.QCityEntity.cityEntity;

import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.city.entity.CityEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

/** QueryDSL persistence for active cities accessible to global administrators. */
@Repository
public class CityRepository extends JPAQueryDslBaseRepository<CityEntity> implements ICityRepository {
    private final EntityManager entityManager;

    public CityRepository(EntityManager entityManager) {
        super(CityEntity.class);
        this.entityManager = entityManager;
    }

    @Override
    public void flush() {
        entityManager.flush();
    }

    @Override
    public Optional<CityEntity> findActiveById(UUID id, Integer companyCode) {
        return Optional.ofNullable(from(cityEntity)
                .where(cityEntity.cityId.eq(id), cityEntity.status.isTrue())
                .fetchFirst());
    }

    @Override
    public Page<CityEntity> findActive(Integer companyCode, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("A page of at most 100 cities without custom sorting is required");
        }
        return findPagedData(from(cityEntity)
                .where(cityEntity.status.isTrue())
                .orderBy(cityEntity.cityId.asc()), pageable);
    }
}
