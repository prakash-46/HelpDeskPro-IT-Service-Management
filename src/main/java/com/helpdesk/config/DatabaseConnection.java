package com.helpdesk.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
            URL = resolveConfig("DB_URL", "db.url", props);
            USERNAME = resolveConfig("DB_USER", "db.user", props, "db.username");
            PASSWORD = resolveConfig("DB_PASSWORD", "db.password", props);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Failed to initialize database configuration: " + e.getMessage());
        }
    }

    private DatabaseConnection() {
    }

    private static String resolveConfig(String envKey, String propKey, Properties props, String... fallbackKeys) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String sysVal = System.getProperty(envKey);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String propVal = props.getProperty(propKey);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        if (fallbackKeys != null) {
            for (String key : fallbackKeys) {
                String alt = props.getProperty(key);
                if (alt != null && !alt.isBlank()) {
                    return alt.trim();
                }
            }
        }
        return null;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}