package ec.com.smx.bkp.vo.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Input for a new role. */
public record RoleCreateRequest(@NotBlank @Size(max = 1024) String roleName, @NotNull UUID enterpriseId) { }
