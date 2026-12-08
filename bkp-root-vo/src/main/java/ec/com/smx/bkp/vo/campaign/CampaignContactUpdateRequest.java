package ec.com.smx.bkp.vo.campaign;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CampaignContactUpdateRequest(@NotNull @PositiveOrZero Integer version,
        @NotBlank @Size(max = 200) String name, @Email @Size(max = 254) String email,
        @Size(max = 40) String phone, Boolean quotationRecipient) { }
