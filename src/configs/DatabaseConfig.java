package configs;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = DatabaseConfig.class
                .getClassLoader()
                .getResourceAsStream("env/application.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find application.properties");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Error loading database configuration", e);
        }
    }

    public static String getServer() {
        return resolveProperty(properties.getProperty("db.server"));
    }

    public static int getPort() {
        return Integer.parseInt(properties.getProperty("db.port"));
    }

    public static String getUser() {
        return resolveProperty(properties.getProperty("db.user"));
    }

    public static String getPassword() {
        return resolveProperty(properties.getProperty("db.password"));
    }

    public static String getSchema() {
        return properties.getProperty("db.schema");
    }

    private static String resolveProperty(String value) {
        if (value != null && value.startsWith("${") && value.endsWith("}")) {
            String envVar = value.substring(2, value.length() - 1);
            return System.getenv(envVar);
        }
        return value;
    }
}
