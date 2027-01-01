package com.yourcompany.api.utilities.enums;

import com.yourcompany.api.utilities.config.ConfigReader;

/**
 * Users that tests can act as. {@link #GUEST} sends no token.
 *
 * <p>Each authenticated role reads its credentials from {@code <prefix>.email} and {@code
 * <prefix>.password}. For example, {@code CUSTOMER} uses {@code customer.email}, and its password
 * comes from the {@code CUSTOMER_PASSWORD} environment variable.
 */
public enum Role {
    GUEST(null),
    ADMIN("admin"),
    CUSTOMER("customer");

    private final String configPrefix;

    Role(String configPrefix) {
        this.configPrefix = configPrefix;
    }

    /**
     * @return {@code true} if this role sends a token
     */
    public boolean isAuthenticated() {
        return configPrefix != null;
    }

    /**
     * @return the account email from configuration
     */
    public String email() {
        return ConfigReader.get(configPrefix + ".email");
    }

    /**
     * @return the account password from the environment
     */
    public String password() {
        return ConfigReader.get(configPrefix + ".password");
    }
}
