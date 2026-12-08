package ec.com.smx.bkp.vo.role;

import java.util.UUID;

/** A capability is scoped to its own enterprise, never combined across roles. */
public record EnterpriseCapabilityResponse(UUID enterpriseId, Capability capability, RoleScope scope, UUID subsidiaryId) { }
