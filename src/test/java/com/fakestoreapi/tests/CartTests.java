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

public class CartTests {

    private CartClient cartClient;
    private AuthClient authClient;
    private String authToken;

    // Seeded test data on fakestoreapi.com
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

        // Obtain auth token once for auth-related tests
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

        // FakeStoreAPI returns 200 with a null body for out-of-range ids rather than 404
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
        // Demonstrates attaching a Bearer token even though FakeStoreAPI does not enforce it.
        // Validates that the server accepts (and ignores) the Authorization header gracefully.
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
        // Snapshots the expected cart shape via cart-schema.json.
        // Any future breaking change to the API contract (renamed field, type change,
        // dropped field) will fail this test immediately.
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
