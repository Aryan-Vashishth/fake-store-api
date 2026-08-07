package com.fakestoreapi.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton that loads framework configuration from {@code config.properties} on the classpath.
 *
 * <p>Any property can be overridden at runtime with a matching JVM system property, e.g.:
 * <pre>
 *   mvn test -Dbase.url=https://staging.fakestoreapi.com
 * </pre>
 *
 * <p>The override precedence is: {@code -D} system property &gt; {@code config.properties} value.
 * This allows CI pipelines to point at different environments without modifying any source file.
 *
 * <p>The singleton is initialised eagerly (class-load time) so a missing or unreadable
 * properties file fails fast before any test starts rather than mid-suite.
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

    /**
     * Returns the single shared instance.
     *
     * @return the {@code ConfigManager} singleton
     */
    public static ConfigManager getInstance() {
        return INSTANCE;
    }

    /**
     * Looks up a configuration value by key, with system-property override support.
     *
     * @param key property key (e.g. {@code "base.url"})
     * @return the system property value if set, otherwise the value from {@code config.properties}
     */
    public String get(String key) {
        // System property (-D flag) takes precedence over the properties file
        String override = System.getProperty(key);
        return override != null ? override : properties.getProperty(key);
    }

    /**
     * Returns the API base URL (e.g. {@code https://fakestoreapi.com}).
     *
     * <p>Override via {@code -Dbase.url=...} to target a different environment.
     *
     * @return base URL string, never {@code null} if {@code config.properties} is present
     */
    public String getBaseUrl() {
        return get("base.url");
    }

    /**
     * Returns the HTTP connection timeout in milliseconds.
     *
     * @return connection timeout as an integer
     * @throws NumberFormatException if the configured value is not a valid integer
     */
    public int getConnectionTimeout() {
        return Integer.parseInt(get("connection.timeout"));
    }
}
