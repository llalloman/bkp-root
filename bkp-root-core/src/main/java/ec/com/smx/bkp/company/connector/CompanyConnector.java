package ec.com.smx.bkp.company.connector;

import ec.com.kruger.utilitario.loggin.v3.util.AmbienteConstantes;
import ec.com.smx.bkp.common.BkpRootConstants;
import ec.com.smx.bkp.util.AuthorizationUtils;
import ec.com.smx.bkp.vo.company.CompanyVo;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Company connector implementation.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@Lazy
@Component
public class CompanyConnector implements ICompanyConnector {

    /**
     * {@inheritDoc}
     */
    @Override
    public CompanyVo findUniqueCompany(Integer companyCode) {
        String url = AmbienteConstantes.DOMINIO_ACTUAL.concat(BkpRootConstants.URL_GET_COMPANY);
        HttpHeaders headers = AuthorizationUtils.getHeaderBySecret();
        final HttpEntity<CompanyVo> httpEntity = new HttpEntity<>(CompanyVo.builder().codigoCompania(companyCode).build(), headers);
        ResponseEntity<CompanyVo> response = new RestTemplate().exchange(
            url,
            HttpMethod.POST,
            httpEntity,
            new ParameterizedTypeReference<>() {});
        return response.getBody();
    }
}
