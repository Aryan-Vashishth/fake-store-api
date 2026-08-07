package com.fakestoreapi.tests;

import com.fakestoreapi.clients.AuthClient;
import com.fakestoreapi.clients.CartClient;
import com.fakestoreapi.config.ConfigManager;
import com.fakestoreapi.models.Cart;
import com.fakestoreapi.models.CartProduct;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.testng.Assert.*;

/**
 * End-to-end test suite for the {@code /carts} and {@code /auth/login} endpoints
 * of FakeStoreAPI.
 *
 * <h3>Coverage</h3>
 * <ul>
 *   <li>Positive CRUD -- GET (list + by ID + by user), POST, PUT, PATCH, DELETE</li>
 *   <li>Negative cases -- out-of-range ID, negative limit query parameter</li>
 *   <li>Authentication -- valid login, invalid login, Bearer token header usage</li>
 *   <li>Data-driven -- same POST scenario repeated over multiple product IDs via {@link DataProvider}</li>
 *   <li>Contract / schema -- {@code GET /carts/1} response validated against {@code cart-schema.json}</li>
 * </ul>
 *
 * <h3>Design decisions</h3>
 * <ul>
 *   <li>Client instances are created fresh per class (in {@code @BeforeClass}) rather than
 *       shared statically, so parallel TestNG threads each get their own client with no
 *       shared mutable state.</li>
 *   <li>The auth token is obtained once in {@code @BeforeClass} and stored in a field so
 *       individual tests that need it do not each perform a separate login round-trip.</li>
 *   <li>FakeStoreAPI accepts both 200 and 201 for write operations depending on the
 *       server version, so mutation tests use {@code assertTrue(status == 200 || status == 201)}
 *       rather than a hard-coded single code.</li>
 * </ul>
 */
public class CartTests {

    private CartClient cartClient;
    private AuthClient authClient;
    private String authToken;

    // IDs and credentials that are permanently seeded in FakeStoreAPI's dataset.
    // Using constants keeps tests readable and makes it easy to update if the dataset changes.
    private static final int VALID_CART_ID   = 1;
    private static final int VALID_USER_ID   = 1;
    private static final String VALID_DATE   = "2020-03-02";
    private static final String VALID_USER   = "mor_2314";
    private static final String VALID_PASS   = "83r5^_";
    private static final String INVALID_USER = "no_such_user_xyz";
    private static final String INVALID_PASS = "wrong_pass_xyz";

    @BeforeClass
    public void setUp() {
        cartClient = new CartClient();
        authClient = new AuthClient();

        // Fetch the token once and cache it -- each auth-related test should not
        // perform its own login because that would make tests order-dependent and slower.
        // If login fails at setup time, authToken stays null and the relevant test
        // will fail with a clear assertion message rather than an NPE.
        Response loginResponse = authClient.login(VALID_USER, VALID_PASS);
        if (loginResponse.statusCode() == 200 || loginResponse.statusCode() == 201) {
            authToken = loginResponse.jsonPath().getString("token");
        }
    }

    // ── POSITIVE: GET /carts ──────────────────────────────────────────────────

    @Test
    public void getAllCarts_returns200AndNonEmptyList() {
        Response response = cartClient.getAllCarts();

        assertEquals(response.statusCode(), 200);
        List<?> carts = response.jsonPath().getList("");
        assertFalse(carts.isEmpty(), "Cart list should not be empty");
    }

    @Test
    public void getAllCarts_withLimit_returnsCorrectCount() {
        int limit = 3;
        Response response = cartClient.getAllCarts(limit, null, null, null);

        assertEquals(response.statusCode(), 200);
        List<?> carts = response.jsonPath().getList("");
        assertEquals(carts.size(), limit, "Limit param should restrict result count");
    }

    @Test
    public void getAllCarts_withSortDesc_returnsHigherIdFirst() {
        Response asc  = cartClient.getAllCarts(null, "asc",  null, null);
        Response desc = cartClient.getAllCarts(null, "desc", null, null);

        assertEquals(asc.statusCode(), 200);
        assertEquals(desc.statusCode(), 200);

        List<Integer> ascIds  = asc.jsonPath().getList("id", Integer.class);
        List<Integer> descIds = desc.jsonPath().getList("id", Integer.class);

        assertFalse(ascIds.isEmpty());
        assertFalse(descIds.isEmpty());
        assertTrue(descIds.get(0) > ascIds.get(0),
                "Descending sort should place the highest id first");
    }

