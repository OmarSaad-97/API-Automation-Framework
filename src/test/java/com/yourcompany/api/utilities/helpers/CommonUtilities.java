package com.yourcompany.api.utilities.helpers;

import java.util.Map;

/**
 * Small general-purpose helpers that don't belong to a specific Selenium area.
 */
public final class CommonUtilities {

    private CommonUtilities() {
    }
    /**
     * Adds a value to a map only when it carries real content.
     * <p>
     * Skips {@code null} values and strings that are empty or whitespace only. Other values,
     * including zero and {@code false}, are added as given. Useful for building request
     * parameters that should omit unset fields.
     *
     * @param params the map to add to; must be mutable
     * @param key the key to store the value under
     * @param value the value to store, or {@code null}/blank to skip
     */
    public static void putIfPresent(Map<String, Object> params, String key, Object value) {
        if (value == null) {
            return;
        }
        if (value instanceof String && ((String) value).isBlank()) {
            return;
        }
        params.put(key, value);
    }


}
