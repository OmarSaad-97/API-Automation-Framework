package com.yourcompany.api.utilities.enums;

import com.yourcompany.api.utilities.config.ConfigReader;

/**
 * Users that tests can act as {@link #GUEST} sends no token.
 */
public enum Role {
    GUEST(null),
    ADMIN("admin"),
    CUSTOMER_1("customer1");


    private final String configPrefix;

    Role(String configPrefix) {
        this.configPrefix = configPrefix;
    }

    public boolean isAuthenticated() {
        return configPrefix != null;
    }

    public String email() {
        return ConfigReader.get(configPrefix + ".email");
    }

    public String password() {
        return ConfigReader.get(configPrefix + ".password");
    }
}
