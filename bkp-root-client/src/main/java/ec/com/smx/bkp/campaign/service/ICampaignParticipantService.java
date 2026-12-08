package ec.com.smx.bkp.campaign.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.campaign.CampaignParticipantCreateRequest;
import ec.com.smx.bkp.vo.campaign.CampaignParticipantResponse;
import ec.com.smx.bkp.vo.campaign.CampaignParticipantUpdateRequest;
import ec.com.smx.bkp.vo.campaign.EligibleCampaignUserResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICampaignParticipantService {
    Page<EligibleCampaignUserResponse> eligible(CatalogContext context, UUID campaignId, String search, Pageable pageable);
    Page<CampaignParticipantResponse> list(CatalogContext context, UUID campaignId, Pageable pageable);
    CampaignParticipantResponse get(CatalogContext context, UUID campaignId, UUID id);
    CampaignParticipantResponse create(CatalogContext context, UUID campaignId, CampaignParticipantCreateRequest request);
    CampaignParticipantResponse update(CatalogContext context, UUID campaignId, UUID id, CampaignParticipantUpdateRequest request);
    void deactivate(CatalogContext context, UUID campaignId, UUID id, Integer version);
}
