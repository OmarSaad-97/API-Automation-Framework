package com.yourcompany.api.services;

import com.yourcompany.api.base.ApiClient;
import com.yourcompany.api.models.request.LoginRequest;
import com.yourcompany.api.utilities.config.ConfigReader;
import com.yourcompany.api.utilities.enums.Role;
import io.restassured.response.Response;

/**
 * Service for the {@code /users} API resource.
 *
 * <p>One service class per API resource. Each public method maps to one endpoint and returns the
 * raw {@link Response}, so tests can assert on status, headers, and body.</p>
 *
 * <p>Usage, logging in as a guest and then making an authenticated call:</p>
 * <pre>{@code
 * Response login = new UserService().login(new LoginRequest("user@example.com", "secret"));
 * UserService asUser = new UserService(Role.CUSTOMER);  // token is fetched by TokenManager
 * }</pre>
 *
 * @see ApiClient
 * @see LoginRequest
 */
public class UserService extends ApiClient {

    /** Base path for the users endpoints, read from {@code user.path} in the configuration. */
    private static final String USER_PATH = ConfigReader.get("user.path");

    /**
     * Creates a service that sends requests as the given role.
     *
     * @param role role whose token is attached to role-based requests
     */
    public UserService(Role role) {
        super(role);
    }

    /**
     * Creates a guest service. Use it for public endpoints such as login.
     */
    public UserService() {
        super();
    }

    /**
     * Authenticates a user.
     *
     * <p>Endpoint: {@code POST /users/login}. Call this with a guest service, because the
     * request must not carry a token.</p>
     *
     * @param body login credentials, usually a {@link LoginRequest}
     * @return the response; on success its body contains {@code access_token} and {@code expires_in}
     */
    public Response login(LoginRequest body) {
        return post(USER_PATH + "/login", body);
    }
}

















