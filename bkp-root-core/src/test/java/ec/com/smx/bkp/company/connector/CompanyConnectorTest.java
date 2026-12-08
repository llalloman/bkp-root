package ec.com.smx.bkp.company.connector;

import ec.com.kruger.utilitario.loggin.v3.util.AmbienteConstantes;
import ec.com.smx.bkp.common.BkpRootConstants;
import ec.com.smx.bkp.util.AuthorizationUtils;
import ec.com.smx.bkp.vo.company.CompanyVo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

/**
 * Company connector test.
 *
 * @author CWC on 05/11/2026.
 */
@ExtendWith(MockitoExtension.class)
class CompanyConnectorTest {

    @InjectMocks
    private CompanyConnector companyConnector;

    /**
     * Test.
     */
    @Test
    void company() {
        Integer companyCode = 1;
        CompanyVo expectedCompany = new CompanyVo();
        expectedCompany.setNumeroRuc("1790016919001");
        expectedCompany.setNombreCompania("CORPORACIÓN FAVORITA C.A.");
        expectedCompany.setCodigoCiudad("ECU.UIO");

      CompanyVo requestBody = CompanyVo.builder().codigoCompania(companyCode).build();

        String url = AmbienteConstantes.DOMINIO_ACTUAL.concat(BkpRootConstants.URL_GET_COMPANY);
        ResponseEntity<CompanyVo> response = ResponseEntity.ok(expectedCompany);
        // Mock rest template
          try (MockedConstruction<RestTemplate> mocked = Mockito.mockConstruction(RestTemplate.class,
            (mock, context) -> {
              Mockito.doReturn(response).when(mock).exchange(url, HttpMethod.POST,
                new HttpEntity<>(requestBody, new HttpHeaders()),
                new ParameterizedTypeReference<CompanyVo>() {
                });
            })) {

            // Mock static class AuthorizationUtils
            try (MockedStatic<AuthorizationUtils> utilities = Mockito
                .mockStatic(AuthorizationUtils.class)) {
                utilities.when(AuthorizationUtils::getHeaderBySecret).thenReturn(new HttpHeaders());

                CompanyVo actualResponse = companyConnector.findUniqueCompany(companyCode);

                Assertions.assertEquals(expectedCompany, actualResponse);
            }
        }
    }
}
