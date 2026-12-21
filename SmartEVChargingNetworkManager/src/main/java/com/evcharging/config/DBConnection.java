package com.evcharging.config;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static Connection connection;

    private DBConnection() {
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(
                        DBPropertyReader.getConnectionUrl(),
                        DBPropertyReader.getUsername(),
                        DBPropertyReader.getPassword());
            } catch (IOException e) {
                throw new SQLException("Could not read the database settings: " + e.getMessage(), e);
            }
        }
        return connection;
    }

    
    public static synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Could not close the connection cleanly: " + e.getMessage());
            }
            connection = null;
        }
    }
}
