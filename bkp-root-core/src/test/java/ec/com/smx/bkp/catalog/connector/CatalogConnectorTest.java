package ec.com.smx.bkp.catalog.connector;

import java.util.ArrayList;
import java.util.List;
import ec.com.kruger.spring.vo.v3.common.BaseResponseVo;
import ec.com.kruger.utilitario.loggin.v3.util.AmbienteConstantes;
import ec.com.smx.bkp.common.BkpRootConstants;
import ec.com.smx.bkp.util.AuthorizationUtils;
import ec.com.smx.bkp.vo.catalog.CatalogId;
import ec.com.smx.bkp.vo.catalog.CatalogVo;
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
 * Catalog connector test.
 *
 * @author CWC on 05/11/2026.
 */
@ExtendWith(MockitoExtension.class)
class CatalogConnectorTest {

    @InjectMocks
    private CatalogConnector catalogConnector;

    /**
     * Test.
     */
    @Test
    void testGetCatalogList() {
        List<CatalogVo> expectedResponseCatalog = new ArrayList<>();
        CatalogId id = new CatalogId("1",1);
        expectedResponseCatalog.add(CatalogVo.builder().id(id).build());
        BaseResponseVo<Object> responseBase = BaseResponseVo.builder().data(expectedResponseCatalog).build();
        ResponseEntity<BaseResponseVo<Object>> response = ResponseEntity.ok(responseBase);
        String url = AmbienteConstantes.DOMINIO_ACTUAL.concat(BkpRootConstants.URL_GET_CATALOG_LIST)
            .concat("1");
        try (MockedConstruction<RestTemplate> mocked = Mockito.mockConstruction(RestTemplate.class,
            (mock, context) -> {
                Mockito.doReturn(response).when(mock).exchange(
                    url,
                    HttpMethod.GET,
                        new HttpEntity<BaseResponseVo<Object>>(new HttpHeaders()),
                    new ParameterizedTypeReference<BaseResponseVo<Object>>() {
                    });
            })) {

            // Mock static class AuthorizationUtils
            try (MockedStatic<AuthorizationUtils> utilities = Mockito
                    .mockStatic(AuthorizationUtils.class)) {
                utilities.when(AuthorizationUtils::getHeaderBySecret).thenReturn(new HttpHeaders());

                List<CatalogVo> actualResponse = catalogConnector.getCatalogs("1");

                Assertions.assertEquals(expectedResponseCatalog, actualResponse);
            }

        }
    }
}
