package ec.com.smx.bkp.vo.role;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record UserRoleAssignmentCreateRequest(@NotNull UUID roleId, @NotNull RoleScope scope, UUID subsidiaryId) { }
