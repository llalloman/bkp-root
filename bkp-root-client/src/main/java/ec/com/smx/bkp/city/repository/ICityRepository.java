package ec.com.smx.bkp.city.repository;

import ec.com.kruger.spring.orm.v3.repository.IQueryDslBaseRepository;
import ec.com.smx.bkp.city.entity.CityEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** UUID based persistence contract for cities. */
public interface ICityRepository extends IQueryDslBaseRepository<CityEntity> {
    Optional<CityEntity> findActiveById(UUID id, Integer companyCode);
    Page<CityEntity> findActive(Integer companyCode, Pageable pageable);
    void flush();
}
