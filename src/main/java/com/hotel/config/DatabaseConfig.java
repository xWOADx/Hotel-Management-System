package com.hotel.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class DatabaseConfig {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = DatabaseConfig.class.getResourceAsStream("/config/database.properties")) {

            if (input == null) {
                throw new IllegalStateException("Database configuration file not found.");
            }

            properties.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load database configuration.", e);
        }
    }

    private DatabaseConfig() {
    }

    public static String getUrl () {
        return properties.getProperty("db.url");
    }

    public static String getUsername () {
        return properties.getProperty("db.username");
    }

    public static String getPassword () {
        return properties.getProperty("db.password");
    }
}