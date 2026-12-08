package ec.com.smx.bkp.vo.format;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

/** Public representation of format. */
public record FormatResponse(UUID id, Integer version, String name, Integer goalComplaints,
        Integer goalCongratulations, Integer goalSurveys, byte[] logo, String type, UUID enterpriseId, UUID subsidiaryId,
        AuditInfo audit) { }
