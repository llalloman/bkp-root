package ec.com.smx.bkp.controller.catalogcommon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;

import ec.com.kruger.security.sso.spring.v3.util.KeycloakUserDTO;
import ec.com.kruger.security.sso.spring.v3.util.SecurityKeycloakUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

class CatalogAccessTest {
    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void auditIdentityUsesJwtSubjectRatherThanCorporateProfileId() {
        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "none")
                .subject("keycloak-subject").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, java.util.List.of()));
        KeycloakUserDTO profile = new KeycloakUserDTO();
        profile.setCompanyID(7);
        profile.setUserID("corporate-profile-id");
        try (var mocked = mockStatic(SecurityKeycloakUtil.class)) {
            mocked.when(SecurityKeycloakUtil::getCurrentUserLogin).thenReturn(profile);
            var context = new CatalogAccess("ADMIN", new MockEnvironment())
                    .context(new MockHttpServletRequest(), false);
            assertEquals("keycloak-subject", context.userId());
            assertEquals(7, context.companyCode());
        }
    }

    @Test
    void readsCompanyFromCorporateProfileInJwt() {
        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "none").subject("user")
                .claim("profile", "{\"companyID\":7}").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt,
                java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))));
        var context = new CatalogAccess("ADMIN", new MockEnvironment())
                .context(new MockHttpServletRequest(), true);
        assertEquals(7, context.companyCode());
    }

    @Test
    void rejectsJwtWithoutSubject() {
        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "none").claim("test", "value").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, java.util.List.of()));
        KeycloakUserDTO profile = new KeycloakUserDTO();
        profile.setCompanyID(7);
        try (var mocked = mockStatic(SecurityKeycloakUtil.class)) {
            mocked.when(SecurityKeycloakUtil::getCurrentUserLogin).thenReturn(profile);
            assertThrows(ResponseStatusException.class, () -> new CatalogAccess("ADMIN", new MockEnvironment())
                    .context(new MockHttpServletRequest(), false));
        }
    }
}
