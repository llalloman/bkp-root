package ec.com.smx.bkp.user.repository;

import ec.com.kruger.spring.orm.v3.repository.IQueryDslBaseRepository;
import ec.com.smx.bkp.user.entity.UserEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** UUID based persistence contract for user profiles. */
public interface IUserRepository extends IQueryDslBaseRepository<UserEntity> {
    Optional<UserEntity> findActiveById(UUID id, Integer companyCode);
    Page<UserEntity> findActive(Integer companyCode, Pageable pageable);
    void flush();
}
