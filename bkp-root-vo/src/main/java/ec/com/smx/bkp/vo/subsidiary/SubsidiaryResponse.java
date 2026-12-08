package ec.com.smx.bkp.vo.subsidiary;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

public record SubsidiaryResponse(UUID id, UUID enterpriseId, Integer version, String code, String name, AuditInfo audit) { }
