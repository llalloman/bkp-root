package ec.com.smx.bkp.campaign.repository;

import ec.com.smx.bkp.campaign.entity.CampaignEntity;
import ec.com.smx.bkp.campaign.entity.CampaignParticipantEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class CampaignParticipantRepository implements ICampaignParticipantRepository {
    private final EntityManager entityManager;
    public CampaignParticipantRepository(EntityManager entityManager) { this.entityManager = entityManager; }

    @Override public Page<CampaignParticipantEntity> findActive(CampaignEntity campaign, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) throw new IllegalArgumentException("Invalid pagination");
        var participants = entityManager.createQuery("select p from CampaignParticipantEntity p join fetch p.user where p.campaign = :campaign and p.status = true order by p.id", CampaignParticipantEntity.class)
                .setParameter("campaign", campaign).setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize()).getResultList();
        long count = entityManager.createQuery("select count(p) from CampaignParticipantEntity p where p.campaign = :campaign and p.status = true", Long.class)
                .setParameter("campaign", campaign).getSingleResult();
        return new PageImpl<>(participants, pageable, count);
    }
    @Override public Optional<CampaignParticipantEntity> findActiveById(CampaignEntity campaign, UUID id) {
        return entityManager.createQuery("select p from CampaignParticipantEntity p join fetch p.user where p.campaign = :campaign and p.id = :id and p.status = true", CampaignParticipantEntity.class)
                .setParameter("campaign", campaign).setParameter("id", id)
                .setMaxResults(1).getResultList().stream().findFirst();
    }
    @Override public boolean hasActive(CampaignEntity campaign) {
        return !entityManager.createQuery("select 1 from CampaignParticipantEntity p where p.campaign = :campaign and p.status = true", Integer.class)
                .setParameter("campaign", campaign).setMaxResults(1).getResultList().isEmpty();
    }
    @Override public boolean hasActiveUser(CampaignEntity campaign, UUID userId) {
        return !entityManager.createQuery("select 1 from CampaignParticipantEntity p where p.campaign = :campaign and p.user.id = :userId and p.status = true", Integer.class)
                .setParameter("campaign", campaign).setParameter("userId", userId).setMaxResults(1).getResultList().isEmpty();
    }
    @Override public void save(CampaignParticipantEntity participant) { entityManager.persist(participant); }
    @Override public void flush() { entityManager.flush(); }
}
