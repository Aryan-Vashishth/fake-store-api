package com.fakestoreapi.clients;

import com.fakestoreapi.constants.Endpoints;
import com.fakestoreapi.models.LoginRequest;
import io.restassured.response.Response;

public class AuthClient extends BaseClient {

    public Response login(String username, String password) {
        return post(Endpoints.LOGIN, new LoginRequest(username, password));
    }
}
