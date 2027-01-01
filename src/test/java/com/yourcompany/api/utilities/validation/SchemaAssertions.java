package com.yourcompany.api.utilities.validation;

import io.restassured.response.Response;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * Assertions that check a response body against a JSON Schema on the test classpath.
 *
 * <p>Usage in a test:</p>
 * <pre>{@code
 * Response response = new UserService().login(new LoginRequest(email, password));
 * assertEquals(200, response.statusCode());
 * SchemaAssertions.assertLoginResponse(response);
 * }</pre>
 *
 * <p>Schema paths are classpath paths, so {@code "schemas/login-response.schema.json"} refers to
 * {@code src/test/resources/schemas/login-response.schema.json}.</p>
 */
public final class SchemaAssertions {

    /** Classpath location of the login response contract. */
    public static final String LOGIN_RESPONSE_SCHEMA = "schemas/login-response.schema.json";

    private SchemaAssertions() {
    }

    /**
     * Asserts that the response body matches the login response contract.
     *
     * @param response the response returned by {@code POST /users/login}
     * @throws AssertionError if the body does not match the schema
     */
    public static void assertLoginResponse(Response response) {
        assertMatches(response, LOGIN_RESPONSE_SCHEMA);
    }

    /**
     * Asserts that the response body matches the given schema.
     *
     * @param response        the response to check
     * @param classpathSchema classpath path of the JSON Schema file
     * @throws AssertionError if the body does not match the schema, or the schema cannot be found
     */
    public static void assertMatches(Response response, String classpathSchema) {
        response.then().body(matchesJsonSchemaInClasspath(classpathSchema));
    }
}
