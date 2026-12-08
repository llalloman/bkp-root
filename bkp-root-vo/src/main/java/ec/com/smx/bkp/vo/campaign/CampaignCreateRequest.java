package ec.com.smx.bkp.vo.campaign;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public record CampaignCreateRequest(@NotBlank @Size(max = 200) String name,
        @Size(max = 2000) String objective, LocalDate periodStart, LocalDate periodEnd,
        @Size(max = 200) String brand, @Size(max = 200) String product, @NotNull UUID enterpriseId, UUID subsidiaryId) { }
