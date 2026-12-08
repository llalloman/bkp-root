package ec.com.smx.bkp.vo.campaign;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CampaignParticipantUpdateRequest(@NotNull @PositiveOrZero Integer version,
        @Size(max = 100) String participantRole) { }
