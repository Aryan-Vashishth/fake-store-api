package com.fakestoreapi.clients;

import com.fakestoreapi.constants.Endpoints;
import com.fakestoreapi.models.Product;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * Client for all {@code /products} endpoints on FakeStoreAPI.
 *
 * <p>Provides a method per API operation, each returning the raw REST Assured
 * {@link Response} so that test classes own all assertions. Business logic (which
 * fields to check, what status codes to accept) stays in the test layer.
 *
 * <p>Overloaded variants of {@code getAllProducts} and {@code getProductsByCategory}
 * allow callers to opt in to {@code limit} and {@code sort} parameters without
 * passing {@code null} for parameters they do not need.
 */
public class ProductClient extends BaseClient {

    /**
     * Fetches all products with no filters applied.
     *
     * @return {@link Response} for {@code GET /products}
     */
    public Response getAllProducts() {
        return get(Endpoints.PRODUCTS);
    }

    /**
     * Fetches products with optional limit and sort parameters.
     *
     * @param limit maximum number of products to return; {@code null} to omit
     * @param sort  sort direction -- {@code "asc"} or {@code "desc"}; {@code null} to omit
     * @return {@link Response} for {@code GET /products?limit=...&sort=...}
     */
    public Response getAllProducts(Integer limit, String sort) {
        Map<String, Object> params = new HashMap<>();
        if (limit != null) params.put("limit", limit);
        if (sort != null)  params.put("sort", sort);

        return get(Endpoints.PRODUCTS, null, params);
    }

    /**
     * Fetches a single product by its numeric ID.
     *
     * <p>FakeStoreAPI returns HTTP 200 with an empty body for IDs that do not exist,
     * rather than a 404 -- see the negative test in {@code ProductTests}.
     *
     * @param id product ID
     * @return {@link Response} for {@code GET /products/{id}}
     */
    public Response getProductById(int id) {
        return get(Endpoints.PRODUCT_BY_ID, Map.of("id", id), null);
    }

    /**
     * Fetches the list of all product category names.
     *
     * @return {@link Response} for {@code GET /products/categories}
     */
    public Response getAllCategories() {
        return get(Endpoints.PRODUCT_CATEGORIES);
    }

    /**
     * Fetches all products in the given category.
     *
     * @param category category slug (e.g. {@code "electronics"}, {@code "jewelery"})
     * @return {@link Response} for {@code GET /products/category/{category}}
     */
    public Response getProductsByCategory(String category) {
        return get(Endpoints.PRODUCTS_BY_CATEGORY, Map.of("category", category), null);
    }

    /**
     * Fetches products in the given category with optional limit and sort.
     *
     * @param category category slug
     * @param limit    maximum number of products to return; {@code null} to omit
     * @param sort     sort direction -- {@code "asc"} or {@code "desc"}; {@code null} to omit
     * @return {@link Response} for {@code GET /products/category/{category}?limit=...&sort=...}
     */
    public Response getProductsByCategory(String category, Integer limit, String sort) {
        Map<String, Object> params = new HashMap<>();
        if (limit != null) params.put("limit", limit);
        if (sort != null)  params.put("sort", sort);

        return get(Endpoints.PRODUCTS_BY_CATEGORY, Map.of("category", category), params);
    }

    /**
     * Creates a new product.
     *
     * <p>FakeStoreAPI echoes back the payload with a generated {@code id}.
     * The product is not actually persisted server-side.
     *
     * @param product the product to create; Jackson serialises this to JSON
     * @return {@link Response} for {@code POST /products}
     */
    public Response createProduct(Product product) {
        return post(Endpoints.PRODUCTS, product);
    }

    /**
     * Fully replaces a product (PUT semantics).
     *
     * @param id      ID of the product to replace
     * @param product replacement payload
     * @return {@link Response} for {@code PUT /products/{id}}
     */
    public Response updateProduct(int id, Product product) {
        return put(Endpoints.PRODUCT_BY_ID, Map.of("id", id), product);
    }

    /**
     * Partially updates a product (PATCH semantics).
     *
     * @param id      ID of the product to patch
     * @param product partial payload containing only the fields to update
     * @return {@link Response} for {@code PATCH /products/{id}}
     */
    public Response patchProduct(int id, Product product) {
        return patch(Endpoints.PRODUCT_BY_ID, Map.of("id", id), product);
    }

    /**
     * Deletes a product by ID.
     *
     * <p>FakeStoreAPI echoes the deleted product in the response body.
     *
     * @param id ID of the product to delete
     * @return {@link Response} for {@code DELETE /products/{id}}
     */
    public Response deleteProduct(int id) {
        return delete(Endpoints.PRODUCT_BY_ID, Map.of("id", id));
    }
}
