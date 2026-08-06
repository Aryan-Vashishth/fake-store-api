package com.fakestoreapi.clients;

import com.fakestoreapi.constants.Endpoints;
import com.fakestoreapi.models.Cart;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

public class CartClient extends BaseClient {

    public Response getAllCarts() {
        return get(Endpoints.CARTS);
    }

    public Response getAllCarts(Integer limit, String sort, String startDate, String endDate) {
        Map<String, Object> params = new HashMap<>();
        if (limit != null) params.put("limit", limit);
        if (sort != null) params.put("sort", sort);
        if (startDate != null) params.put("startdate", startDate);
        if (endDate != null) params.put("enddate", endDate);

        return get(Endpoints.CARTS, null, params);
    }

    public Response getCartById(int id) {
        return get(Endpoints.CART_BY_ID, Map.of("id", id), null);
    }

    public Response getCartsByUser(int userId) {
        return get(Endpoints.CARTS_BY_USER, Map.of("userId", userId), null);
    }

    public Response createCart(Cart cart) {
        return post(Endpoints.CARTS, cart);
    }

    public Response updateCart(int id, Cart cart) {
        return put(Endpoints.CART_BY_ID, Map.of("id", id), cart);
    }

    public Response patchCart(int id, Cart cart) {
        return patch(Endpoints.CART_BY_ID, Map.of("id", id), cart);
    }

    public Response deleteCart(int id) {
        return delete(Endpoints.CART_BY_ID, Map.of("id", id));
    }
}