    // ── POSITIVE: GET /carts/{id} ─────────────────────────────────────────────

    @Test
    public void getCartById_validId_returns200WithMatchingCart() {
        Response response = cartClient.getCartById(VALID_CART_ID);

        assertEquals(response.statusCode(), 200);
        assertEquals(response.jsonPath().getInt("id"), VALID_CART_ID);
        assertNotNull(response.jsonPath().get("userId"),   "userId should be present");
        assertNotNull(response.jsonPath().get("date"),     "date should be present");
        assertNotNull(response.jsonPath().getList("products"), "products array should be present");
    }

    // ── POSITIVE: GET /carts/user/{userId} ───────────────────────────────────

    @Test
    public void getCartsByUser_validUserId_returns200AndBelongToUser() {
        Response response = cartClient.getCartsByUser(VALID_USER_ID);

        assertEquals(response.statusCode(), 200);
        List<Integer> userIds = response.jsonPath().getList("userId", Integer.class);
        assertFalse(userIds.isEmpty(), "Should find at least one cart for userId=" + VALID_USER_ID);
        userIds.forEach(uid ->
                assertEquals(uid, VALID_USER_ID,
                        "Every returned cart must belong to the requested user"));
    }

    // ── POSITIVE: POST /carts ─────────────────────────────────────────────────

    @Test
    public void createCart_returns200WithGeneratedId() {
        Cart cart = buildCart(5, 1);
        Response response = cartClient.createCart(cart);

        int status = response.statusCode();
        assertTrue(status == 200 || status == 201, "Expected 200 or 201 but got " + status);
        assertNotNull(response.jsonPath().get("id"), "Created cart should have a generated id");
    }

    // ── POSITIVE: PUT /carts/{id} ─────────────────────────────────────────────

    @Test
    public void updateCart_returns200WithUpdatedUserId() {
        Cart updated = buildCart(7, 3);
        Response response = cartClient.updateCart(VALID_CART_ID, updated);

        assertEquals(response.statusCode(), 200);
        assertEquals(response.jsonPath().getInt("userId"), 7);
    }

    // ── POSITIVE: PATCH /carts/{id} ───────────────────────────────────────────

    @Test
    public void patchCart_returns200WithPatchedUserId() {
        Cart patch = new Cart();
        patch.setUserId(3);

        Response response = cartClient.patchCart(VALID_CART_ID, patch);

        assertEquals(response.statusCode(), 200);
        assertEquals(response.jsonPath().getInt("userId"), 3);
    }

    // ── POSITIVE: DELETE /carts/{id} ──────────────────────────────────────────

    @Test
    public void deleteCart_returns200WithDeletedCartId() {
        Response response = cartClient.deleteCart(VALID_CART_ID);

        assertEquals(response.statusCode(), 200);
        assertEquals(response.jsonPath().getInt("id"), VALID_CART_ID,
                "Deleted cart id should be echoed back");
    }

    // ── NEGATIVE ──────────────────────────────────────────────────────────────

    @Test
    public void getCartById_outOfRangeId_returnsNullBody() {
        Response response = cartClient.getCartById(9999);

        // FakeStoreAPI documents 404 for missing resources, but in practice it returns
        // HTTP 200 with the literal string "null" as the body. The test asserts this
        // actual behaviour rather than the documented ideal, so regressions are detectable
        // if the API ever changes to a proper 404.
        assertEquals(response.statusCode(), 200);
        assertNull(response.jsonPath().get("id"), "Non-existent cart should have null id in body");
    }

    @Test
    public void getAllCarts_withNegativeLimit_stillReturns200() {
        // API should not crash on unusual query params
        Response response = cartClient.getAllCarts(-1, null, null, null);

        assertEquals(response.statusCode(), 200);
    }

    // ── AUTHENTICATION ────────────────────────────────────────────────────────

