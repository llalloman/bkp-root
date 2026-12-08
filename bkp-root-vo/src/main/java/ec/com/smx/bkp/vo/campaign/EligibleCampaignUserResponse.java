package ec.com.smx.bkp.vo.campaign;

import java.util.UUID;

/** Minimal candidate details for a campaign participant selector. */
public record EligibleCampaignUserResponse(UUID id, String username, String name) { }
