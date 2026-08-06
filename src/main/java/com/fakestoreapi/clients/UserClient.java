package com.fakestoreapi.clients;

import com.fakestoreapi.constants.Endpoints;
import com.fakestoreapi.models.user.User;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class UserClient extends BaseClient {

    public Response getAllUsers() {
        return get(Endpoints.USERS);
    }

    public Response getAllUsers(Integer limit, String sort) {
        Map<String, Object> params = new HashMap<>();
        if (limit != null) params.put("limit", limit);
        if (sort != null) params.put("sort", sort);

        return get(Endpoints.USERS, null, params);
    }

    public Response getUserById(int id) {
        return get(Endpoints.USER_BY_ID, Map.of("id", id), null);
    }

    public Response createUser(User user) {
        return post(Endpoints.USERS, user);
    }

    public Response updateUser(int id, User user) {
        return put(Endpoints.USER_BY_ID, Map.of("id", id), user);
    }

    public Response patchUser(int id, User user) {
        return patch(Endpoints.USER_BY_ID, Map.of("id", id), user);
    }

    public Response deleteUser(int id) {
        return delete(Endpoints.USER_BY_ID, Map.of("id", id));
    }
}
