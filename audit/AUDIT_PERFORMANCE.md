# Performance Audit — ShopEase

Auditor: performance-analyst + code-reviewer
Date: 2026-04-02

---

## Database Performance

---

### PERF-DB1 — Unbounded `SELECT *` in AdminService

**Severity**: HIGH (P1)

**Finding 1**: `AdminService.java:33-37`
```java
public List<UserResponse> listUsers() {
    return userRepo.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
}
```
`userRepo.findAll()` → `SELECT * FROM users`. With `User.roles` on `FetchType.EAGER` (`User.java:37`), every user also triggers a join to `user_roles` and `roles`. For N users, this is:
- 1 query for all users
- 1 query per user for roles (if not joined) — or a batch join

**Finding 2**: `AdminService.java:47-49`
```java
public List<Order> listAllOrders() {
    return orderRepo.findAllByOrderByCreatedAtDesc();
}
```
`OrderRepository.java:26-27` applies `@EntityGraph(attributePaths = {"buyer", "items"})`:
```java
@EntityGraph(attributePaths = {"buyer", "items"})
List<Order> findAllByOrderByCreatedAtDesc();
```
For 10,000 orders with 5 items each: 50,000 `OrderItem` rows + 10,000 `User` rows (buyers) loaded into memory in one request. The admin dashboard renders all of this.

**Fix direction**: Add `Pageable` to both methods. Default to 20-50 records per page.

---

### PERF-DB2 — `FetchType.EAGER` on `User.roles`

**Severity**: MEDIUM (P2)

**Finding**: `User.java:37-41`
```java
@ManyToMany(fetch = FetchType.EAGER)
@JoinTable(name = "user_roles", ...)
private Set<Role> roles = new HashSet<>();
```

Every `User` load issues an additional query (or JOIN) for roles:
- `CustomUserDetailsService.loadUserByUsername()` — needed, roles required for security
- `OrderService.placeOrder()` — loads buyer, roles loaded unnecessarily for order placement
- `ProductService.createProduct()` — loads seller, roles checked via stream, EAGER fetch required here
- `AdminService.listUsers()` — loads all users with all roles

The only place where EAGER loading is strictly necessary is `CustomUserDetailsService`. All other service operations load roles they don't need. With `FetchType.LAZY`, roles would only be loaded when accessed.

---

### PERF-DB3 — Missing Database Indexes

**Severity**: MEDIUM (P2)

**Finding**: No `@Table(indexes = {...})` annotation on any entity. JPA creates indexes for primary keys and `@Column(unique = true)` fields, but not for foreign keys or frequently queried non-unique columns.

Columns missing explicit indexes:

| Table | Column | Used in Query | Risk |
|-------|--------|--------------|------|
| `products` | `seller_id` (FK) | `findBySellerId`, `findBySellerUsername` | Full table scan on product list per seller |
| `products` | `category` | `searchProducts` (WHERE category = ?) | Full scan on category filter |
| `products` | `is_available` | `findByAvailableTrue`, `searchProducts` | Full scan on availability filter |
| `orders` | `buyer_id` (FK) | `findByBuyerId`, `findByBuyerIdWithItems...` | Full scan on buyer's order history |
| `order_items` | `order_id` (FK) | `findByOrderId` (via cascade) | Full scan per order's items |
| `order_items` | `product_id` (FK) | `findByProductSellerId` | Full scan on seller stats |

PostgreSQL creates B-tree indexes on FK columns automatically when constraints are declared via `@JoinColumn`, but Hibernate's DDL generation (`ddl-auto: update`) does not guarantee this. Explicit `@Index` ensures portability.

---

### PERF-DB4 — Count via Full Entity Load in `ProfileController`

**Severity**: MEDIUM (P2)

**Finding**: `ProfileController.java:36-39`
```java
model.addAttribute("orderCount", orderRepo.findByBuyerId(user.getId()).size());
model.addAttribute("productCount", productRepo.findBySellerId(user.getId()).size());
```

`findByBuyerId(Long buyerId)` returns `List<Order>` — all order objects hydrated. `findBySellerId(Long sellerId)` returns `List<Product>`. Then `.size()` discards all the data and returns a count.

`SELECT * FROM orders WHERE buyer_id = ?` when only `SELECT COUNT(*) FROM orders WHERE buyer_id = ?` is needed.

`ProductRepository` already has `countByAvailableTrue()` demonstrating the COUNT pattern. Neither repository has a `countByBuyerId()` or `countBySellerId()` method.

---

### PERF-DB5 — N+1 Risk in `ProductService.getSellerStats()`

**Severity**: MEDIUM (P2)

**Finding**: `ProductService.java:126-137`
```java
List<Product> products = productRepo.findBySellerId(seller.getId());
List<OrderItem> orderItems = orderItemRepo.findByProductSellerId(seller.getId());

long totalUnitsSold = orderItems.stream().mapToLong(OrderItem::getQuantity).sum();
BigDecimal totalRevenue = orderItems.stream()
        .map(oi -> oi.getUnitPrice().multiply(BigDecimal.valueOf(oi.getQuantity())))
        ...
long ordersReceived = orderItems.stream()
        .map(oi -> oi.getOrder().getId())   // ← accessing oi.getOrder()
        .distinct().count();
```

`oi.getOrder()` at line 136 accesses the `Order` relationship on each `OrderItem`. `OrderItem.order` is `FetchType.LAZY` (`OrderItem.java:19`). If `findByProductSellerId()` does not JOIN FETCH the order, accessing `.getOrder().getId()` on each item triggers a separate query per `OrderItem`.

