package ec.com.smx.bkp.vo.establishment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Input for a new establishment. */
public record EstablishmentCreateRequest(
        @NotBlank @Size(max = 1024) String name,
        @NotBlank @Size(max = 1024) String address,
        @NotBlank @Size(max = 1024) String code,
        @NotBlank @Size(max = 1024) String regionName,
        @NotNull UUID cityId,
        @NotNull UUID formatId,
        @NotNull UUID enterpriseId,
        UUID managerId,
        @NotNull UUID regionId) { }
