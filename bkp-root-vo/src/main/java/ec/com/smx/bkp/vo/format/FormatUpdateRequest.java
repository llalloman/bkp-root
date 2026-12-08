package ec.com.smx.bkp.vo.format;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import ec.com.smx.bkp.vo.common.VersionedRequest;

/** Complete replacement of an existing format. */
public record FormatUpdateRequest(@NotNull Integer version, @NotBlank @Size(max = 1024) String name, @NotNull Integer goalComplaints, @NotNull Integer goalCongratulations, @NotNull Integer goalSurveys, @Size(max = 1048576) byte[] logo, @Size(max = 1024) String type, @NotNull UUID enterpriseId) implements VersionedRequest { }
