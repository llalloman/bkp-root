package ec.com.smx.bkp;
import java.util.Objects;
import ec.com.kruger.spring.boot.test.v3.SecurityUserInfoTestConfiguration;
import ec.com.smx.bkp.config.BkpRootConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@Import({BkpRootConfiguration.class, SecurityUserInfoTestConfiguration.class})
@SpringBootApplication(scanBasePackages = {"ec.com.smx.bkp"})
@Slf4j
public class AppBkpRootTestSpringBoot {

    /**
     * Main run spring boot app.
     *
     * @param args an array of {@link String} objects.
     */
    public static void main(String... args) {

        try {
            SpringApplication app = new SpringApplication(AppBkpRootTestSpringBoot.class);
            app.run(args);

        } catch (Exception throwable) {
            if (!Objects.equals(throwable.getClass().getName(),
                "org.springframework.boot.devtools.restart.SilentExitExceptionHandler$SilentExitException")
                && log.isTraceEnabled()) {
                log.error(
                    "*************************************Ha ocurrido una exception**********************************");
                log.error("Exception: {}", throwable.toString());
                log.error("Root Cause: {}", ExceptionUtils.getRootCause(throwable).toString());
            }
        }

    }
}
