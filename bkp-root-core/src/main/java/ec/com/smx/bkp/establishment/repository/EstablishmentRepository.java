package ec.com.smx.bkp.establishment.repository;

import static ec.com.smx.bkp.establishment.entity.QEstablishmentEntity.establishmentEntity;

import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.establishment.entity.EstablishmentEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

/** QueryDSL persistence for active establishments accessible to global administrators. */
@Repository
public class EstablishmentRepository extends JPAQueryDslBaseRepository<EstablishmentEntity>
        implements IEstablishmentRepository {
    private final EntityManager entityManager;

    public EstablishmentRepository(EntityManager entityManager) {
        super(EstablishmentEntity.class);
        this.entityManager = entityManager;
    }

    @Override
    public void flush() {
        entityManager.flush();
    }

    @Override
    public Optional<EstablishmentEntity> findActiveById(UUID id, Integer companyCode) {
        return Optional.ofNullable(from(establishmentEntity)
                .where(establishmentEntity.establishmentId.eq(id),
                        establishmentEntity.status.isTrue())
                .fetchFirst());
    }

    @Override
    public Page<EstablishmentEntity> findActive(Integer companyCode, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("A page of at most 100 establishments without custom sorting is required");
        }
        return findPagedData(from(establishmentEntity)
                .where(establishmentEntity.status.isTrue())
                .orderBy(establishmentEntity.establishmentId.asc()), pageable);
    }
}
