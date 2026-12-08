package ec.com.smx.bkp.campaign.service;

import ec.com.smx.bkp.campaign.entity.CampaignEntity;
import ec.com.smx.bkp.campaign.repository.ICampaignRepository;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.AuthorizationTransactionLock;
import ec.com.smx.bkp.role.service.ICapabilityAuthorizationService;
import ec.com.smx.bkp.vo.role.Capability;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Checks capabilities against the enterprise and optional subsidiary of a campaign. */
@Component
public class CampaignAccessPolicy {
    private final ICapabilityAuthorizationService authorization;
    private final AuthorizationTransactionLock transactionLock;
    public CampaignAccessPolicy(ICapabilityAuthorizationService authorization, AuthorizationTransactionLock transactionLock) {
        this.authorization = authorization;
        this.transactionLock = transactionLock;
    }

    public void lockForWrite() { transactionLock.lockForCampaignWrite(); }

    public void requireCreate(CatalogContext context, UUID enterpriseId, UUID subsidiaryId) {
        if (!authorization.isAllowed(context.userId(), Capability.CAMPAIGN_CREATE, enterpriseId, subsidiaryId))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Campaign creation is not authorized");
    }

    public void require(CatalogContext context, CampaignEntity campaign, Capability capability) {
        if (campaign.getEnterprise() == null || !authorization.isAllowed(context.userId(), capability,
                campaign.getEnterprise().getId(), campaign.getSubsidiary() == null ? null : campaign.getSubsidiary().getId()))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Campaign not found");
    }

    public CampaignEntity findAccessible(ICampaignRepository campaigns, CatalogContext context, UUID id,
            Capability capability) {
        var result = capability == Capability.CAMPAIGN_READ
                ? campaigns.findActiveVisibleById(id, context.userId())
                : campaigns.findActiveByIdAndOwner(id, context.userId());
        CampaignEntity campaign = result
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Campaign not found"));
        require(context, campaign, capability);
        return campaign;
    }
}
