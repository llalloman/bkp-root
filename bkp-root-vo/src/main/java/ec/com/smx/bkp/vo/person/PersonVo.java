package ec.com.smx.bkp.vo.person;

import ec.com.kruger.validation.v3.javax.constraint.Cedula;
import ec.com.kruger.validation.v3.javax.constraint.NotBlankConstraint;
import ec.com.smx.bkp.vo.common.BaseAuditableVo;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import jakarta.validation.constraints.Email;

/**
 * Class VO for a person process.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class PersonVo extends BaseAuditableVo {
    private String personId;

    @NotBlankConstraint
    @Cedula(message = "Invalid documentNumber")
    @Size(max = 10, message = "Limit 10 characters")
    private String documentNumber;
    @NotBlankConstraint
    private String firstName;
    @NotBlankConstraint
    private String lastName;
    @Email
    private String email;
    private String createdUsername;
    private String modifiedUsername;
}
