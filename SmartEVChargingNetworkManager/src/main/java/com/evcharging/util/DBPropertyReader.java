package com.evcharging.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Reads the database settings from a properties file and builds the JDBC url.
 * Nothing about the database is hard-coded in Java.
 *
 * The file name comes from the system property "db.config" (default "db.properties").
 * It is looked up on the classpath first (src/main/resources), then as a normal file path.
 */
public class DBPropertyReader {

    private static final String CONFIG_PROPERTY = "db.config";
    private static final String DEFAULT_FILE = "db.properties";

    private DBPropertyReader() {
    }

    private static Properties load() throws IOException {
        String fileName = System.getProperty(CONFIG_PROPERTY, DEFAULT_FILE);
        Properties props = new Properties();

        try (InputStream in = DBPropertyReader.class.getClassLoader().getResourceAsStream(fileName)) {
            if (in != null) {
                props.load(in);
                return props;
            }
        }

        Path path = Path.of(fileName);
        if (!Files.exists(path)) {
            throw new IOException("Settings file '" + fileName + "' was not found");
        }
        try (InputStream in = Files.newInputStream(path)) {
            props.load(in);
        }
        return props;
    }

    private static String required(Properties props, String key) throws IOException {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IOException("Setting '" + key + "' is missing in the settings file");
        }
        return value.trim();
    }

    /** jdbc:mysql://host:port/database?... */
    public static String getConnectionUrl() throws IOException {
        Properties props = load();
        return getServerUrl(props) + "/" + required(props, "db.name") + parameters();
    }

    /** Same url without a database name. Used by tests to (re)create the test database. */
    public static String getServerUrl() throws IOException {
        return getServerUrl(load());
    }

    private static String getServerUrl(Properties props) throws IOException {
        return "jdbc:mysql://" + required(props, "db.host") + ":" + required(props, "db.port");
    }

    private static String parameters() {
        // useSSL=false and allowPublicKeyRetrieval keep a local MySQL 8 setup from failing on login
        return "?useSSL=false&allowPublicKeyRetrieval=true";
    }

    public static String getUsername() throws IOException {
        return required(load(), "db.username");
    }

    public static String getPassword() throws IOException {
        // an empty password is allowed for local installs
        return load().getProperty("db.password", "");
    }
}
