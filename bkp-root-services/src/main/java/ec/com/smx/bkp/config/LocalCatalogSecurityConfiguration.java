package ec.com.smx.bkp.config;

import ec.com.smx.bkp.controller.catalogcommon.LocalCatalogAccess;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/** Temporary local-only access to the eight catalog APIs. */
@Configuration(proxyBeanMethods = false)
@Profile("CONSOLA")
@ConditionalOnExpression("'${bkp.catalog.local-auth-disabled:false}' == 'true' and '${bkp.catalog.local-keycloak-enabled:false}' == 'false'")
public class LocalCatalogSecurityConfiguration {
    @Bean
    @Order(1)
    SecurityFilterChain localCatalogSecurityFilterChain(HttpSecurity http) throws Exception {
        return http.securityMatcher("/api/v1/countries/**", "/api/v1/enterprises/**", "/api/v1/regions/**",
                    "/api/v1/cities/**", "/api/v1/formats/**", "/api/v1/users/**",
                    "/api/v1/roles/**", "/api/v1/establishments/**")
                .authorizeHttpRequests(auth -> auth.anyRequest().access((authentication, context) ->
                        new AuthorizationDecision(LocalCatalogAccess.isLoopback(context.getRequest()))))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }
}
