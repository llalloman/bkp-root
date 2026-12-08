package ec.com.smx.bkp;

import ec.com.kruger.security.sso.spring.v3.config.SwaggerConfig;
import ec.com.kruger.spring.ws.v3.config.WebConfig;
import ec.com.smx.bkp.config.BkpRootConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import ec.com.kruger.security.sso.spring.v3.config.SecurityCorsConfig;

import java.util.Arrays;

/**
 * Main class to run spring boot app.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0.0
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = "ec.com.smx.bkp")
@Import({SecurityCorsConfig.class, WebConfig.class, BkpRootConfiguration.class, SwaggerConfig.class})
@Slf4j
public class BkpRootSpringBootApplication extends SpringBootServletInitializer implements WebMvcConfigurer {

    /**
     * Main method App
     *
     * @param args The args
     */
    public static void main(String... args) {
        SpringApplication.run(BkpRootSpringBootApplication.class, args);
    }

    /**
     * commandLineRunner.
     *
     * @param ctx the ctx
     * @return CommandLineRunner instance
     */
    @Bean
    public CommandLineRunner commandLineRunner(ListableBeanFactory ctx) {
        if (log.isDebugEnabled()) {
            log.debug("Beans Loaded by Spring Boot:{}", ctx.getBeanDefinitionCount());
        }
        return args -> {
            if (log.isDebugEnabled()) {
                String[] beanNames = ctx.getBeanDefinitionNames();
                Arrays.sort(beanNames);
                for (String beanName : beanNames) {
                    log.debug("Bean:{}", beanName);
                }
            }
        };
    }

    /**
     * Add cross
     *
     * @param registry The registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**").allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE");
    }
}
