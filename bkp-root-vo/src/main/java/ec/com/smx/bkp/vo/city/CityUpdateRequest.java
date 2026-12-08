package ec.com.smx.bkp.vo.city;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import ec.com.smx.bkp.vo.common.VersionedRequest;

/** Complete replacement of an existing city. */
public record CityUpdateRequest(@NotNull Integer version, @NotBlank @Size(max = 1024) String name, @NotNull UUID countryId, UUID regionId) implements VersionedRequest { }
