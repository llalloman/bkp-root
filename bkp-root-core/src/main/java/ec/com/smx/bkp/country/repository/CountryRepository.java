package ec.com.smx.bkp.country.repository;

import static ec.com.smx.bkp.country.entity.QCountryEntity.countryEntity;

import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.country.entity.CountryEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

/** QueryDSL persistence for the global country catalog. */
@Repository
public class CountryRepository extends JPAQueryDslBaseRepository<CountryEntity> implements ICountryRepository {
    private final EntityManager entityManager;

    public CountryRepository(EntityManager entityManager) {
        super(CountryEntity.class);
        this.entityManager = entityManager;
    }

    @Override
    public void flush() {
        entityManager.flush();
    }

    @Override
    public Optional<CountryEntity> findActiveById(UUID id) {
        return Optional.ofNullable(from(countryEntity)
                .where(countryEntity.countryId.eq(id), countryEntity.status.isTrue())
                .fetchFirst());
    }

    @Override
    public Page<CountryEntity> findActive(Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("A page of at most 100 countries without custom sorting is required");
        }
        return findPagedData(from(countryEntity)
                .where(countryEntity.status.isTrue())
                .orderBy(countryEntity.countryId.asc()), pageable);
    }
}
