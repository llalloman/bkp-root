package ec.com.smx.bkp.campaign.repository;

import ec.com.smx.bkp.campaign.entity.CampaignContactEntity;
import ec.com.smx.bkp.campaign.entity.CampaignEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class CampaignContactRepository implements ICampaignContactRepository {
    private final EntityManager entityManager;
    public CampaignContactRepository(EntityManager entityManager) { this.entityManager = entityManager; }

    @Override public Page<CampaignContactEntity> findActive(CampaignEntity campaign, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) throw new IllegalArgumentException("Invalid pagination");
        var contacts = entityManager.createQuery("select c from CampaignContactEntity c where c.campaign = :campaign and c.status = true order by c.id", CampaignContactEntity.class)
                .setParameter("campaign", campaign).setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize()).getResultList();
        long count = entityManager.createQuery("select count(c) from CampaignContactEntity c where c.campaign = :campaign and c.status = true", Long.class)
                .setParameter("campaign", campaign).getSingleResult();
        return new PageImpl<>(contacts, pageable, count);
    }
    @Override public Optional<CampaignContactEntity> findActiveById(CampaignEntity campaign, UUID id) {
        return entityManager.createQuery("select c from CampaignContactEntity c where c.campaign = :campaign and c.id = :id and c.status = true", CampaignContactEntity.class)
                .setParameter("campaign", campaign).setParameter("id", id)
                .setMaxResults(1).getResultList().stream().findFirst();
    }
    @Override public boolean hasActive(CampaignEntity campaign) {
        return !entityManager.createQuery("select 1 from CampaignContactEntity c where c.campaign = :campaign and c.status = true", Integer.class)
                .setParameter("campaign", campaign).setMaxResults(1).getResultList().isEmpty();
    }
    @Override public void save(CampaignContactEntity contact) { entityManager.persist(contact); }
    @Override public void flush() { entityManager.flush(); }
}
