# Spring Boot Best Practices Audit — ShopEase

Auditor: code-reviewer
Date: 2026-04-02

---

## Controller Layer

---

### SP-C1 — Direct Repository Access in Controllers

**Severity**: HIGH (P1)
**Principle violated**: Layer separation — controllers should not query the database directly

**Finding 1**: `ProfileController.java:18-21`
```java
@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepo;
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
```
`ProfileController` injects three repositories and calls them directly at lines 27, 36, 39. There is no service layer for profile logic. Any business rule added to profile display (e.g., "only show orders from last 6 months") would require modifying a controller.

**Finding 2**: `HomeController.java:15-19`
```java
public class HomeController {

    private final ProductRepository productRepo;
    private final UserRepository userRepo;
    private final OrderRepository orderRepo;
    private final ProductService productService;
```
`HomeController` injects three repositories directly at lines 22-25. It mixes repository calls with a service call on the same controller — inconsistent and bypasses the service layer.

**Fix direction**: Extract a `ProfileService` that owns `GET /profile` logic. Extract homepage stat queries into `AdminService` or a new `HomeService`. Controllers should only receive DTOs from services.

---

### SP-C2 — Broad Exception Catch in Controller

**Severity**: MEDIUM (P2)
**Principle violated**: Specific exception handling

**Finding**: `SellerController.java:52, 59, 86`
```java
} catch (Exception e) {
    ...
    model.addAttribute("error", e.getMessage());
    return "seller/products";
}
```
Three separate `catch (Exception e)` blocks in `SellerController`. Catching the root `Exception` type hides any unexpected error (NullPointerException, database connection failure) behind a generic UI error message. The global `GlobalExceptionHandler` already handles these properly — the try/catch blocks in `SellerController` are redundant for MVC controllers and silence the handler.

---

### SP-C3 — No Method-Level `@PreAuthorize` on API Controllers

**Severity**: MEDIUM (P2)
**Principle violated**: Defense in depth; method security

**Finding**: `ProductApiController`, `OrderApiController`, and `AdminApiController` have no `@PreAuthorize` annotations. Authorization relies entirely on URL pattern matching in `SecurityConfig.java:42-53`.

URL-level security is coarse. If a new endpoint is added and the URL pattern doesn't match an existing rule, it defaults to `anyRequest().authenticated()` — which may be too permissive. Method-level security (`@PreAuthorize`) provides an explicit, discoverable, co-located guard.

Example gap: `PATCH /api/orders/{id}/status` at `OrderApiController.java:49` has no `@PreAuthorize` — any authenticated user can call it.

---

### SP-C4 — Mapping Logic in API Controller

**Severity**: LOW (P3)

**Finding**: `OrderApiController.java:57-73` — private `toResponse(Order order)` method. See REST audit V8 for detail.

---

## Service Layer

---

### SP-S1 — No Interface/Implementation Separation

**Severity**: LOW (P3)
**Principle violated**: Interface Segregation, testability

**Finding**: `OrderService`, `ProductService`, `UserService`, `AdminService` are all concrete classes (`@Service`) with no corresponding interface. The standard Spring Boot pattern is:
- `OrderService` interface defining the contract
- `OrderServiceImpl` implementing it

Without interfaces, mocking in tests requires Mockito's `@Mock` on concrete classes (which works but is a code smell) and tight coupling at compile-time. The test files in `src/test` use `@MockBean` — acceptable, but interface separation would improve long-term design.

---

### SP-S2 — Domain Boundary Violation in `ProductService`

**Severity**: HIGH (P1) — see AUDIT_DESIGN_FLAWS.md for full detail

**Finding**: `ProductService.java:143-156` — `getSellerOrders()` and `updateSellerOrderStatus()` manage `Order` entities from within the product service. Orders are not a product concern.

---

### SP-S3 — `AdminService.listUsers()` and `listAllOrders()` — Unbounded Queries

**Severity**: HIGH (P1)
**Principle violated**: Pagination on collections

**Finding 1**: `AdminService.java:33`
```java
public List<UserResponse> listUsers() {
    return userRepo.findAll().stream()...
```
`userRepo.findAll()` has no `Pageable`. As users grow, this loads every user row into memory.

**Finding 2**: `AdminService.java:48`
```java
public List<Order> listAllOrders() {
    return orderRepo.findAllByOrderByCreatedAtDesc();
}
```
Same problem — loads all orders. The `@EntityGraph` on that repository method (`OrderRepository.java:27`) makes it even more expensive as it joins buyers and items.

---

### SP-S4 — `PricingContext.member` Strategy Never Used

**Severity**: LOW (P3)

**Finding**: `PricingContext.java:34-37`
```java
public PricingStrategy resolve(User buyer) {
    // Extensible: check buyer tier, promo codes, etc.
    return standard;
}
```
`member` is injected via `@Qualifier("memberPricing")` but `resolve()` always returns `standard`. The `MemberPricingStrategy` bean exists but is never applied to any order. This is dead code.

---

## Repository Layer

---

### SP-R1 — String Literal in JPQL Enum Comparison

**Severity**: LOW (P3)

**Finding**: `UserRepository.java:19`
```java
@Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = 'SELLER'")
long countSellers();
```
`'SELLER'` is a string literal. If `Role.RoleName.SELLER` is ever renamed, this query silently returns 0 instead of failing at compile time. Should use `com.mini_markerplace.shopease.entity.Role.RoleName.SELLER` or a named parameter.

---

## Entity Layer

---

### SP-E1 — `FetchType.EAGER` on `User.roles`

**Severity**: MEDIUM (P2)
**Principle violated**: Performance; lazy loading default for collections

