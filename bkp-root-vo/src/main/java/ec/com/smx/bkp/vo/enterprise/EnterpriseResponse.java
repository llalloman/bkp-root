package ec.com.smx.bkp.vo.enterprise;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

/** Public representation of enterprise. */
public record EnterpriseResponse(UUID id, Integer version, String companyName, Integer complaintsLimitAnswerTime,
        Integer goalSurveys, Integer npsGoalEnterprise, Integer npsGoalEstablishment, String phone, String logoPath,
        String logoMime, String logoBase64, UUID countryId, AuditInfo audit) { }
