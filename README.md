# FakeStoreAPI Test Automation Framework

## Framework Stack & Rationale

| Layer | Choice | Why |
|---|---|---|
| HTTP client | **REST Assured 5.5** | Fluent DSL purpose-built for REST API testing; built-in JSON/XML parsing, response spec chaining, and JSON Schema validation out of the box. Zero boilerplate compared to raw `HttpClient`. |
| Test runner | **TestNG 7.9** | Native `@DataProvider` for data-driven tests, `@BeforeClass`/`@AfterClass` lifecycle hooks, parallel execution config via `testng.xml`, and rich XML/HTML reporting without plugins. |
| Serialisation | **Jackson 2.17** | Industry-standard, annotation-driven POJO mapping (`@JsonIgnoreProperties`). Handles unknown fields gracefully and integrates directly with REST Assured's body serialisation. |
| Contract testing | **rest-assured json-schema-validator 5.5** | Validates live responses against a JSON Schema snapshot (`cart-schema.json`) in one assertion. Any future field rename, type change, or removal fails the test immediately. |
| Build | **Maven 3 + Surefire 3.5** | Ubiquitous CI/CD support; suite entry point is `testng.xml`, runnable with `mvn test` on any machine without IDE setup. |

## Project Structure

```
src/
├── main/java/com/fakestoreapi/
│   ├── clients/        # BaseClient, ProductClient, CartClient, UserClient, AuthClient
│   ├── config/         # ConfigManager  (reads config.properties, supports -D overrides)
│   ├── constants/      # Endpoints
│   └── models/         # Product, Cart, CartProduct, User, LoginRequest, LoginResponse
├── test/
│   ├── java/com/fakestoreapi/tests/
│   │   ├── ProductTests.java   # 12 tests: CRUD + categories + sort/limit
│   │   └── CartTests.java      # 18 tests: CRUD + auth + data-driven + contract
│   └── resources/schemas/
│       └── cart-schema.json    # JSON Schema snapshot for contract test
testng.xml
```

## Running the Suite

```bash
# Full suite
mvn test

# Single class
mvn test -Dtest=CartTests

# Override base URL (e.g. staging)
mvn test -Dbase.url=https://staging.fakestoreapi.com
```

## Test Coverage Summary

| Category | Tests | File |
|---|---|---|
| Products - positive CRUD + filter | 10 | ProductTests |
| Products - negative (empty body for unknown id) | 1 | ProductTests |
| Products - create (201 accepted) | 1 | ProductTests |
| Carts - positive CRUD + filter | 9 | CartTests |
| Carts - negative (out-of-range id, bad limit) | 2 | CartTests |
| Authentication (valid login, invalid login, Bearer header) | 3 | CartTests |
| Data-driven (same POST scenario over productIds 1, 3, 7) | 3 | CartTests |
| Contract / schema (`matchesJsonSchemaInClasspath`) | 1 | CartTests |
| **Total** | **30** | |

---

## Extension Plan

### Parallelisation

TestNG supports thread-level parallelism with a single attribute change in `testng.xml`:

```xml
<suite name="FakeStoreAPI Suite" parallel="classes" thread-count="4">
```

`parallel="classes"` runs each `<test>` block in its own thread. Because every test class instantiates its own client (no shared mutable state), no synchronisation changes are needed in the test code. Scale `thread-count` to match available cores.

For heavier suites, switch to `parallel="methods"` to run individual test methods concurrently.

### Reporting

**Allure** is the lowest-effort high-quality upgrade:

1. Add the dependency and Surefire listener:
```xml
<dependency>
    <groupId>io.qameta.allure</groupId>
    <artifactId>allure-testng</artifactId>
    <version>2.28.0</version>
    <scope>test</scope>
</dependency>
```
2. Run `mvn test` -- Allure writes results to `target/allure-results/`.
3. Serve the report: `allure serve target/allure-results`.

The report includes per-test request/response logs (REST Assured's `LogDetail.URI` already captures URIs), pass/fail history trends, and retries tracking with zero code changes to test classes.

### CI/CD Integration

Add a single step to any pipeline (GitHub Actions, GitLab CI, Jenkins):

```yaml
- name: Run API tests
  run: mvn test -Dbase.url=${{ secrets.STAGING_URL }}
```

Surefire exits non-zero on any failure, so the pipeline gate is automatic. Pair with the Allure GitHub Action to publish the HTML report as a build artefact.
