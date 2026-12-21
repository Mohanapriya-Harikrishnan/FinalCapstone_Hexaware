package com.evcharging;

import com.evcharging.config.DBConnection;
import com.evcharging.config.DBPropertyReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Rebuilds the test database from the same scripts the real project uses
 * (schema, sample data, stored procedure), so every test starts from known data and
 * tests can run in any order.
 *
 * The scripts say "ev_charging_db"; here that name is swapped for the test database name
 * from db-test.properties, so the real database is never touched.
 */
public final class TestDatabase {

    private static final String SCRIPT_DB_NAME = "ev_charging_db";
    private static final List<String> SCRIPTS = List.of(
            "database/01_schema.sql", "database/02_sample_data.sql", "database/03_procedure.sql");

    static {
        System.setProperty("db.config", "db-test.properties");
    }

    private TestDatabase() {
    }

    public static void reset() throws SQLException, IOException {
        DBConnection.close(); // the old connection points at a database we are about to drop

        String url = DBPropertyReader.getConnectionUrl();
        String testDbName = url.substring(url.lastIndexOf('/') + 1, url.indexOf('?'));

        try (Connection admin = DriverManager.getConnection(
                DBPropertyReader.getServerUrl() + "/?useSSL=false&allowPublicKeyRetrieval=true",
                DBPropertyReader.getUsername(), DBPropertyReader.getPassword());
             Statement st = admin.createStatement()) {

            for (String script : SCRIPTS) {
                for (String sql : splitStatements(Files.readString(Path.of(script)))) {
                    st.execute(sql.replace(SCRIPT_DB_NAME, testDbName));
                }
            }
        }
    }

    /** Splits a .sql file into statements. Understands DELIMITER lines (needed for the procedure). */
    private static List<String> splitStatements(String script) {
        List<String> statements = new java.util.ArrayList<>();
        String delimiter = ";";
        StringBuilder current = new StringBuilder();

        for (String rawLine : script.split("\\R")) {
            // drop "-- comment" endings (none of our scripts has "--" inside a string)
            String line = rawLine.replaceAll("\\s*--.*$", "");
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.toUpperCase().startsWith("DELIMITER ")) {
                delimiter = trimmed.substring("DELIMITER ".length()).trim();
                continue;
            }
            current.append(line).append('\n');
            if (trimmed.endsWith(delimiter)) {
                String sql = current.toString().trim();
                statements.add(sql.substring(0, sql.length() - delimiter.length()).trim());
                current.setLength(0);
            }
        }
        return statements;
    }
}
