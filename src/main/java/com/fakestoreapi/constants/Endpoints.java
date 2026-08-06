package com.fakestoreapi.constants;

/**
 * All relative API paths for fakestoreapi.com, grouped by resource.
 * Keeping these in one place means a path change only needs one edit.
 */
public final class Endpoints {

    private Endpoints() {
    }

    // Products
    public static final String PRODUCTS = "/products";
    public static final String PRODUCT_BY_ID = "/products/{id}";
    public static final String PRODUCT_CATEGORIES = "/products/categories";
    public static final String PRODUCTS_BY_CATEGORY = "/products/category/{category}";

    // Carts
    public static final String CARTS = "/carts";
    public static final String CART_BY_ID = "/carts/{id}";
    public static final String CARTS_BY_USER = "/carts/user/{userId}";

    // Users
    public static final String USERS = "/users";
    public static final String USER_BY_ID = "/users/{id}";

    // Auth
    public static final String LOGIN = "/auth/login";
}
