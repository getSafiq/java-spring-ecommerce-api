# Java Spring E-Commerce API

[![CI](https://github.com/getSafiq/java-spring-ecommerce-api/actions/workflows/ci.yml/badge.svg)](https://github.com/getSafiq/java-spring-ecommerce-api/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://adoptium.net/)
[![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.4-brightgreen.svg)](https://spring.io/projects/spring-boot)

A production-ready Spring Boot 3 e-commerce REST API built on Java 21, featuring stateless JWT authentication with role-based access control (RBAC), product catalog search, persistent shopping carts, transactional order checkout with optimistic stock locking, RFC 7807 ProblemDetail error handling, OpenAPI/Swagger documentation, Docker Compose with PostgreSQL 16, and Testcontainers integration testing.

---

## Why / Benefits

- **Safe inventory management under concurrency**: Uses JPA `@Version` optimistic locking on `Product` entities and transactional checkout/cancellation so stock is never oversold and cancelled orders automatically restore inventory.
- **Stateless, scalable security**: Spring Security 6 with HMAC-SHA256 JWT tokens, BCrypt password hashing, and method-level `@PreAuthorize` RBAC separates public browsing, customer checkout, and admin catalog/order operations cleanly.
- **Consistent API contracts**: Java 21 `record` DTOs, Jakarta Bean Validation, and Spring's RFC 7807 `ProblemDetail` error responses eliminate ad-hoc error formats.
- **Real database verification**: Runs fast locally on H2 in PostgreSQL compatibility mode and verifies real PostgreSQL 16 behavior in CI via Testcontainers.

## Use Cases

- **Headless e-commerce backend** powering a React, Next.js, Vue, or mobile storefront.
- **B2B/B2C order management service** within a broader retail or ERP ecosystem.
- **Reference architecture** for teams standardizing on Spring Boot 3, Java 21, Spring Security 6 JWT, and Testcontainers.
- **Rapid MVP foundation** for startups launching a multi-category online store with minimal boilerplate.

## Who It's For

- **Backend engineers & architects** looking for a clean, idiomatic Spring Boot 3 + Java 21 REST service blueprint.
- **Full-stack & frontend teams** needing a ready-to-run, Swagger-documented commerce API with Docker Compose.
- **QA & DevOps engineers** evaluating Testcontainers + GitHub Actions CI patterns for Spring Data JPA services.

## Features

- User registration & login with JWT Bearer authentication (`CUSTOMER` and `ADMIN` roles)
- Product catalog CRUD (admin-only) with paginated search by category and keyword (public)
- Persistent per-user shopping cart with stock validation on add/update
- Transactional order checkout that validates availability, decrements stock, snapshots unit prices, and clears the cart
- Order cancellation with automatic stock restoration (blocked once shipped/delivered)
- Admin order status transitions (`PENDING` → `CONFIRMED` → `SHIPPED` → `DELIVERED`)
- Interactive OpenAPI 3 / Swagger UI at `/swagger-ui.html` and Spring Boot Actuator health/metrics
- Spotless (Google Java Format) enforced in CI

## Architecture

```mermaid
flowchart LR
    Client[Web / Mobile Client] -->|Bearer JWT| Filter[JwtAuthenticationFilter]
    Filter --> Sec[Spring Security 6 RBAC]
    Sec --> AuthC[AuthController]
    Sec --> ProdC[ProductController]
    Sec --> CartC[CartController]
    Sec --> OrdC[OrderController]
    AuthC --> AuthS[AuthService]
    ProdC --> ProdS[ProductService]
    CartC --> CartS[CartService]
    OrdC --> OrdS[OrderService]
    AuthS & ProdS & CartS & OrdS --> JPA[(Spring Data JPA / PostgreSQL 16)]
```

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 3.4, Spring Web, Spring Security 6, Spring Data JPA |
| Auth | JJWT 0.12 (HMAC-SHA256 JWT), BCrypt |
| Database | PostgreSQL 16 (production / Testcontainers), H2 PostgreSQL mode (local default) |
| API Docs | Springdoc OpenAPI 3 / Swagger UI |
| Testing | JUnit 5, MockMvc, AssertJ, Testcontainers (PostgreSQL) |
| Formatting & CI | Spotless (Google Java Format), Maven Wrapper (`mvnw`), GitHub Actions |

## Quick Start

### Local (Zero External Dependencies)

```bash
git clone https://github.com/getSafiq/java-spring-ecommerce-api.git
cd java-spring-ecommerce-api
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080` with an in-memory H2 database in PostgreSQL mode. Open Swagger UI at `http://localhost:8080/swagger-ui.html`.

### Docker Compose (API + PostgreSQL 16)

```bash
docker compose up --build
```

## Usage Examples / API Reference

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/register` | Public | Register a new customer or admin |
| `POST` | `/api/v1/auth/login` | Public | Authenticate and receive a JWT |
| `GET` | `/api/v1/products?category=&q=&page=0&size=20` | Public | Search active products |
| `GET` | `/api/v1/products/{id}` | Public | Get product details |
| `POST` | `/api/v1/products` | `ADMIN` | Create a product |
| `PUT` | `/api/v1/products/{id}` | `ADMIN` | Update a product |
| `DELETE` | `/api/v1/products/{id}` | `ADMIN` | Soft-deactivate a product |
| `GET` | `/api/v1/cart` | Authenticated | Get current user's cart |
| `POST` | `/api/v1/cart/items` | Authenticated | Add item to cart |
| `PUT` | `/api/v1/cart/items/{productId}` | Authenticated | Update cart item quantity |
| `DELETE` | `/api/v1/cart/items/{productId}` | Authenticated | Remove item from cart |
| `POST` | `/api/v1/orders/checkout` | Authenticated | Checkout cart into an order |
| `GET` | `/api/v1/orders` | Authenticated | List current user's orders |
| `POST` | `/api/v1/orders/{id}/cancel` | Owner / `ADMIN` | Cancel order and restore stock |
| `PATCH` | `/api/v1/orders/{id}/status` | `ADMIN` | Update order status |

### Sample `curl` Workflow

```bash
# 1. Register an admin and capture the JWT
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","fullName":"Store Admin","password":"ChangeMe123!","role":"ADMIN"}' \
  | jq -r .accessToken)

# 2. Create a product
curl -s -X POST http://localhost:8080/api/v1/products \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"sku":"KB-MECH-01","name":"Mechanical Keyboard","description":"Tactile switches","category":"Peripherals","price":129.99,"stockQuantity":20}'

# 3. Search products publicly
curl -s "http://localhost:8080/api/v1/products?category=Peripherals"
```

## Configuration

| Environment Variable | Default | Description |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | HTTP server port |
| `DB_URL` | `jdbc:h2:mem:ecommerce;MODE=PostgreSQL;DB_CLOSE_DELAY=-1` | JDBC connection URL |
| `DB_USERNAME` | `sa` | Database username |
| `DB_PASSWORD` | *(empty)* | Database password |
| `DB_DRIVER` | `org.h2.Driver` | JDBC driver class (`org.postgresql.Driver` for Postgres) |
| `JPA_DDL_AUTO` | `update` | Hibernate DDL strategy |
| `JWT_SECRET` | *(dev Base64 default)* | Base64-encoded 256-bit HMAC secret (override in production!) |
| `JWT_EXPIRATION_MS` | `86400000` | JWT lifetime in milliseconds (24h) |
| `LOG_LEVEL` | `INFO` | Root log level |

## Testing

```bash
# Check code formatting and run all unit & integration tests
./mvnw spotless:check test
```

- `JwtServiceTest`: Unit tests for token issuance, claims parsing, and validation.
- `EcommerceApiIntegrationTest`: End-to-end MockMvc tests covering registration, RBAC, catalog search, cart operations, transactional checkout, stock decrement, cancellation, stock restoration, and insufficient-stock errors.
- `PostgresTestcontainersIntegrationTest`: Runs automatically against a real `postgres:16-alpine` container when Docker is available (including in GitHub Actions CI).

## Project Structure

```text
src/
├── main/java/com/safiq/ecommerce/
│   ├── config/        # SecurityConfig, OpenApiConfig, JwtProperties
│   ├── domain/        # JPA entities: User, Product, Cart, CartItem, Order, OrderItem
│   ├── repository/    # Spring Data JPA repositories
│   ├── security/      # JwtService, JwtAuthenticationFilter, CustomUserDetailsService
│   ├── service/       # AuthService, ProductService, CartService, OrderService
│   └── web/           # REST controllers, RFC 7807 GlobalExceptionHandler, DTO records
└── test/java/com/safiq/ecommerce/
    ├── security/      # JWT unit tests
    ├── web/           # Full MockMvc integration tests
    └── PostgresTestcontainersIntegrationTest.java
```

## Roadmap

- [ ] Flyway database migrations for versioned PostgreSQL schemas
- [ ] Coupon / discount code support during checkout
- [ ] Stripe / webhook payment gateway adapter
- [ ] Product price-range & sort filters on `GET /api/v1/products`

## Contributing

Contributions are warmly welcome! Whether you want to fix a bug, add a new filter, improve test coverage, or refine documentation, we'd love to see your PR.

1. Read our [Contributing Guide](CONTRIBUTING.md) and [Code of Conduct](CODE_OF_CONDUCT.md).
2. Check out open [`good first issue`](https://github.com/getSafiq/java-spring-ecommerce-api/labels/good%20first%20issue) tasks to get started quickly.
3. Fork the repo, create a branch, run `./mvnw spotless:check test`, and open a Pull Request.

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

## Author

**MD. Safiqul Islam Sumon**
- GitHub: [@getSafiq](https://github.com/getSafiq)
- LinkedIn: [linkedin.com/in/safiqul-islam-sumon](https://www.linkedin.com/in/safiqul-islam-sumon/)
