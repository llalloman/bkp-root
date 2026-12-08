package ec.com.smx.bkp.vo.region;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import ec.com.smx.bkp.vo.common.VersionedRequest;

/** Complete replacement of an existing region. */
public record RegionUpdateRequest(@NotNull Integer version, @NotBlank @Size(max = 1024) String name, Integer zoneId, @NotNull UUID countryId) implements VersionedRequest { }
