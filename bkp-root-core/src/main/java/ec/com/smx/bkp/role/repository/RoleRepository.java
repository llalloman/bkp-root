package ec.com.smx.bkp.role.repository;

import static ec.com.smx.bkp.role.entity.QRoleEntity.roleEntity;

import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.role.entity.RoleEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

/** QueryDSL persistence for active roles accessible to global administrators. */
@Repository
public class RoleRepository extends JPAQueryDslBaseRepository<RoleEntity> implements IRoleRepository {
    private final EntityManager entityManager;

    public RoleRepository(EntityManager entityManager) {
        super(RoleEntity.class);
        this.entityManager = entityManager;
    }

    @Override
    public void flush() {
        entityManager.flush();
    }

    @Override
    public Optional<RoleEntity> findActiveById(UUID id, Integer companyCode) {
        return Optional.ofNullable(from(roleEntity)
                .where(roleEntity.roleId.eq(id), roleEntity.status.isTrue())
                .fetchFirst());
    }

    @Override
    public Page<RoleEntity> findActive(Integer companyCode, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("A page of at most 100 roles without custom sorting is required");
        }
        return findPagedData(from(roleEntity)
                .where(roleEntity.status.isTrue())
                .orderBy(roleEntity.roleId.asc()), pageable);
    }
}
