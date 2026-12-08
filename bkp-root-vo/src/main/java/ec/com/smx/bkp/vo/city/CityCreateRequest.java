package ec.com.smx.bkp.vo.city;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Input for a new city. */
public record CityCreateRequest(@NotBlank @Size(max = 1024) String name, @NotNull UUID countryId, UUID regionId) { }
