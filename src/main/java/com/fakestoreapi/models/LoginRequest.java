package com.fakestoreapi.models;

/**
 * Request body for {@code POST /auth/login}.
 *
 * <p>Jackson serialises instances of this class to {@code {"username":"...","password":"..."}}
 * which is the format expected by FakeStoreAPI's authentication endpoint.
 * No {@code @JsonIgnoreProperties} is needed here because this class is only ever
 * written (serialised), never read (deserialised) from an API response.
 */
public class LoginRequest {

    private String username;
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
