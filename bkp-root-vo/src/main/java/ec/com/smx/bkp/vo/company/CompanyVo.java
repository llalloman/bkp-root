package ec.com.smx.bkp.vo.company;

import ec.com.kruger.validation.v3.javax.constraint.PositiveIntConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Class VO for a company external process.
 *
 * @author CWC on 05/08/2024.
 * @version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CompanyVo {
    @PositiveIntConstraint
    private Integer codigoCompania;
    private String nombreCompania;
    private String numeroRuc;
    private Integer estadoCompaniaTIC;
    private String estadoCompania;
    private String codigoCiudad;
    private String razonSocialCompania;
    private String direccionMatriz;
    private String nombreComercialCompania;
    private String resolucionContribuyenteEspecial;
    private String telefonoCompania;
    private String claseContribuyente;
}
