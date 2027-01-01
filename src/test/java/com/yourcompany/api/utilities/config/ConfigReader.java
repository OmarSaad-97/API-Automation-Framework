package com.yourcompany.api.utilities.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/**
 * Reads framework configuration for the selected environment.
 *
 * <p>The environment is chosen with {@code -Denv=<name>}. Supported values are {@code dev}, {@code
 * staging},{@code demo} and {@code qa}. Without the property, {@code dev} is used.
 *
 * <p>For each key, the first non-blank value wins, in this order:
 *
 * <ol>
 *   <li>Java system property with the same name, for example {@code -Dapi.base.url=...}
 *   <li>Environment variable: dots replaced by underscores and upper-cased, for example {@code
 *       customer.password} becomes {@code CUSTOMER_PASSWORD}
 *   <li>{@code config-<env>.properties} on the classpath
 *   <li>{@code config.properties} on the classpath
 * </ol>
 *
 * <p>Secrets such as passwords must be supplied as environment variables, never in a properties
 * file.
 *
 * <pre>{@code
 * String baseUrl = ConfigReader.get("api.base.url");
 * }</pre>
 */
public final class ConfigReader {

    /** Settings shared by all environments. */
    private static final String COMMON_FILE = "config.properties";

    /** Environment used when {@code -Denv} is not set. */
    private static final String DEFAULT_ENVIRONMENT = "dev";

    /**
     * Environments that have a configuration file. Add a name here when you add a {@code
     * config-<name>.properties} file.
     */
    private static final List<String> KNOWN_ENVIRONMENTS = List.of("dev", "staging", "qa", "demo");

    /** Active environment, resolved once per JVM run. */
    private static final String ENVIRONMENT = resolveEnvironment();

    /** Properties loaded from the classpath. The environment file overrides the shared file. */
    private static final Properties PROPERTIES = loadProperties();

    private ConfigReader() {}

    /**
     * Returns the value of a configuration key, checking system properties, environment variables,
     * the environment file, and then the shared file.
     *
     * @param key the configuration key, for example {@code api.base.url}
     * @return the value with leading and trailing whitespace removed
     * @throws IllegalStateException if no source provides a non-blank value
     */
    public static String get(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(toEnvVariableName(key));
        }
        if (isBlank(value)) {
            value = PROPERTIES.getProperty(key);
        }
        if (isBlank(value)) {
            throw new IllegalStateException(
                    "Missing configuration key '"
                            + key
                            + "' for environment '"
                            + ENVIRONMENT
                            + "'. Add it to config-"
                            + ENVIRONMENT
                            + ".properties or set the environment variable "
                            + toEnvVariableName(key)
                            + ".");
        }
        return value.trim();
    }

    /**
     * Returns the active environment name.
     *
     * @return for example {@code dev}, {@code staging}, or {@code qa}
     */
    public static String environment() {
        return ENVIRONMENT;
    }

    /**
     * Converts a configuration key to its environment variable name.
     *
     * @param key the configuration key, for example {@code customer.password}
     * @return the environment variable name, for example {@code CUSTOMER_PASSWORD}
     */
    static String toEnvVariableName(String key) {
        return key.replace('.', '_').toUpperCase(Locale.ROOT);
    }

    /**
     * Reads {@code -Denv} and checks that it names a known environment.
     *
     * @return the environment name in lower case
     * @throws IllegalStateException if the name is not in {@link #KNOWN_ENVIRONMENTS}
     */
    private static String resolveEnvironment() {
        String env = System.getProperty("env");
        if (isBlank(env)) {
            env = DEFAULT_ENVIRONMENT;
        }
        env = env.trim().toLowerCase(Locale.ROOT);
        if (!KNOWN_ENVIRONMENTS.contains(env)) {
            throw new IllegalStateException(
                    "Unknown environment '"
                            + env
                            + "'. Use -Denv with one of "
                            + KNOWN_ENVIRONMENTS
                            + ".");
        }
        return env;
    }

    /**
     * Loads the shared file first, then the environment file, so that the environment file wins
     * when both define the same key.
     *
     * @return the combined properties
     * @throws IllegalStateException if either file is not on the classpath
     * @throws UncheckedIOException if either file cannot be read
     */
    private static Properties loadProperties() {
        Properties properties = new Properties();
        loadFile(properties, COMMON_FILE);
        loadFile(properties, "config-" + ENVIRONMENT + ".properties");
        return properties;
    }

    /**
     * Loads one classpath properties file into the target.
     *
     * @param target the properties object to fill
     * @param fileName classpath file name
     * @throws IllegalStateException if the file is not on the classpath
     * @throws UncheckedIOException if the file cannot be read
     */
    private static void loadFile(Properties target, String fileName) {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(fileName)) {
            if (in == null) {
                throw new IllegalStateException(
                        "Configuration file not found on classpath: " + fileName);
            }
            target.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + fileName, e);
        }
    }

    /**
     * Checks whether a value is missing or contains only whitespace.
     *
     * @param value a string, may be {@code null}
     * @return {@code true} if the value is {@code null} or blank
     */
    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
