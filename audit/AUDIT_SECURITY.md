# Security Vulnerability Audit — ShopEase

Auditor: security-reviewer
Date: 2026-04-02
Method: Static code analysis against actual source files. Every finding cites exact file and line.

---

## ⚠️ P0 FINDINGS — DEPLOY BLOCKERS

These must be fixed before any production deployment.

---

### SEC-P0-1 — Privilege Escalation via Self-Assigned Admin Role

**Category**: Broken Access Control (OWASP A01)
**Severity**: CRITICAL (P0)
**Attack vector**: Remote, unauthenticated

**Vulnerability**: The registration form accepts a `role` field from user input. A user can register as ADMIN by submitting `role=ADMIN`.

**Evidence**:

`RegisterRequest.java:28`
```java
@NotBlank(message = "Role is required")
private String role; // SELLER or BUYER
```
The field accepts any non-blank string. There is no whitelist constraint (`@Pattern`, enum validation, or fixed-value check).

`UserService.java:37-44`
```java
Role.RoleName roleName;
try {
    roleName = Role.RoleName.valueOf(request.getRole().toUpperCase());
} catch (IllegalArgumentException e) {
    throw new IllegalArgumentException("Invalid role: " + request.getRole());
}
```
`Role.RoleName.valueOf("ADMIN")` succeeds. The code then fetches the ADMIN role from the database and assigns it.

**Attack reproduction**:
```bash
# POST /register with role=ADMIN
curl -X POST http://localhost:8080/register \
  -d "username=attacker&email=a@a.com&password=password1&role=ADMIN"
```
Result: attacker is registered with ADMIN role. They can now access `/admin/**`, `/api/admin/**`, and any method protected by `hasRole('ADMIN')`.

**Impact**: Full admin access to all users, all orders, all products. `toggleUserStatus`, `updateOrderStatus`, `getDashboardStats`, `listUsers` — all accessible.

**Fix direction**: Replace the free-text `role` field with a controlled enum. Exclude ADMIN from self-registration entirely. Only ADMIN can assign ADMIN role (via admin panel, not registration).

```java
// RegisterRequest.java — fix
@NotNull
private AllowedRole role;  // enum with only BUYER and SELLER

public enum AllowedRole { BUYER, SELLER }
```

---

### SEC-P0-2 — IDOR: Any Authenticated User Can View Any Order

**Category**: Broken Access Control (OWASP A01)
**Severity**: CRITICAL (P0)
**Attack vector**: Remote, authenticated (any valid session)

**Vulnerability**: `GET /orders/{id}`, `GET /orders/{id}/confirm`, and `GET /api/orders/{id}` do not validate that the requesting user owns the order.

**Evidence 1**: `OrderController.java:49-53`
```java
@GetMapping("/orders/{id}/confirm")
public String orderConfirmation(@PathVariable Long id, Model model) {
    Order order = orderService.getOrderById(id);  // no principal check
    model.addAttribute("order", order);
    return "orders/confirm";
}
```

**Evidence 2**: `OrderController.java:70-73`
```java
@GetMapping("/orders/{id}")
public String orderDetail(@PathVariable Long id, Model model) {
    Order order = orderService.getOrderById(id);  // no principal check
    model.addAttribute("order", order);
    return "orders/detail";
}
```

**Evidence 3**: `OrderApiController.java:44-47`
```java
@GetMapping("/{id}")
public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
    Order order = orderService.getOrderById(id);  // no principal check
    return ResponseEntity.ok(toResponse(order));
}
```

**Evidence 4**: `OrderService.getOrderById()` at `OrderService.java:113-117`
```java
public Order getOrderById(Long orderId) {
    return orderRepo.findByIdWithDetails(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
}
```
No `buyerUsername` parameter. No ownership verification at any layer.

**Attack reproduction**: Buyer A places an order and gets order ID 5. Buyer B authenticates and requests `GET /orders/5`. Response: full order detail including Buyer A's username, items, and total.

Combined with sequential integer IDs (SEC-P1-4), the attacker can enumerate all orders: `/orders/1`, `/orders/2`, ...

