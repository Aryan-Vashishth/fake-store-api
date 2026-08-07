package com.fakestoreapi.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response body for a successful {@code POST /auth/login}.
 *
 * <p>FakeStoreAPI returns a single {@code token} field containing a JWT.
 * {@code @JsonIgnoreProperties(ignoreUnknown = true)} is applied defensively
 * so that any additional fields in the response do not cause deserialisation errors.
 *
 * <p>In practice, auth tests read the token directly via {@code jsonPath().getString("token")}
 * rather than deserialising into this class, but the model is provided for completeness
 * and for typed use in future test utilities.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginResponse {

    private String token;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