If a seller has 500 sold items across 100 orders, this could trigger 500 lazy-load queries in one stats request.

**Fix direction**: Add JOIN FETCH to `OrderItemRepository.findByProductSellerId()`:
```java
@Query("SELECT oi FROM OrderItem oi JOIN FETCH oi.order WHERE oi.product.seller.id = :sellerId")
List<OrderItem> findByProductSellerId(@Param("sellerId") Long sellerId);
```

---

## API Performance

---

### PERF-API1 — No Response Caching

**Severity**: MEDIUM (P2)

**Finding**: No `@Cacheable` annotation anywhere in the codebase. No `spring-boot-starter-cache` dependency in `pom.xml`.

High-read-frequency methods that should be cached:

| Method | File:Line | Cache Key | Invalidation |
|--------|-----------|-----------|-------------|
| `ProductService.getAllCategories()` | `ProductService.java:111` | Fixed key — rarely changes | On product create/update |
| `ProductService.getFeaturedProducts()` | `ProductService.java:116` | Fixed key | On product create/delete |
| `AdminService.getDashboardStats()` | `AdminService.java:59` | Fixed key | On order/product/user change |

The homepage calls `getFeaturedProducts()` and `getAllCategories()` on every page load. Both execute DB queries that produce the same result for minutes or hours at a time.

---

### PERF-API2 — Thymeleaf Cache Disabled Globally

**Severity**: MEDIUM (P2)

**Finding**: `application.yml:17`
```yaml
thymeleaf:
  cache: false
```
`thymeleaf.cache: false` forces Thymeleaf to re-parse templates on every request. This is appropriate for development (hot reload) but catastrophic in production. For a site serving 100 requests/second, every request parses the same HTML templates from disk.

This should be `true` in production profiles, `false` only in dev.

---

### PERF-API3 — No Async Processing for Side Effects

**Severity**: LOW (P3)

**Finding**: `StockUpdateListener.java` and `AuditLogListener.java` are synchronous `@EventListener`s.

`OrderService.placeOrder()` publishes `OrderPlacedEvent` which synchronously triggers:
1. `StockUpdateListener.onOrderPlaced()` — writes to DB
2. `AuditLogListener.onOrderPlaced()` — writes to DB

Both run in the same thread as `placeOrder()`. The HTTP response for `POST /api/orders` or `POST /orders` is not returned until all three DB writes complete. For a user placing an order, auditing and stock updates block the response.

`@Async` on both listeners (with `@EnableAsync` configuration) would decouple them from the response path. A message broker (RabbitMQ, Kafka) would be the next level for production reliability.

---

### PERF-API4 — No ETag or HTTP Caching Headers

**Severity**: LOW (P3)

**Finding**: No endpoint in any controller sets `ETag`, `Last-Modified`, `Cache-Control`, or `Expires` headers. Every `GET /api/products`, `GET /api/products/{id}` response is treated as non-cacheable by proxies and browsers. Repeated requests for the same product page hit the database every time.

---

## Connection Pool

---

### PERF-CP1 — Default HikariCP Configuration

**Severity**: MEDIUM (P2)

**Finding**: `application.yml` contains no HikariCP configuration. Defaults:
- `spring.datasource.hikari.maximumPoolSize`: 10
- `spring.datasource.hikari.minimumIdle`: 10
- `spring.datasource.hikari.connectionTimeout`: 30,000ms (30s)
- `spring.datasource.hikari.idleTimeout`: 600,000ms (10min)

For a marketplace with concurrent buyers, sellers, and admin:
- 10 connections shared across all threads
- `AdminService.listAllOrders()` can hold a connection for the duration of a full table scan
- Under load, new requests queue waiting for a connection, eventually hitting the 30s timeout and returning 500 errors

Recommended starting point for production:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 25
      minimum-idle: 5
      connection-timeout: 10000  # 10s — fail fast
      idle-timeout: 300000       # 5min
      max-lifetime: 1800000      # 30min
      leak-detection-threshold: 15000  # alert if connection held >15s
```

---

## JVM / Spring Performance

---

### PERF-JVM1 — Broad Component Scan

**Severity**: LOW (P3)

**Finding**: `ShopeaseApplication.java` uses `@SpringBootApplication` which scans `com.mini_markerplace.shopease` and all sub-packages. For the current codebase size this is negligible. Noted for awareness.

---

## Performance Risk Summary

| ID | Category | Finding | Impact |
|----|----------|---------|--------|
| PERF-DB1 | Database | Unbounded queries in AdminService | Memory / OOM under load |
| PERF-DB2 | Database | EAGER fetch on User.roles | Extra join on every user load |
| PERF-DB3 | Database | Missing indexes on FK + query columns | Full table scans as data grows |
| PERF-DB4 | Database | .size() count via full entity load | Unnecessary data hydration |
| PERF-DB5 | Database | N+1 risk in getSellerStats() | 500+ queries for 500 order items |
| PERF-API1 | API | No @Cacheable on read-heavy methods | DB hit on every homepage load |
| PERF-API2 | API | thymeleaf.cache: false in all envs | Template parsed per request in prod |
| PERF-API3 | API | Synchronous event listeners block response | Order placement slower than necessary |
| PERF-API4 | API | No ETag / HTTP caching headers | No browser/proxy caching |
| PERF-CP1 | Pool | Default HikariCP (10 connections) | Connection exhaustion under load |
