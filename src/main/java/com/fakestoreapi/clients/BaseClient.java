package com.fakestoreapi.clients;

import com.fakestoreapi.config.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Base class for all resource clients (Products, Carts, Users, Auth).
 * Centralizes the RequestSpecification so base URI, headers, and logging
 * behavior are defined exactly once, and exposes generic HTTP helpers so
 * resource clients only need to supply a path, params, and a body.
 */
public abstract class BaseClient {

    protected RequestSpecification requestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getInstance().getBaseUrl())
                .setContentType("application/json")
                .setAccept("application/json")
                .log(LogDetail.URI)
                .build();
    }

    protected Response get(String path, Map<String, Object> pathParams, Map<String, Object> queryParams) {
        RequestSpecification request = given().spec(requestSpec());
        if (pathParams != null && !pathParams.isEmpty()) {
            request = request.pathParams(pathParams);
        }
        if (queryParams != null && !queryParams.isEmpty()) {
            request = request.queryParams(queryParams);
        }
        return request.when().get(path);
    }

    protected Response get(String path) {
        return get(path, null, null);
    }

    protected Response post(String path, Map<String, Object> pathParams, Object body) {
        RequestSpecification request = given().spec(requestSpec());
        if (pathParams != null && !pathParams.isEmpty()) {
            request = request.pathParams(pathParams);
        }
        if (body != null) {
            request = request.body(body);
        }
        return request.when().post(path);
    }

    protected Response post(String path, Object body) {
        return post(path, null, body);
    }

    protected Response put(String path, Map<String, Object> pathParams, Object body) {
        RequestSpecification request = given().spec(requestSpec());
        if (pathParams != null && !pathParams.isEmpty()) {
            request = request.pathParams(pathParams);
        }
        if (body != null) {
            request = request.body(body);
        }
        return request.when().put(path);
    }

    protected Response put(String path, Object body) {
        return put(path, null, body);
    }

    protected Response patch(String path, Map<String, Object> pathParams, Object body) {
        RequestSpecification request = given().spec(requestSpec());
        if (pathParams != null && !pathParams.isEmpty()) {
            request = request.pathParams(pathParams);
        }
        if (body != null) {
            request = request.body(body);
        }
        return request.when().patch(path);
    }

    protected Response patch(String path, Object body) {
        return patch(path, null, body);
    }

    protected Response delete(String path, Map<String, Object> pathParams) {
        RequestSpecification request = given().spec(requestSpec());
        if (pathParams != null && !pathParams.isEmpty()) {
            request = request.pathParams(pathParams);
        }
        return request.when().delete(path);
    }

    protected Response delete(String path) {
        return delete(path, null);
    }
}
