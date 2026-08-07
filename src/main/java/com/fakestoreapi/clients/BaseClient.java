package com.fakestoreapi.clients;

import com.fakestoreapi.config.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Abstract base for all resource-specific API clients.
 *
 * <p>Centralises three cross-cutting concerns so no client or test needs to repeat them:
 * <ul>
 *   <li><b>Base URI</b> -- read once from {@link ConfigManager}; overridable via {@code -Dbase.url}
 *       without changing any test code.</li>
 *   <li><b>Default headers</b> -- {@code Content-Type: application/json} and
 *       {@code Accept: application/json} are set on every request.</li>
 *   <li><b>URI logging</b> -- every outbound request URL is printed to stdout at
 *       {@link LogDetail#URI} level, giving enough trace for failure diagnosis without
 *       flooding the console with large request/response bodies.</li>
 * </ul>
 *
 * <p>Subclasses (e.g. {@code CartClient}, {@code ProductClient}) call the protected
 * HTTP helpers and supply only a path, optional parameters, and an optional body.
 * All HTTP mechanics stay in this class.
 *
 * <p><b>Thread safety:</b> {@link #requestSpec()} constructs a new specification per
 * invocation, so parallel TestNG threads each get an isolated instance with no shared
 * mutable state.
 */
public abstract class BaseClient {

    /**
     * Builds a fresh {@link RequestSpecification} for each request.
     *
     * <p>A new spec is constructed per call -- not cached -- so concurrent test threads
     * cannot share or corrupt each other's request state.
     *
     * @return a configured REST Assured request specification
     */
    protected RequestSpecification requestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getInstance().getBaseUrl())
                .setContentType("application/json")
                .setAccept("application/json")
                .log(LogDetail.URI)
                .build();
    }

    /**
     * Sends a GET request with optional path and query parameters.
     *
     * @param path        relative path; may contain REST Assured placeholders such as {@code /carts/{id}}
     * @param pathParams  values for any {@code {placeholder}} tokens in {@code path}; {@code null} is safe
     * @param queryParams query-string parameters to append to the URL; {@code null} is safe
     * @return the raw REST Assured {@link Response} -- callers decide what to assert
     */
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

    /**
     * Convenience overload for GET requests that need no parameters.
     *
     * @param path relative path (no placeholders)
     * @return the raw REST Assured {@link Response}
     */
    protected Response get(String path) {
        return get(path, null, null);
    }

    /**
     * Sends a POST request with an optional path parameters map and a request body.
     *
     * @param path       relative path; may contain path-param placeholders
     * @param pathParams values for any {@code {placeholder}} tokens; {@code null} is safe
     * @param body       object to serialise as the JSON request body; {@code null} sends no body
     * @return the raw REST Assured {@link Response}
     */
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

    /**
     * Convenience overload for POST requests that need no path parameters.
     *
     * @param path relative path (no placeholders)
     * @param body object to serialise as the JSON request body
     * @return the raw REST Assured {@link Response}
     */
    protected Response post(String path, Object body) {
        return post(path, null, body);
    }

    /**
     * Sends a PUT request (full replacement) with an optional path parameters map and a body.
     *
     * @param path       relative path; may contain path-param placeholders
     * @param pathParams values for any {@code {placeholder}} tokens; {@code null} is safe
     * @param body       object to serialise as the JSON request body
     * @return the raw REST Assured {@link Response}
     */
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

    /**
     * Convenience overload for PUT requests that need no path parameters.
     *
     * @param path relative path (no placeholders)
     * @param body object to serialise as the JSON request body
     * @return the raw REST Assured {@link Response}
     */
    protected Response put(String path, Object body) {
        return put(path, null, body);
    }

    /**
     * Sends a PATCH request (partial update) with an optional path parameters map and a body.
     *
     * @param path       relative path; may contain path-param placeholders
     * @param pathParams values for any {@code {placeholder}} tokens; {@code null} is safe
     * @param body       object to serialise as the JSON request body
     * @return the raw REST Assured {@link Response}
     */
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

    /**
     * Convenience overload for PATCH requests that need no path parameters.
     *
     * @param path relative path (no placeholders)
     * @param body object to serialise as the JSON request body
     * @return the raw REST Assured {@link Response}
     */
    protected Response patch(String path, Object body) {
        return patch(path, null, body);
    }

    /**
     * Sends a DELETE request with an optional path parameters map.
     *
     * @param path       relative path; may contain path-param placeholders
     * @param pathParams values for any {@code {placeholder}} tokens; {@code null} is safe
     * @return the raw REST Assured {@link Response}
     */
    protected Response delete(String path, Map<String, Object> pathParams) {
        RequestSpecification request = given().spec(requestSpec());
        if (pathParams != null && !pathParams.isEmpty()) {
            request = request.pathParams(pathParams);
        }
        return request.when().delete(path);
    }

    /**
     * Convenience overload for DELETE requests that need no path parameters.
     *
     * @param path relative path (no placeholders)
     * @return the raw REST Assured {@link Response}
     */
    protected Response delete(String path) {
        return delete(path, null);
    }
}
