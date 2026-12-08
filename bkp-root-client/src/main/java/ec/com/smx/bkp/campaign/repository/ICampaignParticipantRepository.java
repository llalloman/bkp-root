package ec.com.smx.bkp.campaign.repository;

import ec.com.smx.bkp.campaign.entity.CampaignEntity;
import ec.com.smx.bkp.campaign.entity.CampaignParticipantEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICampaignParticipantRepository {
    Page<CampaignParticipantEntity> findActive(CampaignEntity campaign, Pageable pageable);
    Optional<CampaignParticipantEntity> findActiveById(CampaignEntity campaign, UUID id);
    boolean hasActive(CampaignEntity campaign);
    boolean hasActiveUser(CampaignEntity campaign, UUID userId);
    void save(CampaignParticipantEntity participant);
    void flush();
}
