package com.fakestoreapi.clients;

import com.fakestoreapi.constants.Endpoints;
import com.fakestoreapi.models.user.User;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * Client for all {@code /users} endpoints on FakeStoreAPI.
 *
 * <p>Mirrors the structure of {@link CartClient} and {@link ProductClient}:
 * each method maps one business operation to the correct HTTP verb and path,
 * and returns the raw REST Assured {@link Response} for test-side assertion.
 *
 * <p>User tests are not part of the current test suite but this client is
 * included to keep the framework complete and to demonstrate the extensibility
 * of the shared {@link BaseClient} layer.
 */
public class UserClient extends BaseClient {

    /**
     * Fetches all users with no filters applied.
     *
     * @return {@link Response} for {@code GET /users}
     */
    public Response getAllUsers() {
        return get(Endpoints.USERS);
    }

    /**
     * Fetches users with optional limit and sort parameters.
     *
     * @param limit maximum number of users to return; {@code null} to omit
     * @param sort  sort direction -- {@code "asc"} or {@code "desc"}; {@code null} to omit
     * @return {@link Response} for {@code GET /users?limit=...&sort=...}
     */
    public Response getAllUsers(Integer limit, String sort) {
        Map<String, Object> params = new HashMap<>();
        if (limit != null) params.put("limit", limit);
        if (sort != null)  params.put("sort", sort);

        return get(Endpoints.USERS, null, params);
    }

    /**
     * Fetches a single user by their numeric ID.
     *
     * @param id user ID
     * @return {@link Response} for {@code GET /users/{id}}
     */
    public Response getUserById(int id) {
        return get(Endpoints.USER_BY_ID, Map.of("id", id), null);
    }

    /**
     * Creates a new user.
     *
     * <p>FakeStoreAPI echoes the payload with a generated {@code id};
     * the user is not actually persisted server-side.
     *
     * @param user the user to create; Jackson serialises this to JSON
     * @return {@link Response} for {@code POST /users}
     */
    public Response createUser(User user) {
        return post(Endpoints.USERS, user);
    }

    /**
     * Fully replaces a user record (PUT semantics).
     *
     * @param id   ID of the user to replace
     * @param user replacement payload
     * @return {@link Response} for {@code PUT /users/{id}}
     */
    public Response updateUser(int id, User user) {
        return put(Endpoints.USER_BY_ID, Map.of("id", id), user);
    }

    /**
     * Partially updates a user record (PATCH semantics).
     *
     * @param id   ID of the user to patch
     * @param user partial payload containing only the fields to update
     * @return {@link Response} for {@code PATCH /users/{id}}
     */
    public Response patchUser(int id, User user) {
        return patch(Endpoints.USER_BY_ID, Map.of("id", id), user);
    }

    /**
     * Deletes a user by ID.
     *
     * @param id ID of the user to delete
     * @return {@link Response} for {@code DELETE /users/{id}}
     */
    public Response deleteUser(int id) {
        return delete(Endpoints.USER_BY_ID, Map.of("id", id));
    }
}
