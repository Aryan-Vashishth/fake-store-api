package com.fakestoreapi.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads framework configuration from config.properties (on the classpath).
 * Any property can be overridden by a matching -D system property, e.g.
 * -Dbase.url=https://staging.fakestoreapi.com
 */
public final class ConfigManager {

    private static final ConfigManager INSTANCE = new ConfigManager();
    private final Properties properties = new Properties();

    private ConfigManager() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (is == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            properties.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    public static ConfigManager getInstance() {
        return INSTANCE;
    }

    public String get(String key) {
        String override = System.getProperty(key);
        return override != null ? override : properties.getProperty(key);
    }

    public String getBaseUrl() {
        return get("base.url");
    }

    public int getConnectionTimeout() {
        return Integer.parseInt(get("connection.timeout"));
    }
}
