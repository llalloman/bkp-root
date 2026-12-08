package ec.com.smx.bkp.campaign.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.campaign.CampaignContactCreateRequest;
import ec.com.smx.bkp.vo.campaign.CampaignContactUpdateRequest;
import ec.com.smx.bkp.vo.campaign.CampaignContactResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICampaignContactService {
    Page<CampaignContactResponse> list(CatalogContext context, UUID campaignId, Pageable pageable);
    CampaignContactResponse get(CatalogContext context, UUID campaignId, UUID contactId);
    CampaignContactResponse create(CatalogContext context, UUID campaignId, CampaignContactCreateRequest request);
    CampaignContactResponse update(CatalogContext context, UUID campaignId, UUID contactId, CampaignContactUpdateRequest request);
    void deactivate(CatalogContext context, UUID campaignId, UUID contactId, Integer version);
}
