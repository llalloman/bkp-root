package ec.com.smx.bkp.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class LocalKeycloakCatalogSecurityConfigurationTest {
    @Test
    void mapsOnlyRealmAndConfiguredClientRoles() {
        Jwt jwt = Jwt.withTokenValue("test").header("alg", "none").subject("user")
                .claim("realm_access", Map.of("roles", List.of("ADMIN")))
                .claim("resource_access", Map.of("angular-client", Map.of("roles", List.of("USER")),
                        "other-client", Map.of("roles", List.of("OTHER"))))
                .build();
        var authorities = LocalKeycloakCatalogSecurityConfiguration.authorities(jwt, "angular-client");
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_USER")));
        assertFalse(authorities.contains(new SimpleGrantedAuthority("ROLE_OTHER")));
    }
}
