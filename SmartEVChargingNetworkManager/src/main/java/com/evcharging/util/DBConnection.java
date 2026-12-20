package com.evcharging.util;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Holds one shared connection for the whole application.
 * The first call creates it using the url, user and password from DBPropertyReader.
 */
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

    /** Called when the application exits (and by tests before they rebuild the database). */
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
