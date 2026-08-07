package com.fakestoreapi.clients;

import com.fakestoreapi.constants.Endpoints;
import com.fakestoreapi.models.LoginRequest;
import io.restassured.response.Response;

/**
 * Client for the {@code /auth/login} endpoint on FakeStoreAPI.
 *
 * <p>Wraps credential-based login into a single method so test classes
 * never construct {@link LoginRequest} directly and authentication logic
 * is not scattered across the test suite.
 */
public class AuthClient extends BaseClient {

    /**
     * Authenticates with the given credentials.
     *
     * <p>On success FakeStoreAPI returns HTTP 200 (or 201) with a JWT in the
     * {@code token} field. On failure it returns HTTP 401 with an error message.
     *
     * @param username registered username (e.g. {@code "mor_2314"})
     * @param password corresponding password
     * @return {@link Response} for {@code POST /auth/login}
     */
    public Response login(String username, String password) {
        return post(Endpoints.LOGIN, new LoginRequest(username, password));
    }
}
