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
            if (in == null) {
                throw new IllegalStateException("db.properties not found on classpath. Copy db.properties.example to db.properties.");
            }
            props.load(in);
            URL = (System.getenv("DB_URL") != null && !System.getenv("DB_URL").isBlank() ? System.getenv("DB_URL") : props.getProperty("db.url"));
            USERNAME = (System.getenv("DB_USER") != null && !System.getenv("DB_USER").isBlank() ? System.getenv("DB_USER") : props.getProperty("db.username"));
            PASSWORD = (System.getenv("DB_PASSWORD") != null && !System.getenv("DB_PASSWORD").isBlank() ? System.getenv("DB_PASSWORD") : props.getProperty("db.password"));
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Failed to initialize database configuration: " + e.getMessage());
        }
    }

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}