package ec.com.smx.bkp.parameter.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;

/**
 * Parameters entity.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "SCSPETPARAMETRO")
public class ParametersEntity {

    @Id
    @Column(name = "CODIGOPARAMETRO")
    private String parameterCode;

    @Column(name = "CODIGOCOMPANIA")
    private Integer companyCode;

    @Column(name = "DESCRIPCIONPARAMETRO")
    private String parameterDescription;

    @Column(name = "VALORPARAMETRO")
    private String parameterValue;

    @Column(name = "GRUPOSISTEMA")
    private String systemGroup;

    @Column(name = "ESTADO")
    private String parameterStatus;

    @Column(name = "USUARIOREGISTRO")
    private String registerUser;

    @Column(name = "FECHAREGISTRO")
    private Instant registerDate;

    @Column(name = "USUARIOMODIFICACION")
    private String modifiedUser;

    @Column(name = "FECHAMODIFICACION")
    private Instant modifiedDate;

}
