package ec.com.smx.bkp.vo.enterprise;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import ec.com.smx.bkp.vo.common.VersionedRequest;

/** Complete replacement of an existing enterprise. */
public record EnterpriseUpdateRequest(@NotNull Integer version, @NotBlank @Size(max = 1024) String companyName, @NotNull Integer complaintsLimitAnswerTime, @NotNull Integer goalSurveys, @NotNull Integer npsGoalEnterprise, @NotNull Integer npsGoalEstablishment, @NotNull @Size(max = 1024) String phone, @Size(max = 1024) String logoPath, @Size(max = 1024) String logoMime, @Size(max = 1400000) String logoBase64, @NotNull UUID countryId) implements VersionedRequest { }
