package ec.com.smx.bkp.vo.campaign;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

public record CampaignParticipantResponse(UUID id, UUID campaignId, UUID userId, String username,
        String name, Integer version, String participantRole, AuditInfo audit) { }
