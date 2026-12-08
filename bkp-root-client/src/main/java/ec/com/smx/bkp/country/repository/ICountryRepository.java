package ec.com.smx.bkp.country.repository;

import ec.com.kruger.spring.orm.v3.repository.IQueryDslBaseRepository;
import ec.com.smx.bkp.country.entity.CountryEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Persistence contract for country. */
public interface ICountryRepository extends IQueryDslBaseRepository<CountryEntity> {
    Optional<CountryEntity> findActiveById(UUID id);
    Page<CountryEntity> findActive(Pageable pageable);
    void flush();
}
