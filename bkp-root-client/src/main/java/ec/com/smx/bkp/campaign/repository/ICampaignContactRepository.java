package ec.com.smx.bkp.campaign.repository;

import ec.com.smx.bkp.campaign.entity.CampaignContactEntity;
import ec.com.smx.bkp.campaign.entity.CampaignEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICampaignContactRepository {
    Page<CampaignContactEntity> findActive(CampaignEntity campaign, Pageable pageable);
    Optional<CampaignContactEntity> findActiveById(CampaignEntity campaign, UUID id);
    boolean hasActive(CampaignEntity campaign);
    void save(CampaignContactEntity contact);
    void flush();
}
