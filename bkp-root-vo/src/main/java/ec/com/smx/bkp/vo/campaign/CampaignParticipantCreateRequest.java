package ec.com.smx.bkp.vo.campaign;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CampaignParticipantCreateRequest(@NotNull UUID userId, @Size(max = 100) String participantRole) { }
