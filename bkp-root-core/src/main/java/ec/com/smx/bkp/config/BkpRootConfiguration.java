package ec.com.smx.bkp.config;

import ec.com.kruger.spring.orm.jpa.v3.config.SecurityAuditListenerConfig;
import ec.com.smx.frameworkv2.security.view.v3.UserView;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import jakarta.persistence.EntityManagerFactory;

import ec.com.kruger.ss.v3.integration.RemoteStorageService;
import ec.com.kruger.ss.v3.integration.SftpStorageService;
import java.nio.charset.StandardCharsets;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;


/**
 * BkpRoot spring configuration.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@EntityScan(basePackageClasses = UserView.class, basePackages = "ec.com.smx.bkp")
@EnableJpaRepositories(basePackages = "ec.com.smx.bkp")
@ComponentScan(basePackages = "ec.com.smx.bkp")
@Configuration
@EnableTransactionManagement
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@Import(SecurityAuditListenerConfig.class)
public class BkpRootConfiguration {

    /**
     * <p>
     * transactionManager.
     * </p>
     *
     * @param emf a {@link EntityManagerFactory} object.
     * @return a {@link org.springframework.transaction.PlatformTransactionManager} object.
     */
    @Bean
    public PlatformTransactionManager jpaTransactionManager(EntityManagerFactory emf) {
        JpaTransactionManager txManager = new JpaTransactionManager();
        txManager.setEntityManagerFactory(emf);
        return txManager;
    }


    /**
     * Proveedor de servicio de almacenamiento remoto SFTP con pool de conexiones y timeouts configurables.
     *
     * @param environment Entorno de configuración de Spring para resolver propiedades SFTP.
     * @return RemoteStorageService Instancia configurada para SFTP.
     */
    @Bean
    public RemoteStorageService sftpStorageService(Environment environment) {
        String host = environment.getProperty("sftp.host", "localhost");
        Integer port = environment.getProperty("sftp.port", Integer.class, 22);
        String user = environment.getProperty("sftp.user", "sftpuser");
        String privateKeyContent = environment.getProperty("sftp.private_key", "");
        String password = environment.getProperty("sftp.password", "");
        Integer poolSize = environment.getProperty("sftp.pool_size", Integer.class, 20);
        Long sessionWaitTimeoutMs = environment.getProperty("sftp.session_wait_timeout_ms", Long.class, 60_000L);
        Integer connectTimeoutMs = environment.getProperty("sftp.connect_timeout_ms", Integer.class, 10_000);

        if (StringUtils.isNotBlank(privateKeyContent)) {
            String normalizedPrivateKey = privateKeyContent.replace("\\n", "\n").trim();
            Resource keyResource = new ByteArrayResource(
                normalizedPrivateKey.getBytes(StandardCharsets.UTF_8));
            return new SftpStorageService(
                host, port, user, keyResource, poolSize, sessionWaitTimeoutMs, connectTimeoutMs);
        }
        return new SftpStorageService(
            host, port, user, password, poolSize, sessionWaitTimeoutMs, connectTimeoutMs);
    }

}