    @Test
    public void login_validCredentials_returns200AndNonBlankToken() {
        Response response = authClient.login(VALID_USER, VALID_PASS);

        int status = response.statusCode();
        assertTrue(status == 200 || status == 201, "Expected 200 or 201 but got " + status);
        String token = response.jsonPath().getString("token");
        assertNotNull(token,     "token must not be null");
        assertFalse(token.isBlank(), "token must not be blank");
    }

    @Test
    public void login_invalidCredentials_returns401() {
        Response response = authClient.login(INVALID_USER, INVALID_PASS);

        assertEquals(response.statusCode(), 401);
    }

    @Test
    public void createCart_withAuthorizationHeader_returns200() {
        // This test intentionally bypasses CartClient to construct the request manually.
        // The purpose is to demonstrate how to attach a Bearer token header, which requires
        // building a custom RequestSpecification -- a pattern tests would use against APIs
        // that actually enforce JWT authorisation. FakeStoreAPI accepts the header but does
        // not validate it, so this test primarily documents the pattern.
        assertNotNull(authToken, "Auth token must be obtained in @BeforeClass");

        Cart cart = buildCart(2, 4);

        Response response = given()
                .spec(new RequestSpecBuilder()
                        .setBaseUri(ConfigManager.getInstance().getBaseUrl())
                        .setContentType("application/json")
                        .setAccept("application/json")
                        .addHeader("Authorization", "Bearer " + authToken)
                        .log(LogDetail.URI)
                        .build())
                .body(cart)
                .when()
                .post("/carts");

        int status = response.statusCode();
        assertTrue(status == 200 || status == 201, "Expected 200 or 201 but got " + status);
        assertNotNull(response.jsonPath().get("id"), "Authenticated cart creation should return a new id");
    }

    // ── DATA-DRIVEN ───────────────────────────────────────────────────────────

    /**
     * Supplies three product IDs that are permanently seeded in FakeStoreAPI's dataset.
     * Using a DataProvider rather than a loop keeps each iteration as a distinct test entry
     * in the Allure report and in the Surefire output, making failures easier to pinpoint.
     */
    @DataProvider(name = "productIds")
    public Object[][] productIds() {
        return new Object[][] { {1}, {3}, {7} };
    }

    @Test(dataProvider = "productIds")
    public void createCart_withEachProductId_returns200AndEchosProductId(int productId) {
        Cart cart = new Cart(
                1,
                VALID_DATE,
                List.of(new CartProduct(productId, 2))
        );

        Response response = cartClient.createCart(cart);

        int status = response.statusCode();
        assertTrue(status == 200 || status == 201,
                "Expected 200 or 201 when creating cart with productId=" + productId + " but got " + status);

        List<Integer> returnedIds = response.jsonPath().getList("products.productId", Integer.class);
        assertNotNull(returnedIds, "products array should be present");
        assertFalse(returnedIds.isEmpty(), "products should not be empty in response");
        assertTrue(returnedIds.contains(productId),
                "Response should echo back productId=" + productId);
    }

    // ── CONTRACT / SCHEMA ─────────────────────────────────────────────────────

    @Test
    public void getCartById_responseConformsToContractSchema() {
        // Contract (schema) test: validates the response shape against a JSON Schema snapshot
        // stored in src/test/resources/schemas/cart-schema.json.
        // "additionalProperties: false" in the schema means any renamed, added, or removed
        // field at the top level or inside the products array will cause this test to fail
        // immediately, catching breaking API changes before they reach production consumers.
        // This test uses a raw given() spec because CartClient does not expose a .then()
        // chain -- the schema assertion requires REST Assured's ValidatableResponse API.
        given()
                .spec(new RequestSpecBuilder()
                        .setBaseUri(ConfigManager.getInstance().getBaseUrl())
                        .setContentType("application/json")
                        .setAccept("application/json")
                        .log(LogDetail.URI)
                        .build())
                .when()
                .get("/carts/" + VALID_CART_ID)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/cart-schema.json"));
    }

    // ── HELPER ────────────────────────────────────────────────────────────────

    private Cart buildCart(int userId, int productId) {
        return new Cart(userId, VALID_DATE, List.of(new CartProduct(productId, 1)));
    }
}
