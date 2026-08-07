# FakeStoreAPI Test Automation Framework

## Quick Start

Requires **JDK 17+** and **Maven 3.8+**. No browser or extra tooling needed.

```bash
# 1. Clone
git clone https://github.com/Aryan-Vashishth/fake-store-api.git
cd fake-store-api

# 2. Run the suite and open the report
mvn test allure:serve
```

That's it. Tests run first, then the report opens in your browser automatically.

To run a single class or point at a different environment:
```bash
mvn test -Dtest=CartTests
mvn test -Dbase.url=https://staging.fakestoreapi.com
```

---

## Framework Stack & Rationale

| Layer | Choice | Why |
|---|---|---|
| HTTP client | **REST Assured 5.5** | Fluent DSL purpose-built for REST API testing; built-in JSON/XML parsing, response spec chaining, and JSON Schema validation out of the box. Zero boilerplate compared to raw `HttpClient`. |
| Test runner | **TestNG 7.9** | Native `@DataProvider` for data-driven tests, `@BeforeClass`/`@AfterClass` lifecycle hooks, parallel execution config via `testng.xml`, and rich XML/HTML reporting without plugins. |
| Serialisation | **Jackson 2.17** | Industry-standard, annotation-driven POJO mapping (`@JsonIgnoreProperties`). Handles unknown fields gracefully and integrates directly with REST Assured's body serialisation. |
| Contract testing | **rest-assured json-schema-validator 5.5** | Validates live responses against a JSON Schema snapshot (`cart-schema.json`) in one assertion. Any future field rename, type change, or removal fails the test immediately. |
| Build | **Maven 3 + Surefire 3.5** | Ubiquitous CI/CD support; suite entry point is `testng.xml`, runnable with `mvn test` on any machine without IDE setup. |
| Reporting | **Allure 2.28** | Rich HTML reports with per-test request/response logs, pass/fail trends, and retry tracking. Zero test-code changes required. |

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

## Parallelisation

`testng.xml` runs test classes in parallel with 4 threads:

```xml
<suite name="FakeStoreAPI Suite" parallel="classes" thread-count="4">
```

Each test class creates its own client instances so there is no shared mutable state - no synchronisation changes needed. To run individual methods concurrently, change to `parallel="methods"`.

## Reporting

Allure is wired in via `allure-testng` and `allure-maven` in `pom.xml`.

```bash
mvn test allure:serve
```

The report shows per-test request/response logs, pass/fail history trends, and retry tracking with zero changes to test classes.

## CI/CD

`.github/workflows/ci.yml` runs the full suite on every push and pull request to `main`, publishes Allure results as a build artifact, and deploys the HTML report to GitHub Pages on main-branch runs.

```bash
# override the target environment via a GitHub secret:
mvn test -Dbase.url=${{ secrets.STAGING_URL }}
```

Surefire exits non-zero on any test failure, so the pipeline gate is automatic.
