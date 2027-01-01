package com.yourcompany.api.base;

import com.yourcompany.api.utilities.config.ConfigReader;
import com.yourcompany.api.utilities.enums.Role;
import com.yourcompany.api.utilities.filters.LoggingFilter;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.io.File;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Base HTTP client that every API service class extends.
 *
 * <p>It removes the repeated parts of a REST Assured request: the base URL, the JSON
 * {@code Content-Type} and {@code Accept} headers, and the {@code Authorization} header.
 * A service class only passes a relative endpoint and, when needed, a request body.</p>
 *
 * <p><b>Choosing a role.</b> The constructor takes a {@link Role}. For an authenticated role,
 * each request made through the role-based helpers receives a {@code Bearer} token from
 * {@link TokenManager}. Use the no-argument constructor (guest) for public endpoints such as login.</p>
 *
 * <p><b>Two kinds of helpers.</b> Methods without a token parameter use the client's role.
 * Methods with a leading {@code String token} parameter send that exact value as the
 * {@code Authorization} header. Use them for negative tests, such as an invalid or expired token.
 * Pass the full header value, for example {@code "Bearer abc"}.</p>
 *
 * <p><b>Filters.</b> The static initializer registers the logging and Allure filters once per JVM.</p>
 *
 * <pre>{@code
 * public class ProductService extends ApiClient {
 *     public ProductService(Role role) {
 *         super(role);
 *     }
 *
 *     public Response getProduct(long id) {
 *         return get("/products/" + id);
 *     }
 * }
 * }</pre>
 *
 * @see TokenManager
 * @see Role
 */
public class ApiClient {

    /** Base URL for every request, read from {@code api.base.url} in the configuration. */
    private static final String BASE_URL = ConfigReader.get("api.base.url");

    /** Role whose token is attached to role-based requests. */
    private final Role role;

    static {
        RestAssured.filters(new LoggingFilter(), new AllureRestAssured());
    }

    /**
     * Creates a guest client. Requests carry no {@code Authorization} header.
     */
    protected ApiClient() {
        this(Role.GUEST);
    }

    /**
     * Creates a client that acts as the given role.
     *
     * @param role role whose token is attached to each request; use {@link Role#GUEST} for none
     */
    protected ApiClient(Role role) {
        this.role = role;
    }

