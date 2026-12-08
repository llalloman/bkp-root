package ec.com.smx.bkp.vo.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import ec.com.smx.bkp.vo.common.VersionedRequest;

/** Complete replacement of an existing role. */
public record RoleUpdateRequest(@NotNull Integer version, @NotBlank @Size(max = 1024) String roleName, @NotNull UUID enterpriseId) implements VersionedRequest { }
