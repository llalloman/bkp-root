package ec.com.smx.bkp.vo.parameter;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import ec.com.kruger.validation.v3.javax.constraint.NotBlankConstraint;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Class VO for Parameters external process.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ParameterVo {
    @NotBlankConstraint
    @Size(max = 10, message = "Limit 10 characters")
    private String parameterCode;
    private Integer companyCode;
    @NotBlankConstraint
    private String parameterDescription;
    @NotBlankConstraint
    private String parameterValue;
    private String systemGroup;
    private String parameterStatus;
    private String registerUser;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT)
    private Instant registerDate;
    private String modifiedUser;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT)
    private Instant modifiedDate;
}
