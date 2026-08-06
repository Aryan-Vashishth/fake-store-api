package com.fakestoreapi.clients;

import com.fakestoreapi.constants.Endpoints;
import com.fakestoreapi.models.Product;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * Thin wrapper around all /products endpoints.
 * Every method returns the raw Response so tests decide what to assert.
 */
public class ProductClient extends BaseClient {

    public Response getAllProducts() {
        return get(Endpoints.PRODUCTS);
    }

    public Response getAllProducts(Integer limit, String sort) {
        Map<String, Object> params = new HashMap<>();
        if (limit != null) params.put("limit", limit);
        if (sort != null) params.put("sort", sort);

        return get(Endpoints.PRODUCTS, null, params);
    }

    public Response getProductById(int id) {
        return get(Endpoints.PRODUCT_BY_ID, Map.of("id", id), null);
    }

    public Response getAllCategories() {
        return get(Endpoints.PRODUCT_CATEGORIES);
    }

    public Response getProductsByCategory(String category) {
        return get(Endpoints.PRODUCTS_BY_CATEGORY, Map.of("category", category), null);
    }

    public Response getProductsByCategory(String category, Integer limit, String sort) {
        Map<String, Object> params = new HashMap<>();
        if (limit != null) params.put("limit", limit);
        if (sort != null) params.put("sort", sort);

        return get(Endpoints.PRODUCTS_BY_CATEGORY, Map.of("category", category), params);
    }

    public Response createProduct(Product product) {
        return post(Endpoints.PRODUCTS, product);
    }

    public Response updateProduct(int id, Product product) {
        return put(Endpoints.PRODUCT_BY_ID, Map.of("id", id), product);
    }

    public Response patchProduct(int id, Product product) {
        return patch(Endpoints.PRODUCT_BY_ID, Map.of("id", id), product);
    }

    public Response deleteProduct(int id) {
        return delete(Endpoints.PRODUCT_BY_ID, Map.of("id", id));
    }
}
