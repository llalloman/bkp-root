package ec.com.smx.bkp.bootstrap;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Creates the catalog schema only in an explicitly configured empty local database. */
public final class SsbkptSchemaInitializer {
    private static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1", "[::1]", "::1");
    private static final Set<String> SYSTEM_DATABASES = Set.of("postgres", "template0", "template1");
    private static final Set<String> EXPECTED_TABLES = Set.of("ssbkptpais", "ssbkptempresa", "ssbkptregion",
            "ssbkptciudad", "ssbkptformato", "ssbkptusuario", "ssbkptrol", "ssbkptestablecimiento");

    private SsbkptSchemaInitializer() { }

    public static void main(String[] args) throws SQLException {
        String url = required("SSBKPT_SCHEMA_DB_URL");
        String username = required("SSBKPT_SCHEMA_DB_USERNAME");
        String password = required("SSBKPT_SCHEMA_DB_PASSWORD");
        validateLocalDatabase(url);
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            if (countPublicTables(connection) != 0) {
                throw new IllegalStateException("The public schema must be empty before initialization");
            }
        }

        Map<String, Object> properties = Map.of(
                "jakarta.persistence.jdbc.driver", "org.postgresql.Driver",
                "jakarta.persistence.jdbc.url", url,
                "jakarta.persistence.jdbc.user", username,
                "jakarta.persistence.jdbc.password", password,
                "jakarta.persistence.schema-generation.database.action", "create",
                "hibernate.default_schema", "public",
                "hibernate.archive.autodetection", "none",
                "hibernate.hbm2ddl.halt_on_error", "true");
        try (EntityManagerFactory ignored = Persistence.createEntityManagerFactory("ssbkpt-bootstrap", properties)) {
            try (Connection connection = DriverManager.getConnection(url, username, password)) {
                verifyTables(connection);
            }
        }
        System.out.println("SSBKPT catalog tables were created in the local database.");
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing environment variable: " + name);
        }
        return value;
    }

    private static void validateLocalDatabase(String url) {
        if (!url.startsWith("jdbc:postgresql://")) {
            throw new IllegalArgumentException("A local PostgreSQL JDBC URL is required");
        }
        URI uri = URI.create(url.substring("jdbc:".length()));
        String host = uri.getHost();
        String database = uri.getPath();
        if (host == null || !LOCAL_HOSTS.contains(host.toLowerCase(Locale.ROOT)) || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null || database == null
                || !database.matches("/[A-Za-z0-9_-]+")
                || SYSTEM_DATABASES.contains(database.substring(1).toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Use a named local non-system database without URL parameters");
        }
    }

    private static int countPublicTables(Connection connection) throws SQLException {
        String sql = "select count(*) from information_schema.tables "
                + "where table_schema = 'public' and table_type = 'BASE TABLE'";
        try (var statement = connection.prepareStatement(sql); ResultSet rows = statement.executeQuery()) {
            rows.next();
            return rows.getInt(1);
        }
    }

    private static void verifyTables(Connection connection) throws SQLException {
        String sql = "select table_name from information_schema.tables "
                + "where table_schema = 'public' and table_type = 'BASE TABLE'";
        var actual = new java.util.HashSet<String>();
        try (var statement = connection.prepareStatement(sql); ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                actual.add(rows.getString(1));
            }
        }
        if (!actual.equals(EXPECTED_TABLES)) {
            throw new IllegalStateException("Schema creation did not produce exactly the eight expected tables");
        }
    }
}
