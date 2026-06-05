package com.reza.sels.database;

import com.reza.sels.logger.SystemLogger;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton that manages a single PostgreSQL connection for the application.
 * Reads credentials from config/db.properties.
 */
public class DatabaseConnection {

    private static volatile DatabaseConnection instance;
    private Connection connection;

    private static final String CONFIG_PATH = "config/db.properties";

    private DatabaseConnection() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            props.load(fis);
        } catch (IOException e) {
            String msg = "Failed to load database config: " + e.getMessage();
            SystemLogger.log(msg);
            throw new SQLException(msg, e);
        }

        String host     = props.getProperty("db.host", "localhost");
        String port     = props.getProperty("db.port", "5432");
        String dbName   = props.getProperty("db.name");
        String user     = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        String url = "jdbc:postgresql://" + host + ":" + port + "/" + dbName;
        try {
            this.connection = DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            SystemLogger.log("Database connection failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Returns the singleton instance, reconnecting if the connection is closed.
     */
    public static synchronized DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}
