<!-- Badges -->
<p style="text-align:center;">
  <img src="https://img.shields.io/badge/Java-17-007396?logo=java" alt="Java 17"/>
  <img src="https://img.shields.io/badge/REST%20Assured-5.5-6DB33F" alt="REST Assured"/>
  <img src="https://img.shields.io/badge/TestNG-parallel-FF6C37" alt="TestNG"/>
  <img src="https://img.shields.io/badge/Allure-reporting-orange" alt="Allure"/>
  <a href="https://github.com/Aryan-Vashishth/fake-store-api/actions/workflows/ci.yml">
    <img src="https://github.com/Aryan-Vashishth/fake-store-api/actions/workflows/ci.yml/badge.svg" alt="Build & Report"/>
  </a>
</p>

<h1 style="text-align:center;">
FakeStoreAPI Automation
</h1>

Automation suite for **FakeStoreAPI** built as part of the Shopflo SDET assignment to demonstrate scalable REST API automation using REST Assured.

The framework focuses on clean API abstractions, reusable client architecture, data-driven testing, schema validation, CI/CD integration, and maintainable test design.

- 30 automated scenarios
- CRUD, Authentication & Contract testing
- Data-driven testing
- REST Assured + TestNG
- Parallel execution
- Allure reporting
- GitHub Actions CI

---

# Example Test

**Conventional REST Assured**

```java
given()
    .contentType(ContentType.JSON)
    .body(cart)
.when()
    .post("/carts")
.then()
    .statusCode(200);
```

**Framework**

```java
Response response = cartClient.createCart(cart);
assertTrue(response.statusCode() == 200 || response.statusCode() == 201);
```

Both approaches use REST Assured underneath.

The difference is architectural.

Tests focus on API behaviour while client classes own endpoint management and request construction.

---

# Why I built this architecture

Most API automation projects eventually accumulate:

- Raw HTTP requests duplicated across test classes
- Endpoint strings scattered throughout the project
- Manual JSON parsing
- Common assertions copied between tests
- Authentication repeated for every scenario

I wanted a layered architecture where tests focus on behaviour while dedicated client classes own communication with the API.

| Conventional API Tests | Framework |
|-------------------------|-----------|
| HTTP requests written inside tests | Client classes own communication |
| Endpoint strings duplicated | Centralised endpoint definitions |
| JSON handled manually | Typed POJO models via Jackson |
| Auth handled repeatedly | Shared authentication client |
| Schema validation added manually | Built-in contract validation |

### Why this design?

- **Readable tests** — scenarios describe API behaviour instead of HTTP implementation.
- **Reusable clients** — endpoint logic lives in one place.
- **Strong typing** — Jackson serializes request bodies into POJOs; responses are accessed via REST Assured's `jsonPath()` DSL.
- **Contract validation** — JSON Schema detects breaking API changes immediately.
- **Data-driven testing** — TestNG DataProviders execute identical scenarios over multiple datasets.
- **Parallel execution** — independent client instances allow concurrent execution without shared state.

---

# Quick Start

Requires **JDK 17+** and **Maven 3.8+**.

```bash
git clone https://github.com/Aryan-Vashishth/fake-store-api.git

cd fake-store-api

mvn clean test allure:serve
```

That's it.

Tests execute automatically before Allure opens.

Run a single class:

```bash
mvn test -Dtest=CartTests
```

Target another environment:

```bash
mvn test -Dbase.url=https://staging.fakestoreapi.com
```

---

# Test Coverage

| Module | Positive | Negative | Other |
|--------|---------:|---------:|------:|
| Products | 11 | 1 | - |
| Carts | 9 | 2 | - |
| Authentication | 2 | 1 | - |
| Data Driven | - | - | 3 |
| Contract Validation | - | - | 1 |
| **Total** | **21** | **5** | **4** |

---

# Reporting

Allure generates an interactive HTML report after every run.

- Pass / fail summary
- Execution timeline

```bash
mvn test allure:serve
```

---

# CI

Every push and pull request executes the complete suite.

The Allure report is uploaded as a build artifact after every run and deployed to GitHub Pages on main-branch pushes.

GitHub Actions automatically fails the build if any test fails.

---

# Project Structure

```text
src/
├── main/
│   └── java/com/fakestoreapi/
│       ├── clients/
│       ├── config/
│       ├── constants/
│       └── models/
│
├── test/
│   ├── java/com/fakestoreapi/
│   │   ├── mock/
│   │   │       WireMockLifecycle.java
│   │   └── tests/
│   │           ProductTests.java
│   │           CartTests.java
│   │
│   └── resources/
│           schemas/
│               cart-schema.json
│           wiremock/mappings/
│               auth.json
│               carts.json
│               products.json
│
testng.xml
```

---

<details open>
<summary><span style="font-size:1.15em;font-weight:600;">Architecture</span></summary>

```text
        Test
          │
          ▼
    Client Layer
          │
          ▼
   REST Assured
          │
          ▼
   HTTP Request
          │
          ▼
   FakeStoreAPI
          │
          ▼
    JSON Response
          │
          ▼
 Jackson POJO Mapping
          │
          ▼
 Assertions / Schema Validation
```

Tests describe behaviour.

The client layer owns communication.

</details>

---

<details open>
<summary><span style="font-size:1.15em;font-weight:600;">Contract Testing</span></summary>

Responses are validated against a JSON Schema snapshot.

```text
Live API Response
        │
        ▼
JSON Schema Validator
        │
        ▼
Schema Snapshot
        │
        ▼
Pass / Fail
```

Any missing field, renamed property or type change immediately fails the test.

</details>

---

# Framework Stack

| Layer | Choice |
|------|---------|
| HTTP | REST Assured 5.5 |
| Test Runner | TestNG 7.9 |
| Serialization | Jackson |
| Contract Testing | JSON Schema Validator |
| Reporting | Allure |
| Build | Maven |
| CI | GitHub Actions |

---

# Extension Plan

**Current**

- CRUD testing
- Authentication
- Contract validation
- Data-driven testing
- Parallel execution
- WireMock stubs for CI isolation
- GitHub Actions

**Next**

- OpenAPI Specification validation
- Response Specifications
- Retry & resilience testing

**Future**

- Pact Contract Testing
- Performance testing
- GraphQL support
- API security testing

---

*Tests describe behaviour. Client classes own communication.*