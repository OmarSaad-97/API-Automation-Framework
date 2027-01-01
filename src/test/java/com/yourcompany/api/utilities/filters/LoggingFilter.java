package com.yourcompany.api.utilities.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * REST Assured filter that logs each request and response.
 *
 * <p>Secrets are masked before they reach the log: the {@code Authorization} header, and {@code
 * password}, {@code access_token}, and {@code token} fields in JSON bodies. Logs are uploaded as CI
 * artifacts, so they must never contain real credentials.
 *
 * @see com.yourcompany.api.base.ApiClient
 */
public class LoggingFilter implements Filter {

    private static final Logger LOG = LogManager.getLogger(LoggingFilter.class);
    private static final String MASK = "****";
    private static final Pattern SECRET_FIELD =
            Pattern.compile("(?i)(\"(?:password|access_token|token)\"\\s*:\\s*\")[^\"]*(\")");

    @Override
    public Response filter(
            FilterableRequestSpecification requestSpec,
            FilterableResponseSpecification responseSpec,
            FilterContext ctx) {

        LOG.info("Request: {} {}", requestSpec.getMethod(), requestSpec.getURI());
        requestSpec
                .getHeaders()
                .asList()
                .forEach(
                        h ->
                                LOG.info(
                                        "Header: {}: {}",
                                        h.getName(),
                                        maskHeader(h.getName(), h.getValue())));
        LOG.info("Request body: {}", maskSecrets(requestSpec.getBody()));

        Response response = ctx.next(requestSpec, responseSpec);

        LOG.info("Status code: {}", response.getStatusCode());
        LOG.info("Response body: {}", maskSecrets(response.getBody().asString()));
        return response;
    }

    /**
     * Masks the credential in an {@code Authorization} header and keeps the scheme visible.
     *
     * @param name header name
     * @param value header value, may be {@code null}
     * @return the value with the token replaced by asterisks
     */
    static String maskHeader(String name, String value) {
        if ("Authorization".equalsIgnoreCase(name) && value != null) {
            return value.startsWith("Bearer ") ? "Bearer " + MASK : MASK;
        }
        return value;
    }

    /**
     * Masks {@code password}, {@code access_token}, and {@code token} values in a JSON text.
     *
     * @param text request or response text, may be {@code null}
     * @return the text with secret values replaced, or an empty string for {@code null}
     */
    static String maskSecrets(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return SECRET_FIELD.matcher(text).replaceAll("$1" + MASK + "$2");
    }
}
