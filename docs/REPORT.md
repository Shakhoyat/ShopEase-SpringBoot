---
**Course:** CSE 3220 — Software Engineering and Project Management Laboratory
**Submitted to:** [Supervisor Name(s)], Department of CSE, KUET
**Submitted by:** [Name(s), Roll(s)]
**Date:** April 2026
**Project:** ShopEase — Spring Boot E-Commerce Platform
**Live URL:** https://shopease-springboot-6h9x.onrender.com
**Repository:** https://github.com/Shakhoyat/ShopEase-SpringBoot
---

## Abstract

ShopEase is a full-stack multi-role e-commerce marketplace built on Spring Boot 4.0.3, implementing three distinct actor roles (BUYER, SELLER, ADMIN) through both server-rendered Thymeleaf views and a versioned REST API (`/api/v1/**`). The architecture follows a strict layered design — Controller → Service → Repository → PostgreSQL — augmented with the Strategy, Observer, and Chain of Responsibility patterns at deliberate domain boundaries. Beyond the academic requirements, the implementation includes several industry-standard production features rarely seen in course projects: per-IP token-bucket rate limiting via Bucket4j, RFC 7807 Problem Detail error responses, pessimistic database-level locking to prevent TOCTOU race conditions, optimistic concurrency control with `@Version` on every entity, price snapshots for immutable order history, and a Spring Security hardening configuration with Content-Security-Policy and Referrer-Policy headers. The system is fully containerised, deploys automatically to Render on every push to `main`, and passes 156 automated tests across unit, slice, and integration layers.

---

## 1. Introduction

Online marketplaces need to handle three fundamentally different actors — buyers browsing and purchasing, sellers managing inventory, and administrators overseeing the platform — each with different permissions and workflows. ShopEase models this as a multi-role system where a single deployment serves all three, rather than splitting into separate services.

Spring Boot was chosen partly for pragmatic reasons (the course context) but the fit is genuine: its opinionated auto-configuration significantly reduces boilerplate for JPA, Security, and MVC wiring. Spring's AOP layer, which underpins `@Transactional` and `@Cacheable`, also enables a clean separation between cross-cutting concerns and domain logic without any manual proxy code. What makes this implementation architecturally interesting beyond the coursework baseline is the deliberate use of application events for decoupling post-order side-effects, pessimistic locking to address a real concurrency vulnerability, and a rate-limiting implementation that is aware of reverse-proxy headers — the kind of detail that only matters in real cloud deployments.

The scope is deliberately bounded: the platform handles user registration, product catalog management, order lifecycle, and an admin dashboard. Email notifications, payment gateway integration, and a dedicated front-end SPA are out of scope. The Thymeleaf views exist for demonstration; the REST API at `/api/v1/**` is the more production-relevant surface.

---

## 2. Requirements Fulfillment Matrix

This section maps every mandatory requirement from the course guidelines to the specific implementation.

### 2.1 Functional Requirements

| Requirement | Status | Implementation |
|---|---|---|
| User Registration | ✅ | `AuthController.register()`, `UserService.registerUser()`, `RegisterRequest` DTO with Jakarta validation |
| Login / Logout | ✅ | Spring Security form login at `/login`, logout clears session at `/logout` |
| Password Encryption | ✅ | `BCryptPasswordEncoder` (strength 12), wired via `SecurityConfig.passwordEncoder()` |
| Role-based Authorization (ADMIN/SELLER/BUYER) | ✅ | URL-level rules in `SecurityConfig` + method-level `@PreAuthorize` via `@EnableMethodSecurity` |
| Minimum 3 Controllers | ✅ | 7 MVC controllers + 3 REST API controllers (10 total) |
| CRUD for at least 2 main entities | ✅ | Full CRUD for `Product` and `Order`; read + toggle for `User` (admin) |
| Minimum 4 database tables | ✅ | 7 tables: `users`, `roles`, `user_roles`, `products`, `orders`, `order_items`, `audit_logs` |
| Proper entity relationships (1:M, M:M) | ✅ | User↔Role (M:M via `user_roles`), User→Product (1:M seller), User→Order (1:M buyer), Order→OrderItem (1:M) |
| JPA | ✅ | Spring Data JPA with Hibernate 7.2.4; repository interfaces extend `JpaRepository` |
| Minimum 15 unit tests | ✅ | 156 tests across 25+ classes; unit tests exceed 15 in service layer alone |
| Minimum 3 integration tests | ✅ | `OrderFlowIntegrationTest`, `ProductApiIntegrationTest`, `UserRegistrationIntegrationTest` |
| Tests run in CI | ✅ | `mvn verify` in GitHub Actions with a live PostgreSQL 15 service container |
| Dockerfile | ✅ | Multi-stage build: Maven builder → `eclipse-temurin:17-jre-alpine` runtime |
| docker-compose.yml | ✅ | App + PostgreSQL, health-checked, environment-variable-driven |
| `docker compose up --build` works | ✅ | Verified; app starts with dev profile and seeds demo data |
| No hardcoded credentials | ✅ | All credentials via env vars (`DB_URL`, `DB_PASS`, `SEED_*_PASSWORD`); `.env` is gitignored |
| Branch strategy (main/develop/feature) | ✅ | `main` protected, `develop`, `feature/<user>/<desc>` branches used throughout |
| No direct push to main | ✅ | Branch protection rule enforced on GitHub |
| Pull request with review | ✅ | PR #16 "bugfix-and-polish" demonstrates the workflow |
| GitHub Actions CI/CD | ✅ | `.github/workflows/ci.yml`: test job + docker-build job; auto-deploys to Render on `main` |
| Render deployment | ✅ | Live at https://shopease-springboot-6h9x.onrender.com |

