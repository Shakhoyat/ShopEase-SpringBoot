# REST Compliance Audit — ShopEase

Auditor: code-reviewer + architect
Date: 2026-04-02
Scope: All `/api/**` endpoints (12 total). MVC controllers are out of REST audit scope — they return Thymeleaf views.

---

## Richardson Maturity Model Score

| Controller | RMM Level | Justification |
|------------|-----------|---------------|
| `ProductApiController` | **Level 2** | Correct verbs (GET/POST/PUT/DELETE), correct status codes (200/201/204/404), resource-centric URIs. No HATEOAS. |
| `OrderApiController` | **Level 2** | Correct verbs, correct status codes. Missing pagination. No ownership guard on GET by ID. |
| `AdminApiController` | **Level 1.5** | Correct verbs, correct status codes. Verb "toggle" in URI. Missing pagination. |

**Overall Project RMM: Level 2**
The API correctly uses HTTP verbs and status codes. It falls short of Level 3 (HATEOAS) and has several Level 2 quality gaps.

---

## Violation Detail

---

### V1 — Missing Pagination on Collection Endpoints

**Severity**: HIGH (P1)
**REST Constraint violated**: Uniform Interface / Stateless

**Finding 1**: `GET /api/orders`
- File: `OrderApiController.java:37-40`
- Returns: `ResponseEntity<List<OrderResponse>>`
- Problem: Returns ALL orders for the authenticated user as an unbounded list. No `page`, `size`, or `sort` parameters. On a user with 1,000+ orders, this is an OOM risk and a slow response.

```java
// CURRENT — OrderApiController.java:37
@GetMapping
public ResponseEntity<List<OrderResponse>> getMyOrders(Principal principal) {
    List<OrderResponse> orders = orderService.getMyOrders(principal.getName())
            .stream().map(this::toResponse).collect(Collectors.toList());
    return ResponseEntity.ok(orders);
}
```

**Finding 2**: `GET /api/admin/users`
- File: `AdminApiController.java:24-26`
- Returns: `ResponseEntity<List<UserResponse>>`
- Problem: Loads every user in the database. No pagination.

```java
// CURRENT — AdminApiController.java:24
@GetMapping("/users")
public ResponseEntity<List<UserResponse>> listUsers() {
    return ResponseEntity.ok(adminService.listUsers());
}
```

**Fix direction**: Both endpoints need `Pageable` parameter and `Page<T>` return type, consistent with `ProductApiController` which already does this correctly.

---

### V2 — Verb in URI Path

**Severity**: LOW (P3)
**REST Constraint violated**: Uniform Interface — resource identification

**Finding**: `PATCH /api/admin/users/{id}/toggle`
- File: `AdminApiController.java:28`
- Problem: "toggle" is a verb, not a resource. REST URIs should be nouns. The action (enable/disable) should be expressed via the HTTP method and request body.

```java
// CURRENT — AdminApiController.java:28
@PatchMapping("/users/{id}/toggle")
public ResponseEntity<UserResponse> toggleUserStatus(@PathVariable Long id) {
```

**Correct form**: `PATCH /api/admin/users/{id}` with body `{"active": true/false}`.

Note: The MVC controller `AdminController` has the same issue at `/admin/users/{id}/toggle` (`AdminController.java:37`), but that is not a REST endpoint.

---

### V3 — Missing API Versioning

**Severity**: MEDIUM (P2)
**REST Constraint violated**: N/A — operational best practice

**Finding**: All 12 REST endpoints use `/api/*` without a version segment.
- `ProductApiController.java:22`: `@RequestMapping("/api/products")`
- `OrderApiController.java:22`: `@RequestMapping("/api/orders")`
- `AdminApiController.java:19`: `@RequestMapping("/api/admin")`

No version = any breaking change to the API requires coordinating all consumers simultaneously. The standard is `/api/v1/` in the path.

---

### V4 — Sequential Integer IDs (Guessable/Enumerable)

**Severity**: MEDIUM (P2)
**REST Constraint violated**: Relates to security, not REST per se — but REST resource identification best practice

**Finding**: All five entities use `@GeneratedValue(strategy = GenerationType.IDENTITY)` which produces sequential `Long` IDs (1, 2, 3...).
- `Order.java:20`, `Product.java:20`, `User.java:20`, `OrderItem.java:20`, `Role.java:20`

A user who sees their order at `/api/orders/5` can enumerate `/api/orders/4`, `/api/orders/3`, etc. Combined with the missing IDOR check (V5 below), this is exploitable right now. Without the IDOR vulnerability, sequential IDs are still an information leak.

