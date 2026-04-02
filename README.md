# ShopEase
> A multi-role e-commerce marketplace: buyers browse and order, sellers manage inventory, admins oversee the platform.

[![Java 17](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-brightgreen)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue)](https://www.postgresql.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

ShopEase is a Spring Boot monolith serving three roles (BUYER, SELLER, ADMIN) through both server-rendered Thymeleaf views and a versioned REST API (`/api/v1/**`). It handles product catalog management, order placement with atomic stock control, seller dashboards, and an admin panel — all in one deployment.

## Tech Stack

| Layer        | Technology                     | Version |
|--------------|--------------------------------|---------|
| Backend      | Spring Boot (MVC)              | 4.0.3   |
| Language     | Java                           | 17      |
| Database     | PostgreSQL                     | 15      |
| Auth         | Spring Security (session-based)| 6.x     |
| Templates    | Thymeleaf                      | 3.x     |
| Build        | Maven                          | 3.x     |
| Rate Limiting| Bucket4j                       | 8.10.1  |
| Monitoring   | Spring Actuator                | —       |
| Test DB      | H2 (in-memory)                 | —       |

## Architecture

```
HTTP Request
     ↓
Controller Layer    (@Controller / @RestController — routing only)
     ↓
Service Layer       (@Service — business logic, transactions, events)
     ↓
Repository Layer    (@Repository — JPA queries, locking)
     ↓
PostgreSQL
```

## Quick Start

**Prerequisites:** Java 17, Maven 3.x, PostgreSQL 15

```bash
# Clone
git clone https://github.com/Shakhoyat/ShopEase-SpringBoot
cd ShopEase-SpringBoot

# Configure database (edit application.yml or set env vars)
# DB_URL=jdbc:postgresql://localhost:5432/shopease
# DB_USER=postgres
# DB_PASS=postgres

# Create database
psql -U postgres -c "CREATE DATABASE shopease;"

# Run (uses dev profile by default)
./mvnw spring-boot:run

# App starts at http://localhost:8080
# Default admin account seeded by DataInitializer on first run
```

## API Reference

All REST endpoints are under `/api/v1/`. Authentication uses Spring Security sessions — login first via the web form at `/login`, then use the session cookie.

**Auth (Web)**
```
GET  /login              Login page
POST /register           Register new user (BUYER or SELLER)
POST /logout             Logout
```

**Products**
```
GET    /api/v1/products              List products (paginated + search)
       ?page=0&size=12&search=widget&category=Electronics
GET    /api/v1/products/{id}         Get single product
POST   /api/v1/products              Create product (SELLER only)
PUT    /api/v1/products/{id}         Update product (owner only)
DELETE /api/v1/products/{id}         Delete product (owner only)
```

**Orders**
```
POST   /api/v1/orders                Place order (BUYER only)
GET    /api/v1/orders                My orders, paginated
GET    /api/v1/orders/{id}           Get order (own orders only; ADMIN sees all)
PATCH  /api/v1/orders/{id}/status    Update status (ADMIN or SELLER)
       ?status=CONFIRMED|SHIPPED
```

**Admin**
```
GET    /api/v1/admin/users              List all users (paginated)
PATCH  /api/v1/admin/users/{id}/toggle  Toggle user active/inactive
GET    /api/v1/admin/stats              Dashboard stats (users, orders, revenue)
```

**Example flow:**
```bash
# Register
curl -X POST http://localhost:8080/register \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "username=alice&email=alice@example.com&password=pass1234&role=BUYER" \
  -c cookies.txt

# Place an order (session cookie from registration)
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{"items":[{"productId":1,"quantity":2}]}'

# Admin: get dashboard stats
curl http://localhost:8080/api/v1/admin/stats \
  -b admin-cookies.txt
```

## Project Structure

```
src/main/java/com/mini_markerplace/shopease/
├── config/         SecurityConfig, CacheConfig, RateLimitFilter
├── controller/     MVC controllers (Thymeleaf views)
│   └── api/        REST controllers (/api/v1/*)
├── dto/            Request/Response objects (validated inputs)
├── entity/         JPA entities (User, Product, Order, OrderItem, AuditLog)
├── event/          OrderPlacedEvent, AuditLogListener, StockUpdateListener
├── exception/      Custom exceptions + GlobalExceptionHandler (@ControllerAdvice)
├── repository/     JPA repositories (custom JPQL, locking hints)
└── service/        Business logic
    └── pricing/    PricingStrategy, StandardPricingStrategy, MemberPricingStrategy
```

## Design Patterns

- **Strategy** — `PricingStrategy` interface with `StandardPricingStrategy` (no discount) and `MemberPricingStrategy` (5% off). `PricingContext` resolves the correct one at order time. Adding a new pricing algorithm requires no changes to `OrderService`.
- **Observer** — `ApplicationEventPublisher` publishes `OrderPlacedEvent` after a successful order save. `AuditLogListener` and `StockUpdateListener` react independently. `OrderService` has no dependency on either listener.
- **Repository** — All data access isolated behind `JpaRepository` interfaces. `ProductRepository.findByIdWithLock()` uses `PESSIMISTIC_WRITE` to prevent TOCTOU race on stock.
- **Proxy (AOP)** — `@Transactional` and `@Cacheable` are Spring CGLIB proxies. `@Transactional(readOnly = true)` applied on all read methods; `@Cacheable("categories")` and `@Cacheable("featuredProducts")` on `ProductService`.
- **Chain of Responsibility** — Spring Security filter chain + `RateLimitFilter` (20 req/min per IP via Bucket4j on login, register, and order endpoints).

## Configuration Reference

Key environment variables (all have defaults for local dev):

```yaml
# application.yml defaults
DB_URL:               jdbc:postgresql://localhost:5432/shopease
DB_USER:              postgres
DB_PASS:              postgres
PORT:                 8080
HIKARI_MAX_POOL_SIZE: 10
```

For production, set `SPRING_PROFILES_ACTIVE=prod` and provide real values via environment variables. Never commit credentials.

## Testing

```bash
# Run all tests (uses H2 in-memory database)
./mvnw test

# Run a specific test class
./mvnw test -Dtest=OrderServiceTest

# Run integration tests only
./mvnw test -Dtest="*IntegrationTest"
```

Test coverage spans three levels: Mockito unit tests for services (`OrderServiceTest`, `ProductServiceTest`, `PricingStrategyTest`), `@WebMvcTest` slice tests for controllers, and `@SpringBootTest` + H2 integration tests for full end-to-end flows.

## Known Limitations

- **No email notifications** — order confirmation and status updates are not emailed to buyers.
- **In-process rate limiter** — `RateLimitFilter` stores token buckets in a `ConcurrentHashMap`. State is lost on restart and not shared across nodes; a Redis-backed Bucket4j configuration would be needed for multi-instance deployments.
- **Session auth only** — the REST API uses the same session-based auth as the web views. A stateless JWT setup would be more appropriate for an API consumed by external clients or mobile apps.

## License

MIT
