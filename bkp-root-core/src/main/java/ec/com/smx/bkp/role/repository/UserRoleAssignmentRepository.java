package ec.com.smx.bkp.role.repository;

import ec.com.smx.bkp.role.entity.UserRoleAssignmentEntity;
import ec.com.smx.bkp.vo.role.RoleScope;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class UserRoleAssignmentRepository implements IUserRoleAssignmentRepository {
    private final EntityManager entityManager;
    public UserRoleAssignmentRepository(EntityManager entityManager) { this.entityManager = entityManager; }
    @Override public Page<UserRoleAssignmentEntity> findActiveByUser(UUID userId, Pageable page) {
        if (page.isUnpaged() || page.getPageSize() > 100 || page.getSort().isSorted()
                || page.getOffset() > Integer.MAX_VALUE) throw new IllegalArgumentException("Invalid pagination");
        var rows = entityManager.createQuery("select a from UserRoleAssignmentEntity a join fetch a.role r join fetch r.enterprise where a.user.id = :userId and a.status = true order by a.id", UserRoleAssignmentEntity.class)
                .setParameter("userId", userId).setFirstResult((int) page.getOffset()).setMaxResults(page.getPageSize()).getResultList();
        long count = entityManager.createQuery("select count(a) from UserRoleAssignmentEntity a where a.user.id = :userId and a.status = true", Long.class)
                .setParameter("userId", userId).getSingleResult();
        return new PageImpl<>(rows, page, count);
    }
    @Override public Optional<UserRoleAssignmentEntity> findActive(UUID userId, UUID id) {
        return entityManager.createQuery("select a from UserRoleAssignmentEntity a where a.user.id = :userId and a.id = :id and a.status = true", UserRoleAssignmentEntity.class)
                .setParameter("userId", userId).setParameter("id", id)
                .setMaxResults(1).getResultList().stream().findFirst();
    }
    @Override public boolean existsActive(UUID userId, UUID roleId, RoleScope scope, UUID subsidiaryId) {
        String subsidiaryPredicate = subsidiaryId == null ? "a.subsidiary is null" : "a.subsidiary.id = :subsidiaryId";
        var query = entityManager.createQuery("select 1 from UserRoleAssignmentEntity a where a.user.id = :userId and a.role.roleId = :roleId and a.status = true and a.scope = :scope and " + subsidiaryPredicate, Integer.class)
                .setParameter("userId", userId).setParameter("roleId", roleId).setParameter("scope", scope).setMaxResults(1);
        if (subsidiaryId != null) query.setParameter("subsidiaryId", subsidiaryId);
        return !query.getResultList().isEmpty();
    }
    @Override public void save(UserRoleAssignmentEntity entity) { entityManager.persist(entity); }
    @Override public void flush() { entityManager.flush(); }
}