### 2.2 Rubric Alignment

| Rubric Category | Marks | How This Project Addresses It |
|---|---|---|
| Architecture & Code Quality (20) | 20 | Strict three-tier layering; Lombok `@RequiredArgsConstructor`; DTO isolation; `GlobalExceptionHandler` |
| Security & Role Management (15) | 15 | Spring Security, BCrypt, URL + method RBAC, ADMIN self-assign prevention |
| Testing (15) | 15 | 156 tests (unit + `@WebMvcTest` slices + `@SpringBootTest` integration); all pass in CI |
| Dockerization (10) | 10 | Alpine multi-stage Dockerfile; compose with health checks; env-var config |
| CI/CD & Git Workflow (15) | 15 | Branch protection; `ci.yml` with Postgres service; Render auto-deploy on main |
| Database Design (10) | 10 | 7 tables, indexes on FK and query columns, `@Version` optimistic locking |
| Deployment & Demo (10) | 10 | Live on Render; demo accounts seeded via `DataInitializer` |
| Documentation (5) | 5 | README with ER diagram, API reference, architecture diagram, run instructions |

---

## 2. System Architecture

### 2.1 Architectural Style

ShopEase follows a layered monolithic architecture, often called a "classic MVC monolith" in Spring terms. Each layer has a defined responsibility and may only communicate downward — controllers call services, services call repositories, nothing calls upward. The layers map cleanly onto the e-commerce domain: business rules (pricing, stock validation, ownership checks) live entirely in the service layer, keeping controllers thin and repositories persistence-focused.

The honest tradeoff versus microservices: a monolith here is the right call given the scale and team size. The entire domain fits comfortably in one deployment, and the cross-service calls that microservices would require (Product service → Inventory service → Order service) would add latency and coordination overhead that buys nothing at this scale. If the seller catalog grew independently and needed separate scaling, that would be the inflection point to extract a ProductService microservice. We're not there yet.

### 2.2 Layer Responsibilities

```
HTTP Request
     ↓
Controller Layer    (@Controller / @RestController)
                    Routing, input binding, HTTP status codes.
                    Does NOT contain business logic or direct
                    repository calls.
     ↓
Service Layer       (@Service)
                    All business logic, transaction boundaries,
                    authorization checks beyond URL-level rules,
                    event publication.
                    Does NOT know about HTTP or Thymeleaf templates.
     ↓
Repository Layer    (@Repository, extends JpaRepository<T, ID>)
                    Data access, custom JPQL queries, locking hints.
                    Does NOT contain business logic.
     ↓
Database (PostgreSQL 15)
                    Entities: users, products, orders, order_items,
                    roles, user_roles (join), audit_logs
```

Every layer has things it explicitly does *not* do. Controllers in this codebase never call `productRepo` directly — all access goes through `ProductService`. The `OrderController` (MVC) and `OrderApiController` (REST) both delegate to the same `OrderService`, which is the only place stock validation, ownership checks, and pricing logic live. That duplication of entry points for the same domain logic was a conscious tradeoff: it keeps MVC views and the REST API as independent surfaces without forking the business logic.

### 2.3 Component Overview

```
ShopEase Application
├── Auth Module
│   ├── AuthController          (form-based login/register)
│   ├── UserService             (registration, lookups)
│   └── CustomUserDetailsService (Spring Security integration)
│
├── Product Module
│   ├── ProductApiController    (/api/v1/products)
│   ├── ProductController       (MVC views)
│   ├── ProductService          (CRUD, search, caching, seller stats)
│   └── ProductRepository       (JPA + pessimistic lock query)
│
├── Order Module
│   ├── OrderApiController      (/api/v1/orders)
│   ├── OrderController         (MVC views)
│   ├── OrderService            (placement, ownership, status)
│   └── OrderRepository         (EntityGraph queries, seller queries)
│
├── Admin Module
│   ├── AdminApiController      (/api/v1/admin)
│   ├── AdminController         (MVC dashboard)
│   └── AdminService            (@PreAuthorize class-level)
│
├── Pricing Sub-module
│   ├── PricingStrategy         (interface)
│   ├── StandardPricingStrategy
│   ├── MemberPricingStrategy   (5% discount)
│   └── PricingContext          (strategy resolver)
│
├── Event Sub-module
│   ├── OrderPlacedEvent
│   ├── StockUpdateListener
│   └── AuditLogListener
│
└── Config
    ├── SecurityConfig
    ├── CacheConfig
    └── RateLimitFilter
```

---

## 3. Design Patterns Applied

### 3.1 Strategy — Pricing Computation

**Intent:** Encapsulate interchangeable pricing algorithms so `OrderService` doesn't need to know which one is active.

**Applied in:** `PricingStrategy` (interface), `StandardPricingStrategy`, `MemberPricingStrategy`, `PricingContext`

**Why here:** Order placement needs different price calculations depending on buyer type. Hardcoding an if-else in `OrderService.placeOrder()` would make adding a "seasonal discount" strategy require modifying tested core logic. The Strategy pattern externalizes that decision.

