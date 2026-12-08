package ec.com.smx.bkp.controller.user;

import ec.com.smx.bkp.user.service.CurrentUserIdentity;
import ec.com.smx.bkp.user.service.ICurrentUserProfileService;
import ec.com.smx.bkp.vo.user.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("CONSOLA")
@ConditionalOnProperty(name = "bkp.catalog.local-keycloak-enabled", havingValue = "true")
@RequestMapping("/api/v1/me/profile")
public class CurrentUserProfileController {
    private final ICurrentUserProfileService service;

    public CurrentUserProfileController(ICurrentUserProfileService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UserResponse> resolve(HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken jwt) || !auth.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Validated JWT required");
        }
        var token = jwt.getToken();
        var result = service.resolve(new CurrentUserIdentity(token.getSubject(), token.getClaimAsString("preferred_username"),
                token.getClaimAsString("email"), token.getClaimAsString("name"), request.getRemoteAddr()));
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK).body(result.user());
    }
}
