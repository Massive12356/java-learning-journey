package com.group9.project1;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads MySQL settings from the database.properties resource and environment variables.
 *
 * Environment variables override property-file values. This keeps passwords out of
 * Java source code and makes it possible to use a different password on each computer.
 */
public final class DatabaseConfig {
    private static final Properties SETTINGS = new Properties();

    static {
        try (InputStream input = DatabaseConfig.class.getResourceAsStream("/database.properties")) {
            if (input != null) {
                SETTINGS.load(input);
            }
        } catch (IOException exception) {
            throw new ExceptionInInitializerError("Could not load database.properties: " + exception.getMessage());
        }
    }

    private DatabaseConfig() {
    }

    public static String host() {
        return get("DB_HOST", "db.host", "localhost");
    }

    public static int port() {
        return Integer.parseInt(get("DB_PORT", "db.port", "3306"));
    }

    public static String databaseName() {
        return get("DB_NAME", "db.name", "project1_db");
    }

    public static String username() {
        return get("DB_USER", "db.username", "root");
    }

    public static String password() {
        // Use DB_PASSWORD so that a password is never committed into source control.
        return get("DB_PASSWORD", "db.password", "");
    }

    private static String get(String environmentName, String propertyName, String defaultValue) {
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.trim();
        }

        String propertyValue = SETTINGS.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue.trim();
        }

        return defaultValue;
    }
}