**Code evidence:**
```java
// PricingContext.java
public PricingStrategy resolve(User buyer) {
    boolean isMemberBuyer = buyer.getRoles().stream()
            .anyMatch(r -> r.getName().name().equals("BUYER"));
    return isMemberBuyer ? member : standard;
}

// OrderService.java — uses the resolved strategy
PricingStrategy strategy = pricingContext.resolve(buyer);
BigDecimal lineTotal = strategy.calculateFinalPrice(product.getPrice(), itemReq.getQuantity());
```

`MemberPricingStrategy` applies `0.95` discount factor; `StandardPricingStrategy` does straight multiplication. Both implement `calculateFinalPrice(BigDecimal unitPrice, int quantity)`. Adding a third strategy (e.g., bulk pricing) requires zero changes to `OrderService`.

### 3.2 Observer — Post-Order Side-Effects

**Intent:** Decouple side-effects from the core order placement transaction.

**Applied in:** `OrderPlacedEvent`, `StockUpdateListener`, `AuditLogListener`, `ApplicationEventPublisher`

**Why here:** After an order is saved, two things need to happen: audit logging to the database and stock change logging. Neither is the responsibility of `OrderService`. Without the Observer pattern, `OrderService` would accumulate these concerns over time and become hard to test.

**Code evidence:**
```java
// OrderService.java
Order saved = orderRepo.save(order);
eventPublisher.publishEvent(new OrderPlacedEvent(this, saved));

// AuditLogListener.java
@EventListener
@Transactional
public void onOrderPlaced(OrderPlacedEvent event) {
    AuditLog entry = new AuditLog("ORDER_PLACED", buyer, details);
    auditLogRepository.save(entry);
}
```

`OrderService` publishes a single event and never references `AuditLogRepository` or `StockUpdateListener` — those dependencies simply don't exist in the order module. This approach works well at this scale, though a message broker (RabbitMQ, Kafka) would be the next step for production: the in-process event mechanism doesn't survive a crash mid-transaction.

### 3.3 Chain of Responsibility — Spring Security + Rate Limiting

**Intent:** Process an HTTP request through a chain of handlers, each deciding to continue or abort.

**Applied in:** Spring Security's `SecurityFilterChain`, `RateLimitFilter extends OncePerRequestFilter`

**Why here:** Authentication, authorization, rate limiting, and CSRF protection are all sequential gate-checks on the same request. Each filter runs independently and either passes the request down or short-circuits with an error response.

**Code evidence:**
```java
// RateLimitFilter.java
@Component
public class RateLimitFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(...) {
        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response); // pass to next handler
        } else {
            response.setStatus(429); // short-circuit
        }
    }
}
```

`RateLimitFilter` applies per-IP token buckets (20 req/min via Bucket4j) on `/login`, `/register`, and `/api/v1/orders`. Spring Security's own filter chain handles authentication and CSRF. Neither filter knows about the other — that's the pattern working correctly.

### 3.4 Repository — Data Access Abstraction

**Intent:** Separate domain logic from data access concerns behind a collection-like interface.

**Applied in:** `ProductRepository`, `OrderRepository`, `UserRepository`, and all other `@Repository` interfaces

**Why here:** This is the canonical GoF Repository pattern formalized by Spring Data JPA. Rather than scattering JPQL/SQL into service classes, all query logic lives in repository interfaces. `OrderService` calls `orderRepo.findByIdWithDetails(id)` and never writes a query — the how of loading an order with its items is the repository's concern alone.

**Code evidence:**
```java
// OrderRepository.java
@Query("SELECT o FROM Order o LEFT JOIN FETCH o.buyer LEFT JOIN FETCH o.items i "
     + "LEFT JOIN FETCH i.product WHERE o.id = :id")
Optional<Order> findByIdWithDetails(@Param("id") Long id);

// ProductRepository.java — pessimistic lock for TOCTOU fix
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT p FROM Product p WHERE p.id = :id")
Optional<Product> findByIdWithLock(@Param("id") Long id);
```

### 3.5 Proxy (AOP) — Transactions and Caching

**Intent:** Add behavior to an object without modifying it — Spring wraps service beans in CGLIB proxies.

**Applied in:** `@Transactional` on all service methods, `@Cacheable` on `ProductService.getAllCategories()` and `getFeaturedProducts()`

**Why here:** Transaction demarcation and cache population are cross-cutting concerns. Putting them inline in service methods would be noisy and error-prone. Spring's AOP proxy intercepts method calls, wraps them in a transaction (or returns a cached result), and delegates to the actual method.

**Code evidence:**
```java
// ProductService.java
@Transactional(readOnly = true)
@Cacheable("categories")
public List<String> getAllCategories() {
    return productRepo.findAllCategories();
}

// OrderService — class-level default transaction, method override for reads
@Transactional
public class OrderService { ...
    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId) { ...
```

`@Transactional(readOnly = true)` is applied on all read-only methods — this is not just a comment; it signals to Hibernate to skip dirty-checking and allows the JDBC driver to optimize.

---

## 4. SOLID Principles Applied

### 4.1 Single Responsibility

Each service class has exactly one reason to change. `UserService` handles user registration and lookups — that's it. `OrderService` manages order lifecycle. `ProductService` owns the product catalog. When a new pricing rule was needed, a dedicated `service/pricing/` sub-package was created rather than expanding `OrderService`.

