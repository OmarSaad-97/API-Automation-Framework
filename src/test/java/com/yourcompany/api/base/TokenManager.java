package com.yourcompany.api.base;

import static io.restassured.RestAssured.given;

import com.yourcompany.api.models.request.LoginRequest;
import com.yourcompany.api.models.response.LoginResponse;
import com.yourcompany.api.utilities.config.ConfigReader;
import com.yourcompany.api.utilities.enums.Role;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Logs in once per {@link Role}, caches the access token, and refreshes it before it expires.
 *
 * <p>Each login response contains {@code expires_in} (seconds). The class stores the time at which
 * a token should be replaced, shortly before it actually expires, so a request never receives an
 * expired token, even in long runs.
 *
 * <p>The refresh point is {@code expires_in} minus a safety margin of 15 seconds. For very short
 * lifetimes the margin is capped at half the lifetime, so the token stays usable for part of its
 * life.
 *
 * <p>The cache is a static map, so all tests in the same JVM share it. Each role logs in at most
 * once per run, unless its token nears expiry or {@link #invalidate(Role)} is called.
 *
 * <p>Refresh and login run inside {@link ConcurrentHashMap#compute}, which locks the entry for one
 * role. If parallel tests need the same role at the same moment, only one logs in and the others
 * receive the new token.
 *
 * <p>The login request is sent directly with REST Assured, not through {@link ApiClient} or {@code
 * UserService}. This avoids a loop, because {@code ApiClient} calls this class to get a token.
 *
 * <p>Configuration keys used:
 *
 * <ul>
 *   <li>{@code api.base.url}: base URL of the API
 *   <li>{@code user.path}: base path of the users endpoints, for example {@code /users}
 *   <li>{@code <prefix>.email} and {@code <prefix>.password}: read through {@link Role}
 * </ul>
 *
 * @author Omar Saad
 * @version 1.1
 * @see Role
 * @see ApiClient
 */
public final class TokenManager {

    /** How long before expiry a token is replaced. Capped at half of the token lifetime. */
    private static final Duration SAFETY_MARGIN = Duration.ofSeconds(15);

    /**
     * Lifetime assumed when the login response has no usable {@code expires_in}. Kept short on
     * purpose, so a missing value causes more logins, not stale tokens.
     */
    private static final long DEFAULT_LIFETIME_SECONDS = 60;

    /** Cached tokens, one entry per role. */
    private static final Map<Role, CachedToken> TOKENS = new ConcurrentHashMap<>();

    private TokenManager() {}

    /**
     * Returns a valid access token for the role.
     *
     * <p>The cached token is returned if it is still well within its lifetime. Otherwise a new
     * login is performed, the new token replaces the old one, and it is returned.
     *
     * @param role authenticated role; must not be {@link Role#GUEST}
     * @return a valid access token for the role
     * @throws IllegalArgumentException if {@code role} is not authenticated
     * @throws IllegalStateException if the login request fails or returns no token
     */
    public static String getToken(Role role) {
        if (!role.isAuthenticated()) {
            throw new IllegalArgumentException(
                    "Role " + role + " is not authenticated and has no token");
        }

        return TOKENS.compute(
                        role,
                        (key, cached) -> {
                            if (cached == null || !cached.isValidAt(Instant.now())) {
                                return login(key);
                            }
                            return cached;
                        })
                .getValue();
    }

    /**
     * Removes the cached token for a role, so the next {@link #getToken(Role)} call logs in again.
     *
     * <p>Only the local copy is cleared. The server is not notified, so the old token may stay
     * valid there until it expires.
     *
     * @param role role whose cached token should be removed
     */
    public static void invalidate(Role role) {
        TOKENS.remove(role);
    }

    /**
     * Sends the login request for a role and builds the cache entry.
     *
     * <p>The start time is recorded before the request is sent, so the expiry estimate is slightly
     * earlier than the server's own. That is the safe direction.
     *
     * @param role role to log in as
     * @return cache entry holding the token and its refresh time
     * @throws IllegalStateException if the status is not {@code 200} or no token is returned
     */
    private static CachedToken login(Role role) {
        Instant requestStarted = Instant.now();

        Response response =
                given().baseUri(ConfigReader.get("api.base.url"))
                        .contentType(ContentType.JSON)
                        .accept(ContentType.JSON)
                        .body(new LoginRequest(role.email(), role.password()))
                        .post(ConfigReader.get("user.path") + "/login");

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Login failed for " + role + " with status " + response.statusCode());
        }

        LoginResponse login = response.as(LoginResponse.class);
        String token = login.getAccess_token();
        if (token == null || token.isEmpty()) {
            throw new IllegalStateException("Login for " + role + " returned no access_token");
        }

        long lifetimeSeconds = parseLifetime(login.getExpires_in());
        Duration margin =
                Duration.ofSeconds(Math.min(SAFETY_MARGIN.getSeconds(), lifetimeSeconds / 2));
        Instant refreshAt = requestStarted.plusSeconds(lifetimeSeconds).minus(margin);

        return new CachedToken(token, refreshAt);
    }

    /**
     * Converts the {@code expires_in} value from the login response into seconds.
     *
     * <p>Accepts a numeric string. Falls back to {@link #DEFAULT_LIFETIME_SECONDS} when the value
     * is missing or not a number.
     *
     * @param raw the {@code expires_in} value, may be {@code null}
     * @return token lifetime in seconds
     */
    private static long parseLifetime(String raw) {
        if (raw == null) {
            return DEFAULT_LIFETIME_SECONDS;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            return DEFAULT_LIFETIME_SECONDS;
        }
    }

    /** An access token together with the time at which it should be replaced. */
    private static final class CachedToken {

        private final String value;
        private final Instant refreshAt;

        /**
         * @param value the access token
         * @param refreshAt the time after which the token must be replaced
         */
        CachedToken(String value, Instant refreshAt) {
            this.value = value;
            this.refreshAt = refreshAt;
        }

        /**
         * @return the access token
         */
        String getValue() {
            return value;
        }

        /**
         * @param now current time
         * @return {@code true} if the token can still be used at {@code now}
         */
        boolean isValidAt(Instant now) {
            return now.isBefore(refreshAt);
        }
    }
}
