package ec.com.smx.bkp.vo.subsidiary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record SubsidiaryCreateRequest(@NotNull UUID enterpriseId, @NotBlank @Size(max = 100) String code,
        @NotBlank @Size(max = 200) String name) { }
