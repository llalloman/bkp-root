package ec.com.smx.bkp.format.repository;

import static ec.com.smx.bkp.format.entity.QFormatEntity.formatEntity;

import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.format.entity.FormatEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

/** QueryDSL persistence for active formats accessible to global administrators. */
@Repository
public class FormatRepository extends JPAQueryDslBaseRepository<FormatEntity> implements IFormatRepository {
    private final EntityManager entityManager;

    public FormatRepository(EntityManager entityManager) {
        super(FormatEntity.class);
        this.entityManager = entityManager;
    }

    @Override
    public void flush() {
        entityManager.flush();
    }

    @Override
    public Optional<FormatEntity> findActiveById(UUID id, Integer companyCode) {
        return Optional.ofNullable(from(formatEntity)
                .where(formatEntity.formatId.eq(id), formatEntity.status.isTrue())
                .fetchFirst());
    }

    @Override
    public Page<FormatEntity> findActive(Integer companyCode, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("A page of at most 100 formats without custom sorting is required");
        }
        return findPagedData(from(formatEntity)
                .where(formatEntity.status.isTrue())
                .orderBy(formatEntity.formatId.asc()), pageable);
    }
}
