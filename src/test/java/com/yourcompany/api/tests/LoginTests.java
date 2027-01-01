package com.yourcompany.api.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.yourcompany.api.base.ApiTestBase;
import com.yourcompany.api.base.TokenManager;
import com.yourcompany.api.models.request.LoginRequest;
import com.yourcompany.api.models.response.LoginResponse;
import com.yourcompany.api.services.UserService;
import com.yourcompany.api.utilities.enums.Role;
import com.yourcompany.api.utilities.validation.SchemaAssertions;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Login tests for {@code POST /users/login} on the ToolShop demo API.
 *
 * <p>Each test logs in, or sends a request, on its own. No test depends on another test's result.
 * Credentials come from the {@code demo} profile and the {@code CUSTOMER_PASSWORD} environment
 * variable.
 *
 * @see UserService
 * @see TokenManager
 */
@Feature("Authentication")
@Story("Login")
@Tag("login")
class LoginTests extends ApiTestBase {

    /** Guest client: login is a public endpoint, so no token is sent. */
    private final UserService guest = new UserService();

    /**
     * Valid customer credentials return a 200 response with a bearer token that matches the login
     * response schema.
     */
    @Test
    @DisplayName("Valid customer credentials return a bearer token")
    void validCredentialsReturnToken() {
        Response response =
                guest.login(new LoginRequest(Role.CUSTOMER.email(), Role.CUSTOMER.password()));

        assertEquals(200, response.statusCode());
        SchemaAssertions.assertLoginResponse(response);

        LoginResponse body = response.as(LoginResponse.class);
        assertFalse(body.getAccess_token().isBlank(), "access_token must not be blank");
        assertTrue(
                "bearer".equalsIgnoreCase(body.getToken_type()),
                "token_type must be a bearer scheme, but was: " + body.getToken_type());
    }

    /** A wrong password must be rejected with 401 Unauthorized. */
    @Test
    @DisplayName("Wrong password is rejected with 401")
    void wrongPasswordIsRejected() {
        Response response =
                guest.login(new LoginRequest(Role.CUSTOMER.email(), "not-the-password"));

        assertEquals(401, response.statusCode());
    }

    /** Empty credentials must be rejected with some client error (4xx). */
    @Test
    @DisplayName("Empty credentials are rejected with a client error")
    void emptyCredentialsAreRejected() {
        Response response = guest.login(new LoginRequest("", ""));

        int status = response.statusCode();
        assertTrue(status >= 400 && status < 500, "Expected a 4xx response but got " + status);
    }

    /** {@link TokenManager} logs in once per role and returns the cached token on later calls. */
    @Test
    @DisplayName("TokenManager reuses the cached token for the same role")
    void tokenManagerReusesCachedToken() {
        String first = TokenManager.getToken(Role.CUSTOMER);
        String second = TokenManager.getToken(Role.CUSTOMER);

        assertFalse(first.isBlank(), "token must not be blank");
        assertEquals(first, second, "the second call should return the cached token");
    }
}
