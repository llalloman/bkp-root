package ec.com.smx.bkp.config;

import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Uses the application's context path as the local Swagger request base. */
@Configuration(proxyBeanMethods = false)
@Profile("CONSOLA")
public class LocalSwaggerServerConfiguration {

    @Bean
    GlobalOpenApiCustomizer localSwaggerServerCustomizer(
            @Value("${server.servlet.context-path:/}") String contextPath) {
        return openApi -> openApi.setServers(List.of(new Server().url(contextPath).description("Aplicación local")));
    }
}
