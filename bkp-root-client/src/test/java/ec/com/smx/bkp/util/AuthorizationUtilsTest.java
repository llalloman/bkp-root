package ec.com.smx.bkp.util;

import static org.junit.jupiter.api.Assertions.assertThrows;

import ec.com.kruger.keycloak.v3.util.KeycloakAuthorization;
import ec.com.kruger.security.sso.spring.v3.util.SecurityKeycloakUtil;
import ec.com.smx.bkp.common.BkpRootConstants;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;

/**
 * Authorization utils test.
 *
 * @author CWC on 05/11/2026.
 */
@ExtendWith(MockitoExtension.class)
class AuthorizationUtilsTest {

    /**
     * Test.
     *
     * @throws Exception
     */
    @Test
    void buildHeaderWithKeycloakAuthTest() throws Exception {
        HttpHeaders headers = new HttpHeaders();
        try (MockedStatic<KeycloakAuthorization> utilities = Mockito.mockStatic(
            KeycloakAuthorization.class)) {
            utilities.when(() -> KeycloakAuthorization.getAuthorization(BkpRootConstants.CLIENT_ID,
            BkpRootConstants.SECRET))
                .thenReturn(headers);
            HttpHeaders headers2 = AuthorizationUtils.getHeaderBySecret();
            Assertions.assertNotNull(headers2);
        }
    }

    /**
     * Test.
     */
    @Test
    void keycloakAuthTestFail() {
        Exception thrown = assertThrows(Exception.class, () -> {
            HttpHeaders headers = new HttpHeaders();
            try (MockedStatic<KeycloakAuthorization> utilities = Mockito.mockStatic(
                KeycloakAuthorization.class)) {
                utilities.when(() -> KeycloakAuthorization.getAuthorization(BkpRootConstants.CLIENT_ID,
                BkpRootConstants.SECRET))
                    .thenThrow(new Exception());
                HttpHeaders headers2 = AuthorizationUtils.getHeaderBySecret();
                Assertions.assertNotNull(headers2);
            }
        });
    }
}
