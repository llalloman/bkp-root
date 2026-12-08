package ec.com.smx.bkp.vo.country;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Input for a new country. */
public record CountryCreateRequest(@NotBlank @Size(max = 1024) String name, @NotBlank @Size(max = 1024) String code, @NotBlank @Size(max = 1024) String phoneCode) { }
