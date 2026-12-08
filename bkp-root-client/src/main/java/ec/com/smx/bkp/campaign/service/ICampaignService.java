package ec.com.smx.bkp.campaign.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.campaign.CampaignCreateRequest;
import ec.com.smx.bkp.vo.campaign.CampaignResponse;
import ec.com.smx.bkp.vo.campaign.CampaignUpdateRequest;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICampaignService {
    Page<CampaignResponse> list(CatalogContext context, String search, Pageable pageable);
    CampaignResponse get(CatalogContext context, UUID id);
    CampaignResponse create(CatalogContext context, CampaignCreateRequest request);
    CampaignResponse update(CatalogContext context, UUID id, CampaignUpdateRequest request);
    void deactivate(CatalogContext context, UUID id, Integer version);
}
