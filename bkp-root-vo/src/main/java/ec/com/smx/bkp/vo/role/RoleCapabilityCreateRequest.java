package ec.com.smx.bkp.vo.role;

import jakarta.validation.constraints.NotNull;

public record RoleCapabilityCreateRequest(@NotNull Capability capability) { }
