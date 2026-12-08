package ec.com.smx.bkp.campaign.repository;

import ec.com.smx.bkp.vo.campaign.EligibleCampaignUserResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IEligibleCampaignUserRepository {
    Page<EligibleCampaignUserResponse> findEligible(UUID enterpriseId, UUID subsidiaryId, String search, Pageable pageable);
}
