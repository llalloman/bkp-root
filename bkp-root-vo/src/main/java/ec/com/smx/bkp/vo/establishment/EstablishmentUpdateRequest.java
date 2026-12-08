package ec.com.smx.bkp.vo.establishment;

import ec.com.smx.bkp.vo.common.VersionedRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Complete replacement of an existing establishment. */
public record EstablishmentUpdateRequest(
        @NotNull Integer version,
        @NotBlank @Size(max = 1024) String name,
        @NotBlank @Size(max = 1024) String address,
        @NotBlank @Size(max = 1024) String code,
        @NotBlank @Size(max = 1024) String regionName,
        @NotNull UUID cityId,
        @NotNull UUID formatId,
        @NotNull UUID enterpriseId,
        UUID managerId,
        @NotNull UUID regionId) implements VersionedRequest { }
