package ec.com.smx.bkp.role.repository;

import ec.com.smx.bkp.role.entity.RoleCapabilityEntity;
import ec.com.smx.bkp.vo.role.Capability;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class RoleCapabilityRepository implements IRoleCapabilityRepository {
    private final EntityManager entityManager;
    public RoleCapabilityRepository(EntityManager entityManager) { this.entityManager = entityManager; }
    @Override public Page<RoleCapabilityEntity> findActiveByRole(UUID roleId, Pageable page) {
        if (page.isUnpaged() || page.getPageSize() > 100 || page.getSort().isSorted()
                || page.getOffset() > Integer.MAX_VALUE) throw new IllegalArgumentException("Invalid pagination");
        var rows = entityManager.createQuery("select c from RoleCapabilityEntity c where c.role.roleId = :roleId and c.status = true order by c.id", RoleCapabilityEntity.class)
                .setParameter("roleId", roleId).setFirstResult((int) page.getOffset()).setMaxResults(page.getPageSize()).getResultList();
        long count = entityManager.createQuery("select count(c) from RoleCapabilityEntity c where c.role.roleId = :roleId and c.status = true", Long.class)
                .setParameter("roleId", roleId).getSingleResult();
        return new PageImpl<>(rows, page, count);
    }
    @Override public Optional<RoleCapabilityEntity> findActive(UUID roleId, UUID id) {
        return entityManager.createQuery("select c from RoleCapabilityEntity c where c.role.roleId = :roleId and c.id = :id and c.status = true", RoleCapabilityEntity.class)
                .setParameter("roleId", roleId).setParameter("id", id)
                .setMaxResults(1).getResultList().stream().findFirst();
    }
    @Override public boolean existsActive(UUID roleId, Capability capability) {
        return !entityManager.createQuery("select 1 from RoleCapabilityEntity c where c.role.roleId = :roleId and c.capability = :capability and c.status = true", Integer.class)
                .setParameter("roleId", roleId).setParameter("capability", capability).setMaxResults(1).getResultList().isEmpty();
    }
    @Override public void save(RoleCapabilityEntity entity) { entityManager.persist(entity); }
    @Override public void flush() { entityManager.flush(); }
}