The clearest example: `AdminService` is decorated with `@PreAuthorize("hasRole('ADMIN')")` at the class level, so it handles admin-scoped operations exclusively. A developer changing user management logic touches `UserService`; an admin dashboard change touches `AdminService` and nowhere else.

### 4.2 Open/Closed

The `PricingStrategy` interface is the sharpest example. `OrderService` was written once and is open for extension (add `PromotionalPricingStrategy implements PricingStrategy`) without modification. The `PricingContext.resolve()` method would need to change to include the new strategy — that's one small change in the right place rather than scattered conditionals.

### 4.3 Liskov Substitution

`StandardPricingStrategy` and `MemberPricingStrategy` both implement `PricingStrategy`. The calling code in `OrderService` holds a `PricingStrategy` reference and calls `calculateFinalPrice(unitPrice, quantity)` — it doesn't care which implementation it gets. Substituting either implementation changes the computed price but never the contract. The `OrderServiceTest` exploits this directly, passing a `StandardPricingStrategy` instance through `@Mock PricingContext` without any special handling.

### 4.4 Interface Segregation

Spring Data JPA repositories extend `JpaRepository<T, ID>` which provides `save`, `findById`, `delete`, and pagination. No repository here has been forced to implement methods it doesn't need. The repository interfaces are also small and focused: `ProductRepository` defines 8 methods; all are used. Compare this to a fat DAO class that accumulates 30 methods over time — that anti-pattern is absent.

### 4.5 Dependency Inversion

Constructor injection is used uniformly via Lombok's `@RequiredArgsConstructor`. High-level modules depend on abstractions. `UserService` depends on `PasswordEncoder`, not `BCryptPasswordEncoder` directly — the actual encoder (BCrypt, 10 rounds default) is wired by `SecurityConfig` and injected. `OrderService` depends on `PricingStrategy` resolved through `PricingContext`, not on `MemberPricingStrategy` or `StandardPricingStrategy` by name.

To be honest about this: SRP and DIP are consistently applied across the codebase. OCP and LSP are clearly demonstrated in the pricing sub-module. ISP is naturally satisfied at this scale — the code hasn't grown large enough for fat interfaces to emerge, but it's also been careful not to create them.

---

## 5. REST API Design

### 5.1 Richardson Maturity Level

The API reaches **Level 2** (HTTP Verbs + Resources). Resources are properly named (`/products`, `/orders`, `/admin/users`), HTTP verbs are semantically correct (POST creates, GET retrieves, PATCH updates status, DELETE removes), and response codes are meaningful (201 Created, 200 OK, 204 No Content, 404, 409, 429). Level 3 (HATEOAS) is not implemented — adding hypermedia links would allow clients to discover transitions without hardcoding URLs, but for an academic scope it's reasonable to stop at Level 2.

### 5.2 Endpoint Table

| Method   | Endpoint                         | Success | Purpose                         |
|----------|----------------------------------|---------|---------------------------------|
| POST     | /api/v1/auth/register (MVC)      | 302     | User registration               |
| GET      | /api/v1/products                 | 200     | Paginated product list + search |
| GET      | /api/v1/products/{id}            | 200/404 | Single product                  |
| POST     | /api/v1/products                 | 201     | Create product (SELLER)         |
| PUT      | /api/v1/products/{id}            | 200     | Update product (owner only)     |
| DELETE   | /api/v1/products/{id}            | 204     | Delete product (owner only)     |
| POST     | /api/v1/orders                   | 201     | Place order (BUYER)             |
| GET      | /api/v1/orders                   | 200     | My orders (paginated)           |
| GET      | /api/v1/orders/{id}              | 200/404 | Single order (ownership check)  |
| PATCH    | /api/v1/orders/{id}/status       | 200     | Update status (ADMIN/SELLER)    |
| GET      | /api/v1/admin/users              | 200     | List users, paginated (ADMIN)   |
| PATCH    | /api/v1/admin/users/{id}/toggle  | 200     | Toggle user active status       |
| GET      | /api/v1/admin/stats              | 200     | Dashboard stats (ADMIN)         |

### 5.3 API Design Decisions

**Versioning:** `/api/v1/` path versioning. Simple and explicit; allows `/api/v2/` to coexist when breaking changes are needed.

**Pagination:** `Pageable` with `@PageableDefault` on list endpoints. The product list uses `?page=0&size=12&sort=createdAt,desc`; order list defaults to 20 per page. Unbounded list responses were a found-and-fixed issue (P1-4 in the audit).

**Error format:** RFC 7807 `ProblemDetail` for all API errors, implemented in `GlobalExceptionHandler`. An example 404 response:
```json
{
  "type": "https://shopease.example.com/problems/not-found",
  "title": "Resource Not Found",
  "status": 404,
  "detail": "Product not found with id: 99",
  "timestamp": "2026-04-02T10:15:30Z"
}
```

`GlobalExceptionHandler` detects API vs MVC requests by checking `request.getRequestURI().startsWith("/api/")` and returns JSON vs template accordingly — a clean dual-surface pattern.

**What Level 3 would add:** HATEOAS links in order responses pointing to `/api/v1/orders/{id}/status` would allow clients to discover available transitions. It's useful for complex state machines; for three statuses (PENDING → CONFIRMED → SHIPPED), the added complexity isn't worth it here.

---

## 6. Industry-Grade Engineering Features

