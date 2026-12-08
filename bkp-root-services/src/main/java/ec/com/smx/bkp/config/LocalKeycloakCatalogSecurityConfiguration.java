package ec.com.smx.bkp.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/** Local Keycloak integration for the booking catalog endpoints. */
@Configuration(proxyBeanMethods = false)
@Profile("CONSOLA")
@ConditionalOnProperty(name = "bkp.catalog.local-keycloak-enabled", havingValue = "true")
public class LocalKeycloakCatalogSecurityConfiguration {
    @Bean
    @Order(1)
    SecurityFilterChain localKeycloakCatalogFilterChain(HttpSecurity http, JwtDecoder catalogJwtDecoder,
            @Value("${bkp.catalog.keycloak-client-id:angular-client}") String clientId,
            @Value("${bkp.catalog.cors-allowed-origin:http://localhost:4200}") String allowedOrigin) throws Exception {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> authorities(jwt, clientId));
        return http.securityMatcher("/api/v1/countries/**", "/api/v1/enterprises/**", "/api/v1/regions/**",
                    "/api/v1/cities/**", "/api/v1/formats/**", "/api/v1/users/**",
                    "/api/v1/roles/**", "/api/v1/establishments/**", "/api/v1/subsidiaries/**", "/api/v1/me/profile", "/api/v1/me/capabilities", "/api/v1/me/subsidiaries", "/api/v1/me/enterprises", "/api/v1/campaigns/**")
                .cors(cors -> cors.configurationSource(localCors(allowedOrigin)))
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.decoder(catalogJwtDecoder)
                        .jwtAuthenticationConverter(converter)))
                .build();
    }

    private static CorsConfigurationSource localCors(String allowedOrigin) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(allowedOrigin));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setMaxAge(600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    JwtDecoder catalogJwtDecoder(@Value("${bkp.catalog.keycloak-issuer-uri}") String issuer,
            @Value("${bkp.catalog.keycloak-audience:}") String audience) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(issuer + "/protocol/openid-connect/certs").build();
        var issuerValidator = JwtValidators.createDefaultWithIssuer(issuer);
        if (audience == null || audience.isBlank()) {
            decoder.setJwtValidator(issuerValidator);
        } else {
            String expectedAudience = audience.trim();
            decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerValidator,
                    jwt -> jwt.getAudience() != null && jwt.getAudience().contains(expectedAudience)
                            ? OAuth2TokenValidatorResult.success()
                            : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Invalid token audience", null))));
        }
        return decoder;
    }

    static Collection<GrantedAuthority> authorities(Jwt jwt, String clientId) {
        Collection<GrantedAuthority> result = new ArrayList<>();
        Collection<GrantedAuthority> scopes = new JwtGrantedAuthoritiesConverter().convert(jwt);
        if (scopes != null) result.addAll(scopes);
        addRoles(result, jwt.getClaim("realm_access"));
        Object resources = jwt.getClaim("resource_access");
        if (resources instanceof Map<?, ?> clients) addRoles(result, clients.get(clientId));
        return result;
    }

    private static void addRoles(Collection<GrantedAuthority> result, Object access) {
        if (access instanceof Map<?, ?> map && map.get("roles") instanceof Collection<?> roles) {
            roles.stream().filter(String.class::isInstance).map(String.class::cast)
                    .filter(role -> !role.isBlank())
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role)).forEach(result::add);
        }
    }
}
