package ec.com.smx.bkp.vo.role;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

/** Public representation of role. */
public record RoleResponse(UUID id, Integer version, String roleName, UUID enterpriseId, AuditInfo audit) { }