**Fix direction**: Use `UUID` as the public-facing identifier, or generate a non-sequential opaque ID. The database PK can remain `Long` internally.

---

### V5 — Missing Ownership Validation (IDOR — REST Authorization Gap)

**Severity**: CRITICAL (P0)
**REST Constraint violated**: Does not violate REST per se, but violates authorization which is a prerequisite for a correct REST API

**Finding 1**: `GET /api/orders/{id}` — `OrderApiController.java:44-47`
```java
@GetMapping("/{id}")
public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
    Order order = orderService.getOrderById(id);   // no principal check
    return ResponseEntity.ok(toResponse(order));
}
```
Any authenticated user (including another buyer) can retrieve any order by ID.

**Finding 2**: `OrderService.getOrderById()` — `OrderService.java:113-117`
```java
@Transactional(readOnly = true)
public Order getOrderById(Long orderId) {
    return orderRepo.findByIdWithDetails(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
}
```
No principal parameter. No ownership verification at any layer.

---

### V6 — Unenforced Role on Order Status Update

**Severity**: HIGH (P1)
**REST Constraint violated**: Authorization enforcement

**Finding**: `PATCH /api/orders/{id}/status` — `OrderApiController.java:49-55`
```java
@PatchMapping("/{id}/status")
public ResponseEntity<OrderResponse> updateOrderStatus(
        @PathVariable Long id,
        @RequestParam Order.OrderStatus status) {
    Order updated = orderService.updateStatus(id, status);
    return ResponseEntity.ok(toResponse(updated));
}
```
Any authenticated user — including buyers — can call this endpoint and change the status of any order (including orders belonging to other users) to any value (PENDING, CONFIRMED, SHIPPED). No `@PreAuthorize`, no principal check, no ownership validation.

---

### V7 — No HATEOAS Links

**Severity**: LOW (P3)
**REST Constraint violated**: Hypermedia as the engine of application state (Level 3)

**Finding**: No response in any API controller contains `_links`, `rel`, or `href` fields. No `spring-hateoas` dependency in `pom.xml`.

Example gap: `POST /api/orders` returns an `OrderResponse` with no link to:
- `self: /api/orders/{id}`
- `status-update: PATCH /api/orders/{id}/status`
- `products: /api/products/{id}` for each item

This is P3 (tech debt), not a blocker. HATEOAS is rarely required for internal APIs.

---

### V8 — Mapping Logic in Controller (Design Smell)

**Severity**: LOW (P3)

**Finding**: `OrderApiController.java:57-73` contains a private `toResponse(Order order)` method that builds `OrderResponse` from the `Order` entity. This is DTO mapping logic — it belongs in the service layer or a dedicated mapper.

```java
// CURRENT — OrderApiController.java:57
private OrderResponse toResponse(Order order) {
    List<OrderResponse.OrderItemResponse> items = order.getItems().stream()
            .map(oi -> new OrderResponse.OrderItemResponse(
                    oi.getProduct().getId(), ...
```

`ProductService.java:158-169` correctly houses its own `toResponse()` method. The `OrderApiController` should delegate to `OrderService` which should return a DTO directly.

---

## Per-Endpoint Compliance Summary

| Method | Endpoint | RMM Level | Violations | Severity |
|--------|----------|-----------|------------|----------|
| GET | `/api/products` | 2 | None | — |
| GET | `/api/products/{id}` | 2 | V4 (sequential ID) | LOW |
| POST | `/api/products` | 2 | V3 (no versioning), V4 | MEDIUM |
| PUT | `/api/products/{id}` | 2 | V3, V4 | MEDIUM |
| DELETE | `/api/products/{id}` | 2 | V3, V4 | MEDIUM |
| POST | `/api/orders` | 2 | V3, V4 | MEDIUM |
| GET | `/api/orders` | 1.5 | **V1 (no pagination)**, V3, V4, V7 | **HIGH** |
| GET | `/api/orders/{id}` | 2 | **V5 (IDOR)**, V3, V4 | **CRITICAL** |
| PATCH | `/api/orders/{id}/status` | 2 | **V6 (no role guard)**, V3, V4 | **HIGH** |
| GET | `/api/admin/users` | 1.5 | **V1 (no pagination)**, V3 | **HIGH** |
| PATCH | `/api/admin/users/{id}/toggle` | 1.5 | V2 (verb in path), V3 | LOW |
| GET | `/api/admin/stats` | 2 | V3 | LOW |
