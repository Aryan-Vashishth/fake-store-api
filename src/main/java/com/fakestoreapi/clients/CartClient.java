package com.fakestoreapi.clients;

import com.fakestoreapi.constants.Endpoints;
import com.fakestoreapi.models.Cart;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * Client for all {@code /carts} endpoints on FakeStoreAPI.
 *
 * <p>Each method is a thin wrapper that maps a business-level operation (e.g. "get cart by id")
 * to the correct HTTP verb and path, then delegates to {@link BaseClient}. Tests receive the
 * raw REST Assured {@link Response} and own all assertions.
 *
 * <p>Every instance creates its own {@link BaseClient#requestSpec()}, so multiple instances
 * running in parallel TestNG threads do not share state.
 */
public class CartClient extends BaseClient {

    /**
     * Fetches all carts with no filters applied.
     *
     * @return {@link Response} for {@code GET /carts}
     */
    public Response getAllCarts() {
        return get(Endpoints.CARTS);
    }

    /**
     * Fetches carts with optional filtering and sorting.
     *
     * <p>Any {@code null} argument is simply omitted from the query string, so callers
     * can pass {@code null} for parameters they do not want to set.
     *
     * @param limit     maximum number of carts to return; {@code null} for no limit
     * @param sort      sort direction -- {@code "asc"} or {@code "desc"}; {@code null} for default
     * @param startDate lower bound for the cart date filter (ISO format); {@code null} to skip
     * @param endDate   upper bound for the cart date filter (ISO format); {@code null} to skip
     * @return {@link Response} for {@code GET /carts?limit=...&sort=...}
     */
    public Response getAllCarts(Integer limit, String sort, String startDate, String endDate) {
        Map<String, Object> params = new HashMap<>();
        if (limit != null)     params.put("limit", limit);
        if (sort != null)      params.put("sort", sort);
        if (startDate != null) params.put("startdate", startDate);
        if (endDate != null)   params.put("enddate", endDate);

        return get(Endpoints.CARTS, null, params);
    }

    /**
     * Fetches a single cart by its numeric ID.
     *
     * <p>FakeStoreAPI returns HTTP 200 with a {@code null} body for IDs that do not exist,
     * rather than a 404 -- see the negative test in {@code CartTests}.
     *
     * @param id cart ID
     * @return {@link Response} for {@code GET /carts/{id}}
     */
    public Response getCartById(int id) {
        return get(Endpoints.CART_BY_ID, Map.of("id", id), null);
    }

    /**
     * Fetches all carts that belong to a specific user.
     *
     * @param userId the user whose carts are requested
     * @return {@link Response} for {@code GET /carts/user/{userId}}
     */
    public Response getCartsByUser(int userId) {
        return get(Endpoints.CARTS_BY_USER, Map.of("userId", userId), null);
    }

    /**
     * Creates a new cart.
     *
     * <p>FakeStoreAPI does not persist the cart -- it echoes back the payload with a
     * generated {@code id}. The response status is 200 or 201 depending on the server version.
     *
     * @param cart the cart to create; Jackson serialises this to JSON
     * @return {@link Response} for {@code POST /carts}
     */
    public Response createCart(Cart cart) {
        return post(Endpoints.CARTS, cart);
    }

    /**
     * Fully replaces a cart (PUT semantics).
     *
     * @param id   ID of the cart to replace
     * @param cart replacement payload; Jackson serialises this to JSON
     * @return {@link Response} for {@code PUT /carts/{id}}
     */
    public Response updateCart(int id, Cart cart) {
        return put(Endpoints.CART_BY_ID, Map.of("id", id), cart);
    }

    /**
     * Partially updates a cart (PATCH semantics).
     *
     * <p>Only the fields set on {@code cart} are sent; unset (null) fields are omitted
     * by Jackson's default serialisation behaviour.
     *
     * @param id   ID of the cart to patch
     * @param cart partial payload containing only the fields to update
     * @return {@link Response} for {@code PATCH /carts/{id}}
     */
    public Response patchCart(int id, Cart cart) {
        return patch(Endpoints.CART_BY_ID, Map.of("id", id), cart);
    }

    /**
     * Deletes a cart by ID.
     *
     * <p>FakeStoreAPI echoes the deleted cart object in the response body rather than
     * returning an empty 204, which lets callers verify which cart was removed.
     *
     * @param id ID of the cart to delete
     * @return {@link Response} for {@code DELETE /carts/{id}}
     */
    public Response deleteCart(int id) {
        return delete(Endpoints.CART_BY_ID, Map.of("id", id));
    }
}
