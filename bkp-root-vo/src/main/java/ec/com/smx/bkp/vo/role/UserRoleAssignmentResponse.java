package ec.com.smx.bkp.vo.role;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

public record UserRoleAssignmentResponse(UUID id, UUID userId, UUID roleId, UUID enterpriseId,
        RoleScope scope, UUID subsidiaryId, Integer version, AuditInfo audit) { }
