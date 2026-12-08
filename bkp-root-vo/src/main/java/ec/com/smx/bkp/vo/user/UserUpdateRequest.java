package ec.com.smx.bkp.vo.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import ec.com.smx.bkp.vo.common.VersionedRequest;

/** Complete replacement of an existing user. */
public record UserUpdateRequest(@NotNull Integer version, @NotBlank @Size(max = 1024) String username, @NotBlank @Size(max = 1024) @Email String email, @NotBlank @Size(max = 1024) String name, @NotNull Boolean busy, @Size(max = 255) @Pattern(regexp = "\\S+") String identitySubject) implements VersionedRequest { }
