package ec.com.smx.bkp.role.repository;

import ec.com.kruger.spring.orm.v3.repository.IQueryDslBaseRepository;
import ec.com.smx.bkp.role.entity.RoleEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** UUID based persistence contract for roles. */
public interface IRoleRepository extends IQueryDslBaseRepository<RoleEntity> {
    Optional<RoleEntity> findActiveById(UUID id, Integer companyCode);
    Page<RoleEntity> findActive(Integer companyCode, Pageable pageable);
    void flush();
}
