package ec.com.smx.bkp.vo.country;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ec.com.smx.bkp.vo.common.VersionedRequest;

/** Complete replacement of an existing country. */
public record CountryUpdateRequest(@NotNull Integer version, @NotBlank @Size(max = 1024) String name, @NotBlank @Size(max = 1024) String code, @NotBlank @Size(max = 1024) String phoneCode) implements VersionedRequest { }
