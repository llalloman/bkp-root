package ec.com.smx.bkp.util;

import ec.com.kruger.keycloak.v3.util.KeycloakAuthorization;
import ec.com.smx.bkp.common.BkpRootConstants;
import ec.com.smx.bkp.exception.BkpRootRuntimeException;
import org.springframework.http.HttpHeaders;

/**
 * Authorization utils.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0.0
 */
public final class AuthorizationUtils {

    private AuthorizationUtils() {
        super();
    }

    /**
     * Get the token for the client secret.
     *
     * @return HttpHeaders instance
     * @author CWC on 05/11/2026.
     */
    public static HttpHeaders getHeaderBySecret() {
        try {
            return KeycloakAuthorization.getAuthorization(BkpRootConstants.CLIENT_ID,
            BkpRootConstants.SECRET);
        } catch (Exception e) {
            throw new BkpRootRuntimeException("Error to get token authorization", e);
        }
    }

}