**Fix direction**:
```java
// OrderService — add ownership check
@Transactional(readOnly = true)
public Order getOrderById(Long orderId, String requestingUsername) {
    Order order = orderRepo.findByIdWithDetails(orderId)
        .orElseThrow(() -> new ResourceNotFoundException(...));
    if (!order.getBuyer().getUsername().equals(requestingUsername)) {
        throw new AccessDeniedException("You do not own this order.");
    }
    return order;
}
```

---

### SEC-P0-3 — TOCTOU Race Condition: Stock Over-Selling

**Category**: Improper Synchronization
**Severity**: CRITICAL (P0) — Data integrity, financial fraud potential

**Vulnerability**: Stock validation and stock decrement are non-atomic. See AUDIT_DESIGN_FLAWS.md DF-D1 for full detail.

**Attack reproduction**: Two concurrent requests for the last item in stock will both succeed, creating two orders for one unit. A malicious seller could list 1 unit and collect payment for 2 orders, then claim stock error.

**Fix direction**: Pessimistic lock on product row during order placement:
```java
// ProductRepository — add:
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT p FROM Product p WHERE p.id = :id")
Optional<Product> findByIdForUpdate(@Param("id") Long id);
```
Then move stock decrement into `OrderService.placeOrder()` using this locked query, eliminating the event-listener separation for stock.

---

## P1 FINDINGS — Fix This Sprint

---

### SEC-P1-1 — No Rate Limiting on Authentication or Order Placement

**Category**: Unrestricted Resource Consumption (OWASP A05)
**Severity**: HIGH (P1)

**Finding**: No rate limiting configuration exists anywhere in the codebase.
- `SecurityConfig.java` — no `RateLimiterFilter`, no `Bucket4j` configuration
- `pom.xml` — no `bucket4j-spring-boot-starter` or similar dependency

**Attack surfaces**:
1. `POST /login` — unlimited password attempts (brute force / credential stuffing)
2. `POST /register` — unlimited account creation (account farming)
3. `POST /api/orders` — unlimited order placement (inventory exhaustion)
4. `POST /api/orders` — unlimited order placement per user per second (race condition amplification)

---

### SEC-P1-2 — Any Authenticated User Can Update Any Order Status

**Category**: Broken Access Control (OWASP A01)
**Severity**: HIGH (P1)

**Finding**: `OrderApiController.java:49-55` — `PATCH /api/orders/{id}/status` has no `@PreAuthorize` and no principal check. See AUDIT_DESIGN_FLAWS.md DF-A4 for code.

**Attack**: Buyer places order, then calls `PATCH /api/orders/{id}/status?status=SHIPPED` to mark their own order as shipped without seller action.

---

### SEC-P1-3 — Seller Can Update Any Order's Status (Not Just Their Own)

**Category**: Broken Access Control
**Severity**: HIGH (P1)

**Finding**: `ProductService.updateSellerOrderStatus()` at `ProductService.java:150-156` has no check that the order contains the seller's products. See AUDIT_DESIGN_FLAWS.md DF-API3.

---

### SEC-P1-4 — `ddl-auto: update` in Production Config

**Category**: Security Misconfiguration (OWASP A05)
**Severity**: HIGH (P1)

**Finding**: `application.yml:13` — `ddl-auto: update` applies to all environments. On a real production database, Hibernate can issue unreviewed `ALTER TABLE` statements at startup, potentially corrupting data or the schema. Should be `validate` or `none` in production.

---

## P2 FINDINGS — Fix Next Sprint

---

### SEC-P2-1 — Hardcoded Seed Credentials with Predictable Passwords

**Category**: Credentials in Code (OWASP A07)
**Severity**: MEDIUM (P2)

**Finding**: `DataInitializer.java:40-47`
```java
seedUser("admin", "admin@shopease.com", "admin123", Role.RoleName.ADMIN);
seedUser("techstore", "techstore@shopease.com", "seller123", Role.RoleName.SELLER);
seedUser("fashionhub", "fashionhub@shopease.com", "seller123", Role.RoleName.SELLER);
seedUser("buyer1", "buyer1@shopease.com", "buyer123", Role.RoleName.BUYER);
```
These credentials are hardcoded and committed to source control. Anyone with repo access knows the admin password. In a real deployment, these would need to be environment-variable-driven or removed entirely before production.

---

### SEC-P2-2 — Weak Password Policy

**Category**: Identification and Authentication Failures (OWASP A07)
**Severity**: MEDIUM (P2)

