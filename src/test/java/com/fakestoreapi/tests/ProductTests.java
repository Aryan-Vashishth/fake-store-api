package com.fakestoreapi.tests;

import com.fakestoreapi.clients.ProductClient;
import com.fakestoreapi.models.Product;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.*;

/**
 * End-to-end test suite for the {@code /products} endpoints of FakeStoreAPI.
 *
 * <h3>Coverage</h3>
 * <ul>
 *   <li>Positive CRUD -- GET (list + by ID + by category), POST, PUT, PATCH, DELETE</li>
 *   <li>Filtering -- {@code limit} and {@code sort} query parameters</li>
 *   <li>Negative case -- out-of-range ID returns 200 with an empty body (documented API quirk)</li>
 * </ul>
 *
 * <h3>Design decisions</h3>
 * <ul>
 *   <li>A fresh {@link ProductClient} is created in {@code @BeforeClass} so this class
 *       can run concurrently with {@code CartTests} in the parallel TestNG suite without
 *       sharing any state.</li>
 *   <li>Write operations (POST, PUT, PATCH, DELETE) are tested for response shape only --
 *       FakeStoreAPI does not persist mutations, so there is no point asserting state
 *       with a follow-up GET.</li>
 *   <li>The sort test compares first IDs from ascending and descending responses rather
 *       than asserting a full ordered list, which is more resilient to seeded data changes.</li>
 * </ul>
 */
public class ProductTests {

    private ProductClient productClient;

    @BeforeClass
    public void setUp() {
        productClient = new ProductClient();
    }

    // ── GET /products ─────────────────────────────────────────────────────────

    @Test
    public void getAllProducts_returns200AndNonEmptyList() {
        Response response = productClient.getAllProducts();

        assertEquals(response.statusCode(), 200);
        List<Product> products = response.jsonPath().getList("", Product.class);
        assertFalse(products.isEmpty(), "Product list should not be empty");
    }

    @Test
    public void getAllProducts_withLimit_returnsCorrectCount() {
        int limit = 5;
        Response response = productClient.getAllProducts(limit, null);

        assertEquals(response.statusCode(), 200);
        List<Product> products = response.jsonPath().getList("", Product.class);
        assertEquals(products.size(), limit, "Limit param should restrict result size");
    }

    @Test
    public void getAllProducts_withSortDesc_returnsHigherIdFirst() {
        Response asc  = productClient.getAllProducts(null, "asc");
        Response desc = productClient.getAllProducts(null, "desc");

        assertEquals(asc.statusCode(), 200);
        assertEquals(desc.statusCode(), 200);

        List<Integer> ascIds  = asc.jsonPath().getList("id", Integer.class);
        List<Integer> descIds = desc.jsonPath().getList("id", Integer.class);

        assertFalse(ascIds.isEmpty());
        assertFalse(descIds.isEmpty());
        // first id of desc list should be larger than first id of asc list
        assertTrue(descIds.get(0) > ascIds.get(0),
                "Descending sort should place higher ids first");
    }

    // ── GET /products/{id} ────────────────────────────────────────────────────

    @Test
    public void getProductById_validId_returns200AndMatchingId() {
        int id = 1;
        Response response = productClient.getProductById(id);

        assertEquals(response.statusCode(), 200);
        assertEquals(response.jsonPath().getInt("id"), id);
        assertNotNull(response.jsonPath().getString("title"), "title should not be null");
    }

    @Test
    public void getProductById_outOfRangeId_returnsEmptyBody() {
        Response response = productClient.getProductById(9999);

        // FakeStoreAPI returns HTTP 200 with a completely empty body for non-existent
        // product IDs rather than a 404. This test asserts the actual observed behaviour
        // so a regression is detectable if the API is corrected to return 404 in the future.
        assertEquals(response.statusCode(), 200);
        assertTrue(response.getBody().asString().isBlank(),
                "Non-existent product should return an empty body");
    }

    // ── GET /products/categories ──────────────────────────────────────────────

    @Test
    public void getAllCategories_returns200AndKnownCategories() {
        Response response = productClient.getAllCategories();

        assertEquals(response.statusCode(), 200);
        List<String> categories = response.jsonPath().getList("", String.class);
        assertTrue(categories.contains("electronics"), "should contain electronics");
        assertTrue(categories.contains("jewelery"),    "should contain jewelery");
    }

    // ── GET /products/category/{category} ────────────────────────────────────

    @Test
    public void getProductsByCategory_electronics_returns200AndOnlyElectronics() {
        Response response = productClient.getProductsByCategory("electronics");

        assertEquals(response.statusCode(), 200);
        List<String> categories = response.jsonPath().getList("category", String.class);
        assertFalse(categories.isEmpty(), "electronics category should have products");
        categories.forEach(c ->
                assertEquals(c, "electronics", "all products must belong to requested category"));
    }

    @Test
    public void getProductsByCategory_withLimit_respectsLimit() {
        int limit = 2;
        Response response = productClient.getProductsByCategory("electronics", limit, null);

        assertEquals(response.statusCode(), 200);
        List<?> products = response.jsonPath().getList("");
        assertEquals(products.size(), limit);
    }

    // ── POST /products ────────────────────────────────────────────────────────

    @Test
    public void createProduct_returns200AndEchosFields() {
        Product newProduct = new Product(
                "Test Widget",
                29.99,
                "A sample product for testing",
                "electronics",
                "https://fakestoreapi.com/img/placeholder.jpg"
        );

        Response response = productClient.createProduct(newProduct);

        int status = response.statusCode();
        assertTrue(status == 200 || status == 201, "Expected 200 or 201 but got " + status);
        assertNotNull(response.jsonPath().get("id"), "created product should have an id");
        assertEquals(response.jsonPath().getString("title"), newProduct.getTitle());
        assertEquals(response.jsonPath().getDouble("price"), newProduct.getPrice());
    }

    // ── PUT /products/{id} ────────────────────────────────────────────────────

    @Test
    public void updateProduct_returns200AndUpdatedFields() {
        Product updated = new Product(
                "Updated Widget",
                49.99,
                "Updated description",
                "electronics",
                "https://fakestoreapi.com/img/placeholder.jpg"
        );

        Response response = productClient.updateProduct(1, updated);

        assertEquals(response.statusCode(), 200);
        assertEquals(response.jsonPath().getString("title"), updated.getTitle());
        assertEquals(response.jsonPath().getDouble("price"), updated.getPrice());
    }

    // ── PATCH /products/{id} ──────────────────────────────────────────────────

    @Test
    public void patchProduct_returns200AndReflectsPatch() {
        Product patch = new Product();
        patch.setTitle("Patched Title");

        Response response = productClient.patchProduct(1, patch);

        assertEquals(response.statusCode(), 200);
        assertEquals(response.jsonPath().getString("title"), "Patched Title");
    }

    // ── DELETE /products/{id} ─────────────────────────────────────────────────

    @Test
    public void deleteProduct_returns200AndDeletedProduct() {
        Response response = productClient.deleteProduct(1);

        assertEquals(response.statusCode(), 200);
        assertEquals(response.jsonPath().getInt("id"), 1);
    }
}