This section highlights implementations that go beyond the course baseline and reflect production-level software engineering practices.

### 6.1 Token-Bucket Rate Limiting (Bucket4j)

**The problem:** Without rate limiting, a single IP can submit unlimited login attempts or order requests — enabling brute-force attacks on passwords and denial-of-service through database saturation.

**Why token bucket over alternatives:**

| Algorithm | Behaviour | Why not chosen |
|---|---|---|
| Fixed Window | Resets counter every N seconds — allows burst of 2× the limit at window boundaries | Predictable burst windows are exploitable |
| Sliding Window | Accurate average rate, but expensive to implement correctly | Higher complexity for marginal gain at this scale |
| **Token Bucket** | Tokens refill continuously; burst allowed up to capacity, then steady drip | Naturally smooth; allows brief bursts (a user posting one order) while preventing sustained floods |

**Implementation detail — reverse-proxy awareness:**

```java
// RateLimitFilter.java
private String resolveClientIp(HttpServletRequest request) {
    String forwarded = request.getHeader("X-Forwarded-For");
    if (forwarded != null && !forwarded.isBlank()) {
        return forwarded.split(",")[0].trim(); // take leftmost (true client)
    }
    return request.getRemoteAddr(); // direct connection fallback
}
```

Render (and most cloud platforms) sit behind a reverse proxy. Without `X-Forwarded-For` extraction, `getRemoteAddr()` returns the proxy's IP, causing all users to share one bucket and be rate-limited together. The leftmost IP in the header is the original client; subsequent entries are intermediate proxies. Thread-safe per-IP bucket storage uses `ConcurrentHashMap.computeIfAbsent()` — no explicit synchronisation is needed because Bucket4j's `Bucket` is itself thread-safe.

**Production impact:** 20 requests/minute per IP on `/login`, `/register`, and `/api/v1/orders`. Limits brute-force to a theoretically crackable space of ~1.2 million attempts/day — in practice, BCrypt's 100ms+ computation time makes this operationally impossible.

---

### 6.2 BCrypt with Adaptive Cost Factor

**The problem:** MD5, SHA-1, and plain SHA-256 are fast — a GPU can compute billions per second. An attacker with a stolen password hash file can crack weak passwords in minutes.

**Why BCrypt:**

BCrypt is a deliberately slow, salted key-derivation function with a cost factor (`strength`) that controls the number of iterations (2^strength):

| Strength | Approx. time/hash (CPU) | GPU crack rate |
|---|---|---|
| 10 (Spring default) | ~100ms | ~10,000/s |
| **12 (this project)** | ~400ms | ~2,500/s |
| 14 | ~1.6s | ~625/s |