**Finding**: `RegisterRequest.java:22`
```java
@Size(min = 6, max = 100, message = "Password must be at least 6 characters")
private String password;
```
Minimum 6 characters. NIST SP 800-63B recommends 8 characters minimum. No complexity requirement (uppercase, digit, special char). No check against common passwords.

---

### SEC-P2-3 — CSRF Disabled Globally for All `/api/**`

**Category**: Security Misconfiguration
**Severity**: MEDIUM (P2) — Context-dependent

**Finding**: `SecurityConfig.java:54-56`
```java
.csrf(csrf -> csrf
        .ignoringRequestMatchers("/api/**"))
```
CSRF protection is disabled for all API paths. This is standard for stateless REST APIs (e.g., JWT-based), but ShopEase uses session-based authentication. A session cookie is set after `/login`, and that cookie is automatically sent by browsers on cross-origin requests. CSRF token exemption on API paths means a malicious website can make authenticated API calls on behalf of a logged-in user.

**Mitigation context**: The impact is reduced because:
- Most API endpoints require specific Content-Type: application/json (browser cross-origin fetch has CORS limitations)
- The CORS configuration is absent (default: no cross-origin allowed from browser)

But this should be explicitly addressed rather than accidentally mitigated.

---

### SEC-P2-4 — No CORS Configuration

**Category**: Security Misconfiguration
**Severity**: MEDIUM (P2)

**Finding**: `SecurityConfig.java` contains no CORS configuration. Spring Security's default behavior when no CORS config is provided depends on Spring MVC's defaults — which allow same-origin requests and block cross-origin by default. This happens to be safe, but it is implicit. An explicit restrictive CORS policy should be defined.

---

### SEC-P2-5 — No HTTPS Enforcement / HSTS

**Category**: Cryptographic Failures (OWASP A02)
**Severity**: MEDIUM (P2)

**Finding**: `SecurityConfig.java` has no `.requiresChannel()` redirect from HTTP to HTTPS, and no HSTS header (`Strict-Transport-Security`). The application will accept plain HTTP connections with no warning or redirect.

---

## P3 FINDINGS — Tech Debt

---

### SEC-P3-1 — `thymeleaf.cache: false` in All Environments

**Finding**: `application.yml:17` — `thymeleaf.cache: false`. Not a direct security issue, but template caching disabled globally means templates are read from disk on every request, which could leak filesystem metadata in error edge cases. More relevantly, this is a misconfiguration that reduces the security surface of the production deployment.

---

### SEC-P3-2 — No Logout Token Invalidation

**Finding**: Logout at `SecurityConfig.java:61` uses `.logoutSuccessUrl("/login?logout")` which invalidates the server-side session. This is correct for session-based auth. No gap here — noted for completeness as the spec asked about JWT token blacklisting. ShopEase does not use JWT, so this is N/A.

---

## Attack Vector Matrix

| Vector | Code Location | Present? | Severity |
|--------|--------------|----------|----------|
| Role escalation to ADMIN via registration | `UserService.java:37`, `RegisterRequest.java:28` | YES | P0 |
| IDOR on orders | `OrderController.java:49,70`, `OrderApiController.java:44` | YES | P0 |
| Inventory race condition | `OrderService.java:65`, `StockUpdateListener.java:28` | YES | P0 |
| Any user can update any order status | `OrderApiController.java:49` | YES | P1 |
| Seller updates orders not containing their products | `ProductService.java:150` | YES | P1 |
| Brute force login (no rate limiting) | `SecurityConfig.java` (absent) | YES | P1 |
| SQL injection via `@Query` | `ProductRepository.java:22-27` | NO — parameterized | — |
| JWT alg:none | N/A — no JWT used | N/A | — |
| H2 console exposure | No H2 in runtime config | NO | — |
| Stack trace in error response | `GlobalExceptionHandler.java:91-95` (masked) | NO | — |
| Password in logs | No logging of passwords found | NO | — |
| Hardcoded admin credentials | `DataInitializer.java:40` | YES (seed data) | P2 |
| Weak password policy | `RegisterRequest.java:22` | YES | P2 |
| CSRF on session API | `SecurityConfig.java:54` | YES | P2 |
| No HTTPS/HSTS | `SecurityConfig.java` (absent) | YES | P2 |
