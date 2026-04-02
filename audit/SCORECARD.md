# Production Readiness Scorecard — ShopEase

Auditor: technical-director review
Date: 2026-04-02

---

## ⚠️ P0 SECURITY FLAGS — READ BEFORE SCORES

**DO NOT DEPLOY** until these three are resolved:

| ID | Vulnerability | File:Line |
|----|--------------|-----------|
| SEC-P0-1 | User can register as ADMIN by posting `role=ADMIN` | `UserService.java:37`, `RegisterRequest.java:28` |
| SEC-P0-2 | IDOR: any authenticated user can read any order | `OrderController.java:49,70`, `OrderApiController.java:44` |
| SEC-P0-3 | TOCTOU race: stock check and decrement are non-atomic | `OrderService.java:65`, `StockUpdateListener.java:28` |

---

## Dimension Scores

### 1. REST Compliance — 6/10

| Sub-criterion | Score | Evidence |
|--------------|-------|---------|
| HTTP verb usage | 9/10 | GET/POST/PUT/PATCH/DELETE all used correctly |
| Status codes | 8/10 | 201 on create, 204 on delete, 404 on not found — correct |
| Resource URI design | 7/10 | Mostly noun-based; one verb ("toggle") in `/api/admin/users/{id}/toggle` |
| Statelessness | 6/10 | Session-based auth; not stateless by REST definition |
| Pagination on collections | 3/10 | Products paginated; orders and admin/users are not |
| API versioning | 0/10 | No version segment in any API path |
| RMM Level | Level 2 | No HATEOAS; correct verbs and status codes |

**Justification**: The API layer is well-structured for Level 2. The main gaps are missing versioning, missing pagination on two collection endpoints, and session-based auth (which violates the REST stateless constraint). The product API (`ProductApiController`) is the best example in the codebase — paginated, correct status codes, correct verbs.

---

### 2. Security — 3/10

| Sub-criterion | Score | Evidence |
|--------------|-------|---------|
| Authentication | 6/10 | BCrypt, Spring Security form login — correct |
| Authorization | 2/10 | URL-level guards OK; P0 role escalation; P0 IDOR; no method @PreAuthorize on APIs |
| Input validation | 7/10 | Bean Validation on DTOs; @Valid applied; role field not whitelisted |
| IDOR protection | 0/10 | Order endpoints have no ownership check |
| Sensitive data | 6/10 | Passwords hashed; no logs; seed credentials in code |
| Rate limiting | 0/10 | None |

**Justification**: BCrypt is correct. Spring Security filter chain is well-structured. But two P0 auth failures (privilege escalation + IDOR) and a data integrity race condition mean this system cannot be deployed as-is. A determined user with a browser console can become admin in one request and read every order in the database in seconds.

---

### 3. Spring Boot Practices — 5/10

| Sub-criterion | Score | Evidence |
|--------------|-------|---------|
| Layer separation | 4/10 | ProfileController and HomeController bypass service layer |
| Transaction management | 8/10 | @Transactional(readOnly=true) on reads, writable transactions on writes — correct |
| DTO pattern | 7/10 | Request/Response DTOs throughout; no entity exposure from API layer |
| Exception handling | 7/10 | GlobalExceptionHandler covers all exception types; not RFC 7807 |
| Configuration management | 4/10 | ddl-auto:update global; no profiles; no HikariCP tuning |
| Constructor injection | 9/10 | @RequiredArgsConstructor throughout — Lombok-assisted; no field injection |

**Justification**: The transaction management and DTO patterns are well-applied. The layer separation is broken in two MVC controllers. Configuration management is the weakest area — a single application.yml with no profile separation is not production-appropriate.

---

### 4. Scalability — 4/10

| Sub-criterion | Score | Evidence |
|--------------|-------|---------|
| DB query efficiency | 4/10 | Unbounded admin queries; missing indexes; N+1 risk in seller stats |
| Pagination support | 5/10 | Products paginated; orders not; admin lists not |
| Caching | 0/10 | No @Cacheable anywhere |
| Async processing | 3/10 | Event listeners exist but are synchronous |
| Stateless design | 5/10 | No server-side cart or session state; auth is session-based |
| Connection pool | 4/10 | Default HikariCP; no tuning |

**Justification**: The event-driven architecture for stock updates and audit logging is a good foundation for async. The pricing strategy pattern is extensible. But the lack of caching and unbounded admin queries mean this would struggle under moderate load (1,000+ users, 10,000+ orders).

---

### 5. Maintainability — 6/10

| Sub-criterion | Score | Evidence |
|--------------|-------|---------|
| Code organization | 7/10 | Clear package structure; event and pricing sub-packages |
| Design patterns | 8/10 | Strategy, Observer, Facade, Repository — all present and correctly applied |
| Naming conventions | 8/10 | Consistent Java naming; DTO naming (Request/Response) clear |
| Test coverage | 5/10 | 18 test files with unit + integration; no IDOR test; no role escalation test |
| Domain boundary | 4/10 | ProductService owns Order entities — violation |
| Documentation | 6/10 | Javadoc on major methods; some classes undocumented |

**Justification**: The codebase is readable and well-organized. The design patterns are intentionally applied (not accidental). The domain boundary violation (`ProductService` managing orders) is the main structural problem. Test coverage exists for happy paths but misses the critical security scenarios.

---

## Overall Production Readiness — 3/10

**"Would I sign off on deploying this to production?"**

**No.**

The project demonstrates solid Spring Boot fundamentals — constructor injection, transaction management, DTO separation, Spring Security setup, and a well-structured event/strategy pattern. For a lab project, the core architecture is above average.

