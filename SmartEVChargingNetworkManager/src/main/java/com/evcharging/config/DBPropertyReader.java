package com.evcharging.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;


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

    
    public static String getServerUrl() throws IOException {
        return getServerUrl(load());
    }

    private static String getServerUrl(Properties props) throws IOException {
        return "jdbc:mysql://" + required(props, "db.host") + ":" + required(props, "db.port");
    }

    private static String parameters() {
        
        return "?useSSL=false&allowPublicKeyRetrieval=true";
    }

    public static String getUsername() throws IOException {
        return required(load(), "db.username");
    }

    public static String getPassword() throws IOException {
        
        return load().getProperty("db.password", "");
    }
}
