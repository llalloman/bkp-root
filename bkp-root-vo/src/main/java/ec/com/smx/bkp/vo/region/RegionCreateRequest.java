package ec.com.smx.bkp.vo.region;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Input for a new region. */
public record RegionCreateRequest(@NotBlank @Size(max = 1024) String name, Integer zoneId, @NotNull UUID countryId) { }