But three P0 findings are disqualifying for any production system:

1. **Role escalation**: A `curl` command registers the attacker as admin. The fix is 10 lines.
2. **IDOR**: A `for` loop from order ID 1 to N extracts every customer's order history. The fix is adding a parameter to one service method.
3. **Race condition**: Concurrent orders for the last stock unit create phantom inventory. The fix is one `@Lock` annotation and moving 8 lines of code.

All three fixes are small. None requires architectural redesign. The gap between "lab-acceptable" and "production-ready" here is about 2-3 focused days of engineering.

---

## Priority Fix List

### P0 — Deploy Blockers (Fix Before Any Production Use)

| # | Issue | File | Fix |
|---|-------|------|-----|
| P0-1 | User can self-assign ADMIN role | `RegisterRequest.java:28`, `UserService.java:37` | Replace String role with `AllowedRole` enum (BUYER/SELLER only) |
| P0-2 | IDOR on order endpoints | `OrderController.java:49,70`, `OrderApiController.java:44` | Add `requestingUsername` param to `getOrderById()`, throw 403 if mismatch |
| P0-3 | TOCTOU race in stock | `OrderService.java:65`, `StockUpdateListener.java:28` | Pessimistic lock on product row; move decrement into placeOrder() transaction |

---

### P1 — Fix This Sprint

| # | Issue | File | Fix |
|---|-------|------|-----|
| P1-1 | Any authenticated user can update any order status | `OrderApiController.java:49` | Add `@PreAuthorize("hasAnyRole('ADMIN','SELLER')")` + ownership check |
| P1-2 | Seller can update orders not containing their products | `ProductService.java:150` | Add seller ownership validation; move to OrderService |
| P1-3 | ProfileController + HomeController query repositories directly | `ProfileController.java:18`, `HomeController.java:14` | Extract ProfileService; move homepage stats to service |
| P1-4 | `GET /api/orders` returns unbounded List | `OrderApiController.java:37` | Add Pageable; return Page<OrderResponse> |
| P1-5 | `GET /api/admin/users` returns unbounded List | `AdminApiController.java:24` | Add Pageable; return Page<UserResponse> |
| P1-6 | `AdminService.listAllOrders()` unbounded with EntityGraph | `AdminService.java:47` | Add Pageable parameter |
| P1-7 | `ddl-auto: update` not scoped to dev | `application.yml:13` | Add dev/prod profiles; set `validate` in prod |
| P1-8 | Domain boundary: ProductService manages Orders | `ProductService.java:143-156` | Move getSellerOrders + updateSellerOrderStatus to OrderService |

---

### P2 — Fix Next Sprint

| # | Issue | File | Fix |
|---|-------|------|-----|
| P2-1 | No rate limiting on login/register/orders | `SecurityConfig.java` | Add Bucket4j dependency; configure per-IP rate limiter |
| P2-2 | Hardcoded seed credentials | `DataInitializer.java:40` | Read from environment variables |
| P2-3 | Weak password policy (min 6 chars) | `RegisterRequest.java:22` | Raise to min 8; add complexity rule |
| P2-4 | Missing database indexes | All entities | Add `@Table(indexes={...})` on FK and query columns |
| P2-5 | `FetchType.EAGER` on `User.roles` | `User.java:37` | Change to LAZY; add JOIN FETCH in CustomUserDetailsService |
| P2-6 | No `@Version` optimistic locking | All entities | Add `@Version Long version` to Product, Order |
| P2-7 | No profile separation | `application.yml` | Create `application-dev.yml` and `application-prod.yml` |
| P2-8 | `thymeleaf.cache: false` globally | `application.yml:17` | Move to dev profile only |
| P2-9 | CSRF disabled for all /api/** | `SecurityConfig.java:54` | Review; add explicit CORS config |
| P2-10 | N+1 risk in getSellerStats() | `ProductService.java:136` | Add JOIN FETCH in OrderItemRepository query |

---

### P3 — Tech Debt

| # | Issue | File | Fix |
|---|-------|------|-----|
| P3-1 | No API versioning | All API controllers | Add `/api/v1/` prefix |
| P3-2 | Sequential integer IDs | All entities | Consider UUID for public-facing IDs |
| P3-3 | No HATEOAS (Level 3) | All API controllers | Add spring-hateoas; add _links to responses |
| P3-4 | Non-RFC-7807 error format | `GlobalExceptionHandler.java:26` | Switch to `ProblemDetail` |
| P3-5 | No caching | `ProductService.java:111,116` | Add `@Cacheable` on getFeaturedProducts, getAllCategories |
| P3-6 | No Spring Actuator | `pom.xml` | Add actuator; secure endpoints |
| P3-7 | MemberPricingStrategy never applied | `PricingContext.java:34` | Implement buyer tier logic or remove dead code |
| P3-8 | No service interfaces | `OrderService.java` etc. | Add interface + Impl separation |
| P3-9 | No HikariCP tuning | `application.yml` | Configure max-pool-size, connection-timeout |
| P3-10 | No HTTPS enforcement | `SecurityConfig.java` | Add requiresChannel() + HSTS header |

---

## Score Summary

| Dimension | Score |
|-----------|-------|
| REST Compliance | 6/10 |
| Security | 3/10 |
| Spring Boot Practices | 5/10 |
| Scalability | 4/10 |
| Maintainability | 6/10 |
| **Production Readiness** | **3/10** |

**Verdict**: Solid foundation. Three targeted fixes unlock deployment. Fix P0s in one sprint, P1s in the next, and this becomes a deployable system.
