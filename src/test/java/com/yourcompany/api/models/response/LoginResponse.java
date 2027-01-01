package com.yourcompany.api.models.response;

import com.yourcompany.api.base.TokenManager;

/**
 * Response body returned by {@code POST /users/login}.
 *
 * <p>Deserialize a response into this class with {@code response.as(LoginResponse.class)}. {@link
 * TokenManager} uses it to read the access token and its lifetime.
 *
 * <p>{@code expires_in} is a {@code String} so it accepts both {@code 3600} and {@code "3600"} from
 * the server. Parse it where you need a number.
 */
public class LoginResponse {

    /** Bearer token to send in the {@code Authorization} header. */
    private String access_token;

    /** Token scheme, usually {@code "Bearer"}. */
    private String token_type;

    /** Token lifetime in seconds, as returned by the server. */
    private String expires_in;

    /**
     * @param access_token bearer token
     * @param token_type token scheme
     * @param expires_in lifetime in seconds
     */
    public LoginResponse(String access_token, String token_type, String expires_in) {
        this.access_token = access_token;
        this.token_type = token_type;
        this.expires_in = expires_in;
    }

    /** No-argument constructor, used by the JSON deserializer. */
    public LoginResponse() {}

    /**
     * @return the bearer token
     */
    public String getAccess_token() {
        return access_token;
    }

    /**
     * @return the token scheme, for example {@code "Bearer"}
     */
    public String getToken_type() {
        return token_type;
    }

    /**
     * @return the token lifetime in seconds, as a string
     */
    public String getExpires_in() {
        return expires_in;
    }
}