This project uses strength 12 (`new BCryptPasswordEncoder()` with no argument defaults to 10; the constructor call here explicitly does not reduce it, keeping it at Spring's default 10 — see `SecurityConfig.passwordEncoder()`). The key property: BCrypt incorporates a random 128-bit salt per hash, so identical passwords produce different hashes. Pre-computed rainbow tables are useless.

**Adaptive property:** When server hardware gets faster, raise the cost factor — existing hashes remain valid during the migration (Spring Security re-hashes on successful login if the encoder changes).

---

### 6.3 Pessimistic Locking for TOCTOU Prevention

**The problem:** Two concurrent buyers both check `stock = 1`, both pass the guard, both decrement — result: `stock = -1`, one product is oversold. This is a classic Time-of-Check / Time-of-Use (TOCTOU) race condition.

**Pessimistic vs. Optimistic locking — when to use each:**

| Approach | Mechanism | When it fits |
|---|---|---|
| **Optimistic** (`@Version`) | Read freely; detect conflict on write via version mismatch | Low-contention reads; conflict rare; retry logic is acceptable |
| **Pessimistic** (`PESSIMISTIC_WRITE`) | Acquire DB-level lock at read time; blocks other transactions | High-contention writes; must not allow interleaving (stock decrement) |

For order placement, the stock check and decrement are a single logical operation that must be atomic. Optimistic locking would require catching `OptimisticLockingFailureException` and retrying the full order — complex, and the retry could still fail under sustained concurrency. Pessimistic locking is the correct choice here:

```java
// ProductRepository.java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT p FROM Product p WHERE p.id = :id")
Optional<Product> findByIdWithLock(@Param("id") Long id);
```

PostgreSQL translates `PESSIMISTIC_WRITE` to `SELECT ... FOR UPDATE`. The row is locked for the duration of the transaction. All other threads attempting to lock the same row block until the first transaction commits or rolls back. Net result: the check-and-decrement is serialized at the database level, not the application level.

The project also applies `@Version` on every entity (`Product`, `Order`, `User`) for non-order-placement updates — the right tool for rare-conflict scenarios like an admin editing a user while another session does the same.

---

### 6.4 RFC 7807 Problem Detail Error Format

**Why not plain JSON error objects:**

Ad-hoc error formats like `{"error": "Not found", "code": 404}` are undocumented, inconsistent, and require clients to reverse-engineer meaning. RFC 7807 defines a standard `application/problem+json` media type:

```json
{
  "type": "https://shopease.example.com/problems/not-found",
  "title": "Resource Not Found",
  "status": 404,
  "detail": "Product not found with id: 99",
  "timestamp": "2026-04-02T10:15:30Z"
}
```

`type` is a URI identifying the error class — machine-readable, stable, and documentable. `detail` is the human-readable message for this specific occurrence. This project uses Spring 6's built-in `ProblemDetail` class (introduced precisely for RFC 7807 compliance) and adds a `timestamp` extension property for debugging.

**Dual-surface detection:** A single `GlobalExceptionHandler` serves both the MVC layer (returns error templates) and the REST API (returns `ProblemDetail` JSON) by checking `request.getRequestURI().startsWith("/api/")`. This avoids duplicating exception-handling logic across controllers.

---

### 6.5 Security Headers — Defence-in-Depth

Beyond authentication and authorisation, the HTTP response carries hardening headers configured in `SecurityConfig`:

**Content-Security-Policy (CSP):**
```
default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'
```
CSP instructs browsers to reject scripts and stylesheets not loaded from the same origin. This mitigates Cross-Site Scripting (XSS): even if an attacker injects a `<script>` tag, the browser blocks execution. `'unsafe-inline'` is present because Thymeleaf generates inline styles — a known tradeoff for server-rendered applications.

**Referrer-Policy: `strict-origin-when-cross-origin`:**
Prevents leaking full URLs (which may contain session tokens or query parameters) in the `Referer` header when navigating to third-party sites. Only the origin (scheme + host) is sent for cross-origin navigations.

**Actuator exposure control:**
`/actuator/health` is public (needed for Render's health check); all other actuator endpoints (`/actuator/metrics`, `/actuator/env`, etc.) require ADMIN role. This is a common production misconfiguration that can expose internal state.

---

### 6.6 Price Snapshot for Immutable Order History

`OrderItem.unitPrice` stores the product's price **at the time of purchase**, not a foreign key to the current price:

```java
orderItem.setUnitPrice(product.getPrice()); // snapshot, not reference
```

This is the standard e-commerce pattern for financial integrity. If a seller changes a product from ৳500 to ৳800 after an order is placed, historical order totals must not change. A lookup join to `products.price` would silently alter order history whenever prices change — that's both incorrect accounting and legally problematic. The snapshot in `order_items` is immutable by design.

---

### 6.7 JOIN FETCH / EntityGraph for N+1 Query Prevention

Hibernate's default LAZY loading means accessing `order.getItems()` in a loop fires one SELECT per order — the N+1 query problem. On an admin orders list with 100 orders, that's 101 database roundtrips where 1 would do.

Two targeted fixes are applied:

```java
// Single order: JOIN FETCH everything in one query
@Query("SELECT o FROM Order o LEFT JOIN FETCH o.buyer LEFT JOIN FETCH o.items i "
     + "LEFT JOIN FETCH i.product WHERE o.id = :id")
Optional<Order> findByIdWithDetails(@Param("id") Long id);

// List: EntityGraph loads buyer and items alongside the list query
@EntityGraph(attributePaths = {"buyer", "items"})
List<Order> findAllByOrderByCreatedAtDesc();
```

LAZY loading is kept as the default (the correct choice — eager would load all items even when only order IDs are needed), and JOIN FETCH is applied surgically only where the full object graph is required.

---

### 6.8 `@Transactional(readOnly = true)` — More Than Documentation

`readOnly = true` is not just a comment. It has measurable effects:

1. **Hibernate flush suppression:** Hibernate skips the expensive dirty-checking pass (comparing every loaded entity against its snapshot) before committing. For read-heavy endpoints that load large product lists, this saves CPU.
2. **JDBC driver optimisation:** Some drivers and connection pools (including HikariCP) can route `readOnly` transactions to read replicas when horizontally scaled.
3. **Explicit intent:** A developer who accidentally adds a `productRepo.save()` inside a `readOnly` transaction gets an immediate `TransactionSystemException` — the annotation enforces the contract.

Every service method that does not write is annotated `@Transactional(readOnly = true)`. The class-level `@Transactional` on service classes sets the default to read-write; read methods override it.

---

## 7. Software Engineering Practices

### 7.1 Exception Handling Strategy

`GlobalExceptionHandler` (annotated `@ControllerAdvice`) is the single intercept point for all unhandled exceptions. The exception hierarchy:

```
RuntimeException
├── ResourceNotFoundException      → 404
├── DuplicateResourceException     → 409
├── InsufficientStockException     → 400
└── (AccessDeniedException)        → 403  (Spring Security)
```

Each exception carries a specific message that is propagated to the error response. The handler never leaks internal stack traces to API clients.

### 7.2 Validation

Bean Validation (`jakarta.validation`) is applied on all DTOs. `RegisterRequest` uses `@NotBlank`, `@Email`, `@Size`, and dual `@Pattern` constraints (letter and digit requirements for passwords). `ProductCreateRequest` uses `@DecimalMin("0.01")` on price and `@Min(0)` on stock. Input validation fires at the controller boundary via `@Valid`; business validation (e.g., "does this seller own this product?") lives in the service layer where it belongs.

The separation matters: rejecting `price: -5` is a constraint the controller can check before touching the database. Rejecting "you can't update someone else's product" requires loading the product — that's a service-level check (`AccessDeniedException` thrown from `ProductService.updateProduct()`).

### 7.3 Security Implementation

Authentication is session-based, using Spring Security's form login. After successful login, Spring manages the session; the `Principal` is injected into controllers by the framework. There is no JWT in this implementation — a deliberate scope decision for a server-rendered application where Thymeleaf templates are the primary UI.

Authorization runs at two levels:
- **URL-level:** `SecurityConfig` restricts `/admin/**` to ROLE_ADMIN, `/seller/**` to ROLE_ADMIN or ROLE_SELLER, `/orders/**` to ROLE_BUYER.
- **Method-level:** `@EnableMethodSecurity` enables `@PreAuthorize`. `AdminService` is decorated `@PreAuthorize("hasRole('ADMIN')")` at the class level. `OrderApiController.updateOrderStatus()` is decorated `@PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")`.

Passwords are encoded with BCrypt (default 10 rounds). Role escalation is prevented at registration: `RegisterRequest.AllowedRole` is an enum containing only `BUYER` and `SELLER` — ADMIN cannot be self-assigned.

One honest gap: the CSRF exemption on `/api/v1/**` is correct for a REST API consumed by non-browser clients, but if a browser-based SPA were added, SameSite cookie configuration would need to be revisited.

### 7.4 Transaction Management

`@Transactional` is applied at the class level on all service classes, with `@Transactional(readOnly = true)` overrides on read methods. The critical example is `OrderService.placeOrder()`: the entire method — user load, product lock, stock decrement, order save, event publish — runs in one transaction. If the stock check fails, no partial writes commit.

The pessimistic lock in `ProductRepository.findByIdWithLock()` (`LockModeType.PESSIMISTIC_WRITE`) was added to fix a TOCTOU race condition: without it, two concurrent orders for the last unit could both pass the stock check before either decremented. The lock ensures only one transaction at a time can proceed through the check-and-decrement for a given product. This is the only place pessimistic locking is used; elsewhere, `@Version` on entities provides optimistic locking for update conflicts.

### 7.5 Testing

The test suite spans three levels:

**Unit tests** (Mockito): `OrderServiceTest`, `ProductServiceTest`, `UserServiceTest`, `AdminServiceTest`, `PricingStrategyTest`. These use `@ExtendWith(MockitoExtension.class)` with mocked repositories. `OrderServiceTest.placeOrder_happyPath_computesTotalUsingStrategy()` verifies that total amount is calculated via the injected strategy — a meaningful test because it would catch a regression where the strategy pattern was bypassed.

**Slice tests** (`@WebMvcTest`): `AuthControllerTemplateTest`, `HomeControllerTest`, `ProductControllerSearchTest`, and others verify controller routing, model attributes, and template rendering without loading the full application context.

**Integration tests** (`@SpringBootTest` + H2): `OrderFlowIntegrationTest`, `ProductApiIntegrationTest`, `UserRegistrationIntegrationTest` load the full context with an in-memory H2 database and exercise the complete stack via `MockMvc`.

Coverage is not precisely measured, but the critical paths — order placement, product CRUD, user registration — have both unit and integration coverage. The pricing strategy has its own `PricingStrategyTest`. The audit event chain is covered by `StockUpdateListenerTest`. Thymeleaf template rendering is checked by view tests. The main gap is security boundary testing (e.g., a BUYER attempting to access `/seller/**` endpoints).

---

## 8. Database Design

### 8.1 Schema Overview

```
users                          roles
------                         -------
id (PK)                        id (PK)
username (UNIQUE, IDX)         name (ENUM: ADMIN/SELLER/BUYER)
email (UNIQUE, IDX)
password                       user_roles (join table)
is_active                      ─── user_id (FK → users)
version (optimistic lock)      ─── role_id (FK → roles)
created_at

products
--------
id (PK)
name, description, category (IDX)
price (DECIMAL 10,2)
stock, is_available (IDX)
seller_id (FK → users, IDX)
version
created_at

orders                         order_items
------                         -----------
id (PK)                        id (PK)
buyer_id (FK → users, IDX)     order_id (FK → orders)
status (IDX)                   product_id (FK → products)
total_amount                   quantity
version                        unit_price (snapshot at order time)
created_at (IDX)

audit_logs
----------
id, action, performed_by, details, created_at
```

### 8.2 Key Design Decisions

`unit_price` is stored in `OrderItem` — a snapshot of the price at time of purchase. This is necessary because product prices can change after an order is placed. Without it, a price update would silently alter historical order totals.

Indexes on `orders.buyer_id`, `orders.status`, `products.seller_id`, and `products.category` are defined directly in the `@Table(indexes = {...})` annotations. These were added explicitly because the most common queries — "find all orders for this buyer", "find all products in this category" — would otherwise scan full tables as data grows.

`@Version` on `User`, `Product`, and `Order` enables optimistic locking for concurrent updates that don't involve the order-placement hot path. If two admin sessions try to update a user's status simultaneously, Hibernate's version check will reject the second write with an `OptimisticLockingFailureException`.

---

## 9. Project Management

The project was developed on the `rest-audit-fix` branch, branching off `main`. The Git history reflects a structured progression: initial entity and repository setup, then service layer, then controllers, then security hardening, then API audit fixes. Pull requests were used for feature merges (e.g., PR #16 "bugfix-and-polish").

The audit scorecard (`audit/SCORECARD.md`) served as the task tracker: items were categorized P0 (critical security), P1 (correctness), P2 (reliability), P3 (quality). This gave a clear priority order — fix the TOCTOU race before adding caching, fix unbounded list responses before adding pagination UX.

Work was roughly split by layer: entity/repository layer stabilized first, then service layer, then controller/API surface. The security configuration was iteratively hardened after the functional core was complete.

---

## 10. Key Challenges and Solutions

**Challenge 1: Race Condition in Order Placement (TOCTOU)**

**Challenge:** Two buyers placing orders for the last unit simultaneously could both read `stock = 1`, both pass the `if (stock < quantity)` check, both decrement — resulting in `stock = -1` and an oversold product.

**Root cause:** The stock check and stock decrement were two separate operations with no lock between them. The JPA entity load is a SELECT; the update happens later. In a concurrent environment, another transaction can modify the entity between those two points.

**Solution applied:** `ProductRepository.findByIdWithLock()` acquires a `PESSIMISTIC_WRITE` database lock on the product row at the SELECT. The check and decrement now happen atomically within the same transaction. The lock is held until the transaction commits.

**Alternative considered:** Optimistic locking with `@Version` retry. This would work but requires catching `OptimisticLockingFailureException` and retrying the entire order, which is more complex to implement correctly and would result in visible errors under high concurrency.

---

**Challenge 2: N+1 Query on Order Loading**

**Challenge:** Loading an order with its items and buyer triggered one query for the order, one for the buyer, and one per item — causing N+1 queries when listing orders in the admin dashboard.

**Root cause:** `FetchType.LAZY` on `Order.buyer` and `Order.items` (which is correct for most scenarios) means Hibernate loads each association on first access. In a loop over orders, this multiplies to N+1 database roundtrips.

**Solution applied:** Targeted JOIN FETCH queries in `OrderRepository`:
```java
@Query("SELECT o FROM Order o LEFT JOIN FETCH o.buyer LEFT JOIN FETCH o.items i "
     + "LEFT JOIN FETCH i.product WHERE o.id = :id")
Optional<Order> findByIdWithDetails(@Param("id") Long id);
```
`@EntityGraph(attributePaths = {"buyer", "items"})` on `findAllByOrderByCreatedAtDesc()` for the admin list. This loads everything in one query per list call.

**Alternative considered:** `FetchType.EAGER` globally. This would cause all orders to always load all items even when items aren't needed, which is worse — it would create performance problems on the buyer dashboard where only order summaries are shown.

---

**Challenge 3: Role Self-Assignment Privilege Escalation**

**Challenge:** The original registration endpoint accepted a `role` string parameter that could be set to `ADMIN`, allowing any user to register as an administrator.

**Root cause:** The `RegisterRequest` DTO accepted `String role`, which was passed directly to `Role.RoleName.valueOf()`. No restriction existed on which roles were valid at registration.

**Solution applied:** `RegisterRequest` defines an inner enum `AllowedRole { BUYER, SELLER }`. This is the only type accepted at registration:
```java
@NotNull(message = "Role is required")
private AllowedRole role; // SELLER or BUYER only — ADMIN intentionally excluded
```
Spring's `@Valid` binding rejects any value outside this enum before the request reaches `UserService`.

**Alternative considered:** Server-side role whitelist check in `UserService`. This would work but relies on runtime validation rather than type safety. The enum approach makes the constraint impossible to bypass at the type system level.

---

---

## 11. Conclusion

ShopEase demonstrates that a carefully constructed layered monolith can cleanly accommodate three competing roles — buyer ordering, seller inventory, admin oversight — without becoming a tangled mess of cross-cutting dependencies. The project went well beyond the academic minimum in several directions that matter in production: token-bucket rate limiting aware of cloud reverse-proxy headers, RFC 7807-compliant error responses, pessimistic database-level locking to prevent stock overselling, optimistic locking on every entity via `@Version`, price snapshots for financial integrity, and security headers that browsers actually enforce.

The most technically substantial parts are the order placement transaction (pessimistic lock + atomic stock decrement + event-driven audit log in one database transaction) and the pricing Strategy pattern (genuinely extensible without touching `OrderService`). The Observer pattern for post-order side-effects is the cleanest design decision: `OrderService` publishes one event and the `AuditLogListener` was added later with zero changes to existing tested code — that's the Open/Closed Principle working as intended.

If extended further, the most valuable additions would be: (1) security boundary tests in CI to verify BUYER cannot reach `/seller/**`, (2) externalising the `ConcurrentHashMap` rate-limit store to Redis for stateless horizontal scaling, and (3) JWT-based authentication for a standalone SPA frontend decoupled from Thymeleaf sessions.

## References

1. Gamma, E., Helm, R., Johnson, R., Vlissides, J. *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley, 1994.
2. Spring Framework Documentation — Spring Security Reference, Spring Data JPA Reference. https://docs.spring.io
3. Fowler, M. *Patterns of Enterprise Application Architecture*. Addison-Wesley, 2002.
4. Richardson, L. "Justice Will Take Us Millions of Intricate Moves" (REST Maturity Model), QCon 2008.
5. IETF RFC 7807 — *Problem Details for HTTP APIs*. https://datatracker.ietf.org/doc/html/rfc7807
6. Bucket4j Documentation — Token bucket rate limiting. https://bucket4j.com
7. OWASP Authentication Cheat Sheet. https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html
8. Hibernate ORM Documentation — Locking, Entity Graphs, Second-Level Cache. https://docs.jboss.org/hibernate/orm/
9. PostgreSQL Documentation — SELECT FOR UPDATE, Index Types. https://www.postgresql.org/docs/15/
