package com.yourcompany.api.models.request;

/**
 * Request body for {@code POST /users/login}.
 *
 * <p>Models are plain Java objects. REST Assured serializes them to JSON through their getters, so
 * pass an instance directly as the body:
 *
 * <pre>{@code
 * new UserService().login(new LoginRequest("user@example.com", "secret"));
 * }</pre>
 *
 * <p>Use a model when the request has a fixed shape you want to reuse. For one-off bodies in a
 * single test, a {@code Map} is also fine.
 */
public class LoginRequest {

    /** Account email address. */
    private String email;

    /** Account password. Never logged: {@link #toString()} masks it. */
    private String password;

    /**
     * @param email account email address
     * @param password account password
     */
    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    /**
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email the email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return the password
     */
    public String getPassword() {
        return password;
    }

    /**
     * @param password the password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns a log-safe representation. The password is masked so it cannot leak into logs or
     * reports.
     *
     * @return string form with the password replaced by asterisks
     */
    @Override
    public String toString() {
        return "LoginRequest{email='" + email + "', password='****'}";
    }
}
