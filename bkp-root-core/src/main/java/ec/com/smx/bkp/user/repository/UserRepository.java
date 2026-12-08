package ec.com.smx.bkp.user.repository;

import static ec.com.smx.bkp.user.entity.QUserEntity.userEntity;

import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.user.entity.UserEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

/** QueryDSL persistence for active users accessible to global administrators. */
@Repository
public class UserRepository extends JPAQueryDslBaseRepository<UserEntity> implements IUserRepository {
    private final EntityManager entityManager;

    public UserRepository(EntityManager entityManager) {
        super(UserEntity.class);
        this.entityManager = entityManager;
    }

    @Override
    public void flush() {
        entityManager.flush();
    }

    @Override
    public Optional<UserEntity> findActiveById(UUID id, Integer companyCode) {
        return Optional.ofNullable(from(userEntity)
                .where(userEntity.id.eq(id), userEntity.status.isTrue())
                .fetchFirst());
    }

    @Override
    public Page<UserEntity> findActive(Integer companyCode, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("A page of at most 100 users without custom sorting is required");
        }
        return findPagedData(from(userEntity)
                .where(userEntity.status.isTrue())
                .orderBy(userEntity.id.asc()), pageable);
    }
}