    /**
     * Builds the request specification shared by every request: base URL, JSON content type
     * and JSON accept header. No authentication is added.
     *
     * @return a new request specification
     */
    private static RequestSpecification baseSpec() {
        return given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    /**
     * Builds a request specification that sends the given value as the {@code Authorization} header.
     *
     * @param token full header value, for example {@code "Bearer abc"}
     * @return a new request specification
     */
    private static RequestSpecification specWithToken(String token) {
        return baseSpec().header("Authorization", token);
    }

    /**
     * Builds a request specification for this client's role. For an authenticated role,
     * a {@code Bearer} token is fetched (and cached) from {@link TokenManager}.
     *
     * @return request specification including the role's {@code Authorization} header when authenticated
     */
    protected RequestSpecification spec() {
        RequestSpecification spec = baseSpec();
        if (role.isAuthenticated()) {
            spec.header("Authorization", "Bearer " + TokenManager.getToken(role));
        }
        return spec;
    }

    // -------------------------------------------------------------------------
    // GET
    // -------------------------------------------------------------------------

    /**
     * Sends a GET request as this client's role.
     *
     * @param endpoint path relative to the base URL, for example {@code "/products/1"}
     * @return the response
     */
    public Response get(String endpoint) {
        return spec().get(endpoint);
    }

    /**
     * Sends a GET request with an explicit {@code Authorization} value.
     *
     * @param token    full header value, for example {@code "Bearer abc"}
     * @param endpoint path relative to the base URL
     * @return the response
     */
    public Response get(String token, String endpoint) {
        return specWithToken(token).get(endpoint);
    }

    /**
     * Sends a GET request with query parameters as this client's role.
     *
     * @param endpoint    path relative to the base URL
     * @param queryParams query parameters appended to the URL
     * @return the response
     */
    protected Response get(String endpoint, Map<String, ?> queryParams) {
        return spec().queryParams(queryParams).get(endpoint);
    }

    /**
     * Sends a GET request with an explicit {@code Authorization} value and query parameters.
     *
     * @param token       full header value, for example {@code "Bearer abc"}
     * @param endpoint    path relative to the base URL
     * @param queryParams query parameters appended to the URL
     * @return the response
     */
    protected Response get(String token, String endpoint, Map<String, ?> queryParams) {
        return specWithToken(token).queryParams(queryParams).get(endpoint);
    }

    // -------------------------------------------------------------------------
    // POST
    // -------------------------------------------------------------------------

    /**
     * Sends a POST request with a body as this client's role.
     *
     * @param endpoint path relative to the base URL
     * @param payload  request body, serialized to JSON (for example a model object or a map)
     * @return the response
     */
    public Response post(String endpoint, Object payload) {
        return spec().body(payload).post(endpoint);
    }

    /**
     * Sends a POST request with a body and an explicit {@code Authorization} value.
     *
     * @param token    full header value, for example {@code "Bearer abc"}
     * @param endpoint path relative to the base URL
     * @param payload  request body, serialized to JSON
     * @return the response
     */
    public Response post(String token, String endpoint, Object payload) {
        return specWithToken(token).body(payload).post(endpoint);
    }

    /**
     * Sends a POST request without a body as this client's role.
     *
     * @param endpoint path relative to the base URL
     * @return the response
     */
    public Response post(String endpoint) {
        return spec().post(endpoint);
    }

    /**
     * Sends a POST request without a body and with an explicit {@code Authorization} value.
     *
     * @param token    full header value, for example {@code "Bearer abc"}
     * @param endpoint path relative to the base URL
     * @return the response
     */
    public Response post(String token, String endpoint) {
        return specWithToken(token).post(endpoint);
    }

    /**
     * Uploads a file as {@code multipart/form-data} under the form field {@code file}, as this client's role.
     *
     * @param endpoint path relative to the base URL
     * @param file     file to upload
     * @return the response
     */
    public Response post(String endpoint, File file) {
        return spec().multiPart("file", file).post(endpoint);
    }

    /**
     * Uploads a file as {@code multipart/form-data} with an explicit {@code Authorization} value.
     *
     * @param token    full header value, for example {@code "Bearer abc"}
     * @param endpoint path relative to the base URL
     * @param file     file to upload
     * @return the response
     */
    public Response post(String token, String endpoint, File file) {
        return specWithToken(token).multiPart("file", file).post(endpoint);
    }

    // -------------------------------------------------------------------------
    // PUT / PATCH
    // -------------------------------------------------------------------------

    /**
     * Sends a PUT request with a body as this client's role.
     *
     * @param endpoint path relative to the base URL
     * @param payload  request body, serialized to JSON
     * @return the response
     */
    public Response put(String endpoint, Object payload) {
        return spec().body(payload).put(endpoint);
    }

    /**
     * Sends a PUT request with a body and an explicit {@code Authorization} value.
     *
     * @param token    full header value, for example {@code "Bearer abc"}
     * @param endpoint path relative to the base URL
     * @param payload  request body, serialized to JSON
     * @return the response
     */
    public Response put(String token, String endpoint, Object payload) {
        return specWithToken(token).body(payload).put(endpoint);
    }

    /**
     * Sends a PATCH request with a body as this client's role.
     *
     * @param endpoint path relative to the base URL
     * @param payload  request body, serialized to JSON (typically a partial update)
     * @return the response
     */
    public Response patch(String endpoint, Object payload) {
        return spec().body(payload).patch(endpoint);
    }

    /**
     * Sends a PATCH request with a body and an explicit {@code Authorization} value.
     *
     * @param token    full header value, for example {@code "Bearer abc"}
     * @param endpoint path relative to the base URL
     * @param payload  request body, serialized to JSON
     * @return the response
     */
    public Response patch(String token, String endpoint, Object payload) {
        return specWithToken(token).body(payload).patch(endpoint);
    }

    // -------------------------------------------------------------------------
    // DELETE
    // -------------------------------------------------------------------------

    /**
     * Sends a DELETE request as this client's role.
     *
     * @param endpoint path relative to the base URL
     * @return the response
     */
    public Response delete(String endpoint) {
        return spec().delete(endpoint);
    }

    /**
     * Sends a DELETE request with an explicit {@code Authorization} value.
     *
     * @param token    full header value, for example {@code "Bearer abc"}
     * @param endpoint path relative to the base URL
     * @return the response
     */
    public Response delete(String token, String endpoint) {
        return specWithToken(token).delete(endpoint);
    }

    // -------------------------------------------------------------------------
    // QUERY (custom HTTP verb)
    // -------------------------------------------------------------------------

    /**
     * Sends a request using the {@code QUERY} HTTP method with a body, as this client's role.
     * Used by APIs that accept a search body on a safe, cacheable method.
     *
     * @param endpoint path relative to the base URL
     * @param payload  request body, serialized to JSON
     * @return the response
     */
    protected Response query(String endpoint, Object payload) {
        return spec().body(payload).query(endpoint);
    }

    /**
     * Sends a {@code QUERY} request with a body and an explicit {@code Authorization} value.
     *
     * @param token    full header value, for example {@code "Bearer abc"}
     * @param endpoint path relative to the base URL
     * @param payload  request body, serialized to JSON
     * @return the response
     */
    protected Response query(String token, String endpoint, Object payload) {
        return specWithToken(token).body(payload).query(endpoint);
    }
}

