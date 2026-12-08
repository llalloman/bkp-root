package ec.com.smx.bkp.controller.preferences;

import ec.com.kruger.security.sso.spring.v3.util.KeycloakUserDTO;
import ec.com.kruger.security.sso.spring.v3.util.SecurityKeycloakUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Resolves the company and user only from the server-validated security context. */
@Component
public class PreferencesIdentity {
    public record Identity(int companyCode, String userId) {}

    public Identity current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        KeycloakUserDTO user = SecurityKeycloakUtil.getCurrentUserLogin();
        if (user == null || user.getCompanyID() == null || user.getUserID() == null
                || user.getUserID().isBlank() || user.getUserID().length() > 255) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Verified company and user claims are required");
        }
        return new Identity(user.getCompanyID(), user.getUserID());
    }
}
