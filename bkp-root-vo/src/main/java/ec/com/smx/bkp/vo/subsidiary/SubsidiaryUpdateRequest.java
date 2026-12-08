package ec.com.smx.bkp.vo.subsidiary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record SubsidiaryUpdateRequest(@NotNull @PositiveOrZero Integer version,
        @NotBlank @Size(max = 100) String code, @NotBlank @Size(max = 200) String name) { }
