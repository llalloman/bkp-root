package ec.com.smx.bkp.vo.role;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

public record RoleCapabilityResponse(UUID id, UUID roleId, UUID enterpriseId, Capability capability,
        Integer version, AuditInfo audit) { }
