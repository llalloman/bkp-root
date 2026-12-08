package ec.com.smx.bkp.vo.campaign;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.time.LocalDate;
import java.util.UUID;

public record CampaignResponse(UUID id, UUID enterpriseId, UUID subsidiaryId, Integer version, String name, String objective,
        LocalDate periodStart, LocalDate periodEnd, String brand, String product,
        String commercialStatus, AuditInfo audit) { }
