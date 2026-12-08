package ec.com.smx.bkp.config;

import java.net.URI;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Set;
import javax.sql.DataSource;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

/** Updates the catalog schema during local console startup. */
@Configuration(proxyBeanMethods = false)
@Profile("CONSOLA")
public class LocalCatalogSchemaConfiguration {
    private static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1", "::1", "[::1]");
    private static final Set<String> SYSTEM_DATABASES = Set.of("postgres", "template0", "template1");

    @Bean
    public HibernatePropertiesCustomizer localCatalogSchemaCustomizer(Environment environment, DataSource dataSource) {
        return properties -> {
            if (!environment.getProperty("bkp.catalog.schema-auto-update", Boolean.class, true)) {
                return;
            }
            validateLocalUrl(environment.getProperty("spring.datasource.url"));
            verifyDatabase(dataSource);
            properties.put("hibernate.hbm2ddl.auto", "update");
            properties.put("hibernate.hbm2ddl.schema_filter_provider", new SsbkptSchemaFilterProvider());
            properties.put("hibernate.hbm2ddl.halt_on_error", true);
            properties.put("hibernate.default_schema", "public");
            properties.put("hibernate.schema_update.unique_constraint_strategy", "SKIP");
        };
    }

    private void validateLocalUrl(String url) {
        if (url == null || !url.startsWith("jdbc:postgresql://")) {
            throw new IllegalStateException("La actualización del catálogo requiere una URL PostgreSQL local.");
        }
        URI uri;
        try {
            uri = URI.create(url.substring("jdbc:".length()));
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("La URL de PostgreSQL no tiene un formato válido.", ex);
        }
        String host = uri.getHost();
        String database = uri.getPath();
        if (host == null || !LOCAL_HOSTS.contains(host.toLowerCase(Locale.ROOT)) || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null || database == null
                || !database.matches("/[A-Za-z0-9_-]+")
                || SYSTEM_DATABASES.contains(database.substring(1).toLowerCase(Locale.ROOT))) {
            throw new IllegalStateException("Configura una base PostgreSQL local no reservada y sin parámetros en la URL.");
        }
    }

    private void verifyDatabase(DataSource dataSource) {
        try (Connection connection = dataSource.getConnection()) {
            if (!"PostgreSQL".equals(connection.getMetaData().getDatabaseProductName())) {
                throw new IllegalStateException("La conexión configurada no corresponde a PostgreSQL.");
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo conectar a PostgreSQL. Revisa la base, el servidor y las credenciales.", ex);
        }
    }
}
