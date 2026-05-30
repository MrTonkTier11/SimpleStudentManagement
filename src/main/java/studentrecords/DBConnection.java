package studentrecords;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class DBConnection {
    private static final Properties CONFIG = loadConfig();
    private static final Properties DOTENV = loadDotEnv();

    private DBConnection() {
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(databaseUrl(), databaseUser(), databasePassword());
    }

    public static void initializeDatabase() throws SQLException {
        try {
            createStudentsTable();
        } catch (SQLException firstError) {
            if (!usesDefaultUrl() || !"3D000".equals(firstError.getSQLState())) {
                throw firstError;
            }

            createDatabase();
            createStudentsTable();
        }
    }

    public static String databaseUrl() {
        String configuredUrl = setting("STUDENT_DB_URL", "db.url", "");
        if (!configuredUrl.isBlank()) {
            return configuredUrl;
        }

        String host = setting("STUDENT_DB_HOST", "db.host", "localhost");
        String port = setting("STUDENT_DB_PORT", "db.port", "5432");
        return "jdbc:postgresql://" + host + ":" + port + "/" + databaseName();
    }

    public static String databaseUser() {
        return setting("STUDENT_DB_USER", "db.user", "postgres");
    }

    private static String databasePassword() {
        return setting("STUDENT_DB_PASSWORD", "db.password", "");
    }

    private static String databaseName() {
        return setting("STUDENT_DB_NAME", "db.name", "studentdb");
    }

    private static String maintenanceUrl() {
        String host = setting("STUDENT_DB_HOST", "db.host", "localhost");
        String port = setting("STUDENT_DB_PORT", "db.port", "5432");
        return "jdbc:postgresql://" + host + ":" + port + "/postgres";
    }

    private static void createStudentsTable() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS students (
                    id SERIAL PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    course VARCHAR(50) NOT NULL,
                    year_level INT NOT NULL
                )
                """;

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    private static void createDatabase() throws SQLException {
        String dbName = databaseName();
        if (!dbName.matches("[A-Za-z0-9_]+")) {
            throw new SQLException("Database name must contain only letters, numbers, and underscores.");
        }

        try (Connection conn = DriverManager.getConnection(maintenanceUrl(), databaseUser(), databasePassword());
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE " + dbName);
        }
    }

    private static boolean usesDefaultUrl() {
        return setting("STUDENT_DB_URL", "db.url", "").isBlank();
    }

    private static String setting(String envName, String propertyName, String defaultValue) {
        String envValue = System.getenv(envName);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }

        String dotEnvValue = DOTENV.getProperty(envName);
        if (dotEnvValue != null && !dotEnvValue.isBlank()) {
            return dotEnvValue.trim();
        }

        String propertyValue = CONFIG.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue.trim();
        }

        return defaultValue;
    }

    private static Properties loadConfig() {
        Properties properties = new Properties();
        Path configPath = Path.of("config.properties");
        if (!Files.isRegularFile(configPath)) {
            return properties;
        }

        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
        } catch (IOException ex) {
            System.err.println("Could not read config.properties: " + ex.getMessage());
        }

        return properties;
    }

    private static Properties loadDotEnv() {
        Properties properties = new Properties();
        Path envPath = Path.of(".env");
        if (!Files.isRegularFile(envPath)) {
            return properties;
        }

        try {
            for (String line : Files.readAllLines(envPath)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#") || !trimmed.contains("=")) {
                    continue;
                }

                String[] parts = trimmed.split("=", 2);
                properties.setProperty(parts[0].trim(), unquote(parts[1].trim()));
            }
        } catch (IOException ex) {
            System.err.println("Could not read .env: " + ex.getMessage());
        }

        return properties;
    }

    private static String unquote(String value) {
        if (value.length() >= 2
                && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1);
        }

        return value;
    }
}
