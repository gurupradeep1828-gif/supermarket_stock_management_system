package com.supermarket;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages JDBC connections to the MySQL supermarket_stock_db database.
 * Configuration resolution order:
 * 1. Environment variables (DB_URL, DB_USER, DB_PASSWORD)
 * 2. db.properties file in the working directory (if present)
 * 3. Built-in default values
 */
public final class DBConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/supermarket_stock_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "your_mysql_password";
    private static final String PROPERTIES_FILE = "db.properties";

    private static final String url;
    private static final String user;
    private static final String password;

    static {
        Properties fileProps = loadPropertiesFile();
        url = resolveSetting("DB_URL", fileProps, "db.url", DEFAULT_URL);
        user = resolveSetting("DB_USER", fileProps, "db.user", DEFAULT_USER);
        password = resolveSetting("DB_PASSWORD", fileProps, "db.password", DEFAULT_PASSWORD);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found on classpath. Ensure mysql-connector-j-*.jar is included.");
        }
    }

    private DBConnection() {
    }

    /**
     * Opens and returns a new JDBC Connection to supermarket_stock_db.
     * Callers should close it with try-with-resources.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadPropertiesFile() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(PROPERTIES_FILE)) {
            props.load(fis);
        } catch (IOException ignored) {
            // db.properties is optional; fall back to environment variables or defaults.
        }
        return props;
    }

    private static String resolveSetting(String envKey, Properties fileProps, String propKey, String defaultValue) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String fileVal = fileProps.getProperty(propKey);
        if (fileVal != null) {
            return fileVal.trim();
        }
        return defaultValue;
    }
}