**Finding**: `User.java:37-41`
```java
@ManyToMany(fetch = FetchType.EAGER)
@JoinTable(name = "user_roles", ...)
private Set<Role> roles = new HashSet<>();
```
Every time a `User` is loaded — for authentication, profile lookup, order lookup, anything — it also issues a JOIN to load all roles. For a system with users having only 1-2 roles, the data volume is small but the principle is wrong. EAGER fetch on collections is considered an anti-pattern in JPA best practices. Should be `LAZY` with explicit `JOIN FETCH` where roles are needed (e.g., in `CustomUserDetailsService`).

---

### SP-E2 — No `@Version` for Optimistic Locking

**Severity**: MEDIUM (P2)
**Principle violated**: Concurrent write safety

**Finding**: No entity has a `@Version` field. `Product` (stock), `Order` (status), `User` (active flag) are all subject to concurrent writes without any optimistic locking. The stock race condition (`OrderService.java:65` + `StockUpdateListener.java:29`) is the worst consequence.

---

### SP-E3 — `CascadeType.ALL` with `orphanRemoval = true` on `Order.items`

**Severity**: LOW (P2)
**Principle violated**: Explicit cascade — avoid careless data loss

**Finding**: `Order.java:37`
```java
@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
private List<OrderItem> items = new ArrayList<>();
```
`CascadeType.ALL` includes `REMOVE`, meaning deleting an `Order` deletes all `OrderItem`s. `orphanRemoval = true` means removing an item from the list deletes it from the DB. For an e-commerce order, this is appropriate. However, the combination with no `@Version` on `Order` means two concurrent admin operations could produce unexpected cascade deletes.

---

## Exception Handling

---

### SP-EH1 — Non-Standard Error Response Format

**Severity**: LOW (P3)

**Finding**: `GlobalExceptionHandler.java:26-33`
```java
private ResponseEntity<Map<String, Object>> apiError(HttpStatus status, String message) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", status.value());
    body.put("error", status.getReasonPhrase());
    body.put("message", message);
    return ResponseEntity.status(status).body(body);
}
```
Custom `Map`-based response. Spring Boot 3.x includes native `ProblemDetail` (RFC 7807) support. RFC 7807 format adds `type` (URI) and `instance` (the request path), which helps API consumers distinguish error types programmatically.

**What's good**: The handler correctly differentiates API requests from MVC requests via `isApiRequest()` at line 22. The exception hierarchy (`ResourceNotFoundException`, `DuplicateResourceException`, `InsufficientStockException`, `AccessDeniedException`) is well-structured. The broad `Exception.class` catch at line 90 correctly masks internal details in the API response.

---

## Configuration

---

### SP-CF1 — `ddl-auto: update` Not Scoped to Dev Profile

**Severity**: HIGH (P1)

**Finding**: `application.yml:13`
```yaml
jpa:
  hibernate:
    ddl-auto: update
```
`ddl-auto: update` in a single global `application.yml` means this runs in every environment — including production. Hibernate's `update` mode will attempt to ALTER tables on startup. This can cause:
- Schema divergence between expected and actual state
- Silent data loss if a column is removed from the entity
- Startup failures in production when Hibernate cannot reconcile the schema

Production should use `validate` or `none`.

---

### SP-CF2 — No Profile Separation

**Severity**: MEDIUM (P2)

**Finding**: Single `application.yml` for all environments. No `application-dev.yml`, `application-prod.yml`, or `application-test.yml`.

Consequences:
- `thymeleaf.cache: false` applies in production (performance hit)
- `show-sql: false` — OK, but can't be toggled for dev without editing the main file
- No way to use different DB credentials, pool sizes, or logging levels per environment without external override

---

### SP-CF3 — No HikariCP Tuning

**Severity**: MEDIUM (P2)

**Finding**: No HikariCP configuration in `application.yml`. Defaults:
- `maximumPoolSize`: 10
- `minimumIdle`: 10
- `connectionTimeout`: 30,000ms
- `idleTimeout`: 600,000ms

For a production deployment with concurrent buyers, sellers, and admin operations, 10 connections may be insufficient. No pool metrics, no connection validation, no leak detection timeout.

---

### SP-CF4 — No Spring Actuator

**Severity**: LOW (P3)

**Finding**: `pom.xml` contains no `spring-boot-starter-actuator` dependency. Without Actuator, there is no `/actuator/health` endpoint for load balancer health checks, no `/actuator/metrics` for monitoring, and no `/actuator/info` for deployment metadata.

---

## Summary Table

| ID | Layer | Finding | Severity |
|----|-------|---------|----------|
| SP-C1 | Controller | Direct repository access in ProfileController + HomeController | HIGH |
| SP-C2 | Controller | Broad `catch (Exception)` in SellerController | MEDIUM |
| SP-C3 | Controller | No method-level `@PreAuthorize` on API controllers | MEDIUM |
| SP-S1 | Service | No interface/implementation separation | LOW |
| SP-S2 | Service | Domain boundary violation in ProductService | HIGH |
| SP-S3 | Service | Unbounded queries in AdminService | HIGH |
| SP-S4 | Service | Dead code: MemberPricingStrategy never applied | LOW |
| SP-R1 | Repository | String literal in JPQL enum comparison | LOW |
| SP-E1 | Entity | EAGER fetch on User.roles | MEDIUM |
| SP-E2 | Entity | No @Version (optimistic locking) | MEDIUM |
| SP-E3 | Entity | CascadeType.ALL + orphanRemoval on Order.items | LOW |
| SP-EH1 | Exception | Non-standard error response (not RFC 7807) | LOW |
| SP-CF1 | Config | ddl-auto: update not scoped to dev | HIGH |
| SP-CF2 | Config | No profile separation | MEDIUM |
| SP-CF3 | Config | No HikariCP tuning | MEDIUM |
| SP-CF4 | Config | No Spring Actuator | LOW |
