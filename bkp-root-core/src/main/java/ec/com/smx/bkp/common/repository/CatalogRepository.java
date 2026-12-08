package ec.com.smx.bkp.common.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

/** Shared parameterized persistence operations for company-scoped catalogs. */
public abstract class CatalogRepository<T> implements ICatalogRepository<T> {
    private final EntityManager entityManager;
    private final Class<T> entityType;
    private final String companyPath;

    protected CatalogRepository(EntityManager entityManager, Class<T> entityType, String companyPath) {
        this.entityManager = entityManager;
        this.entityType = entityType;
        this.companyPath = companyPath;
    }

    @Override
    public Optional<T> findActiveById(Integer id, Integer companyCode) {
        String query = "select e from " + entityType.getSimpleName() + " e where e.id = :id and e." + companyPath
                + " = :companyCode and e.status = 1";
        return entityManager.createQuery(query, entityType).setParameter("id", id)
                .setParameter("companyCode", companyCode).getResultStream().findFirst();
    }

    @Override
    public Page<T> findActive(Integer companyCode, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("A page of at most 100 records without custom sorting is required");
        }
        String filter = " from " + entityType.getSimpleName() + " e where e." + companyPath
                + " = :companyCode and e.status = 1";
        TypedQuery<T> query = entityManager.createQuery("select e" + filter + " order by e.id", entityType)
                .setParameter("companyCode", companyCode);
        query.setFirstResult(Math.toIntExact(pageable.getOffset()));
        query.setMaxResults(pageable.getPageSize());
        long count = entityManager.createQuery("select count(e)" + filter, Long.class)
                .setParameter("companyCode", companyCode).getSingleResult();
        return new PageImpl<>(query.getResultList(), pageable, count);
    }

    @Override
    public T save(T entity) {
        T managed = entityManager.contains(entity) ? entity : entityManager.merge(entity);
        entityManager.flush();
        return managed;
    }
}
