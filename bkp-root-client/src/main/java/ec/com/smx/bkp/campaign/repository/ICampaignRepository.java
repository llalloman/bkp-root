package ec.com.smx.bkp.campaign.repository;

import ec.com.kruger.spring.orm.v3.repository.IQueryDslBaseRepository;
import ec.com.smx.bkp.campaign.entity.CampaignEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICampaignRepository extends IQueryDslBaseRepository<CampaignEntity> {
    Optional<CampaignEntity> findActiveByIdAndOwner(UUID id, String owner);
    Optional<CampaignEntity> findActiveVisibleById(UUID id, String subject);
    Page<CampaignEntity> findActiveVisible(String subject, String search, Pageable pageable);
    void flush();
}
