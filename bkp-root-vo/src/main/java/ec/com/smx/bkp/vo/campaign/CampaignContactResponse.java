package ec.com.smx.bkp.vo.campaign;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

public record CampaignContactResponse(UUID id, UUID campaignId, Integer version, String name,
        String email, String phone, boolean quotationRecipient, AuditInfo audit) { }
