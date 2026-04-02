# Design Flaw Detection Audit — ShopEase

Auditor: architect + code-reviewer
Date: 2026-04-02

---

## Architecture Flaws

---

### DF-A1 — Fat/Leaky Controller: `ProfileController`

**Severity**: HIGH (P1)
**Pattern violated**: MVC separation; Service Layer pattern

**Finding**: `ProfileController.java` contains no service layer whatsoever. It injects three repositories directly and orchestrates data access logic that belongs in a service.

```java
// ProfileController.java:18-43
private final UserRepository userRepo;       // line 19
private final OrderRepository orderRepo;     // line 20
private final ProductRepository productRepo; // line 21

@GetMapping("/profile")
public String profile(Principal principal, Model model) {
    User user = userRepo.findByUsername(principal.getName())   // direct DB call
            .orElseThrow(...);

    boolean isBuyer = user.getRoles().stream()
            .anyMatch(r -> r.getName().name().equals("BUYER")); // role logic in controller
    boolean isSeller = user.getRoles().stream()
            .anyMatch(r -> r.getName().name().equals("SELLER"));

    if (isBuyer) {
        model.addAttribute("orderCount", orderRepo.findByBuyerId(user.getId()).size()); // DB call
    }
    if (isSeller) {
        model.addAttribute("productCount", productRepo.findBySellerId(user.getId()).size()); // DB call
    }
```

Problems:
1. Role-checking logic is inside the controller
2. Three separate DB calls with no service coordination
3. `.size()` for counting loads full entity lists into memory
4. Impossible to unit test the business logic without a full Spring context

**Fix direction**: Introduce `ProfileService` with a `getProfileData(String username): ProfileResponse` method. All role checks and count queries move there.

---

### DF-A2 — Fat/Leaky Controller: `HomeController`

**Severity**: HIGH (P1)

**Finding**: `HomeController.java:14-19`
```java
private final ProductRepository productRepo;
private final UserRepository userRepo;
private final OrderRepository orderRepo;
private final ProductService productService;
```
Three direct repository injections alongside a `ProductService` injection. The homepage stat queries (`productRepo.countByAvailableTrue()`, `userRepo.countSellers()`, `orderRepo.count()`) should live in a service method.

---

### DF-A3 — Domain Boundary Violation: Orders in `ProductService`

**Severity**: HIGH (P1)
**Pattern violated**: Domain-Driven Design — bounded contexts

**Finding**: `ProductService.java:143-156`
```java
@Transactional(readOnly = true)
public List<com.mini_markerplace.shopease.entity.Order> getSellerOrders(String sellerUsername) {
    User seller = userRepo.findByUsername(sellerUsername)...;
    return orderRepo.findOrdersBySellerId(seller.getId());   // Order is not a Product concern
}

public void updateSellerOrderStatus(Long orderId, String sellerUsername,
                                    com.mini_markerplace.shopease.entity.Order.OrderStatus status) {
    com.mini_markerplace.shopease.entity.Order order = orderRepo.findById(orderId)...;
    order.setStatus(status);
    orderRepo.save(order);    // modifying an Order from within ProductService
}
```

`ProductService` injects `OrderRepository` (line 33) and `OrderItemRepository` (line 32) and manages `Order` state. This violates the principle that each service should own its domain. The `SellerController` calls these methods, making the dependency explicit.

`OrderService` already owns order placement and status updates. The seller order management belongs there, keyed by the seller's context.

**Dependencies that reveal the violation**:
- `ProductService.java:33`: `private final OrderRepository orderRepo;`
- `ProductService.java:32`: `private final OrderItemRepository orderItemRepo;`
- `SellerController.java:107`: `productService.getSellerOrders(principal.getName())`
- `SellerController.java:117`: `productService.updateSellerOrderStatus(...)`

---

### DF-A4 — Missing Authorization on `PATCH /api/orders/{id}/status`

**Severity**: HIGH (P1)
**Pattern violated**: Authorization at service boundary

**Finding**: `OrderApiController.java:49-55`
```java
@PatchMapping("/{id}/status")
public ResponseEntity<OrderResponse> updateOrderStatus(
        @PathVariable Long id,
        @RequestParam Order.OrderStatus status) {
    Order updated = orderService.updateStatus(id, status);
    return ResponseEntity.ok(toResponse(updated));
}
```

And `OrderService.updateStatus()` at `OrderService.java:126-131`:
```java
public Order updateStatus(Long orderId, Order.OrderStatus newStatus) {
    Order order = orderRepo.findById(orderId)...;
    order.setStatus(newStatus);
    return orderRepo.save(order);
}
```

No principal passed. No ownership check. No role check. Any authenticated user — buyer or seller — can call `PATCH /api/orders/999/status?status=SHIPPED` and transition any order to any state. This is an authorization flaw, not just a REST design issue.

---

## Data Integrity Flaws

---

### DF-D1 — TOCTOU Race Condition in Stock Deduction

**Severity**: CRITICAL (P0)
**Pattern violated**: Atomic read-modify-write; missing pessimistic lock

**Finding**: The stock validation and stock decrement are separated into two different components executed in different phases of the same request:

**Phase 1** — Stock check in `OrderService.placeOrder()` at `OrderService.java:65-68`:
```java
if (product.getStock() < itemReq.getQuantity()) {
    throw new InsufficientStockException(...);
}
```

**Phase 2** — Stock decrement in `StockUpdateListener.java:28-31` (event listener, fires after `orderRepo.save()`):
```java
int newStock = product.getStock() - item.getQuantity();
product.setStock(newStock);
```

**Scenario**: Stock = 1. Two buyers simultaneously send `POST /api/orders` for qty=1.
- Thread A: reads stock=1, check passes
- Thread B: reads stock=1, check passes (Thread A hasn't committed yet)
- Thread A: saves order, fires event, decrements to 0
- Thread B: saves order, fires event, decrements to -1

Result: Two orders placed for one unit. Stock goes negative. `product.setAvailable(false)` fires when `newStock <= 0` but the second order is already committed.

Neither `@Transactional` nor the event listener pattern prevents this — both run within the same transaction boundary but on different threads simultaneously. The fix requires either pessimistic locking (`@Lock(LockModeType.PESSIMISTIC_WRITE)` on the product query) or moving the decrement into `placeOrder()` within the same `SELECT ... FOR UPDATE` transaction.

---

### DF-D2 — `AdminService.listAllOrders()` — Unbounded Load

**Severity**: HIGH (P1)

**Finding**: `AdminService.java:47-49`
```java
public List<Order> listAllOrders() {
    return orderRepo.findAllByOrderByCreatedAtDesc();
}
```
`OrderRepository.java:27` applies `@EntityGraph(attributePaths = {"buyer", "items"})` to `findAllByOrderByCreatedAtDesc()`. This means every order record is loaded with its full buyer object and all items. For a marketplace with 10,000 orders with 5 items each, this is 50,000+ entity objects loaded in one query.

---

### DF-D3 — `AdminService.listUsers()` — Unbounded `findAll()`

**Severity**: HIGH (P1)

**Finding**: `AdminService.java:33`
```java
return userRepo.findAll().stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
```
No `Pageable`. `userRepo.findAll()` maps to `SELECT * FROM users`. Every user with their EAGER-loaded roles is loaded into memory.

---

## API Design Flaws

---

### DF-API1 — Inefficient Count via Full Entity Load in `ProfileController`

**Severity**: MEDIUM (P2)

**Finding**: `ProfileController.java:36-39`
```java
if (isBuyer) {
    model.addAttribute("orderCount", orderRepo.findByBuyerId(user.getId()).size());
}
if (isSeller) {
    model.addAttribute("productCount", productRepo.findBySellerId(user.getId()).size());
}
```
`findByBuyerId()` returns `List<Order>` — all order objects loaded into memory, then `.size()` is called to count them. This should be `orderRepo.countByBuyerId(userId)` (a `COUNT(*)` query that never materializes entities).

`ProductRepository.java` has `countByAvailableTrue()` — demonstrating the pattern exists but wasn't applied here.

---

### DF-API2 — Dead Pricing Strategy (`MemberPricingStrategy`)

**Severity**: LOW (P3)

**Finding**: `PricingContext.java:34-37` always returns `standard` regardless of buyer:
```java
public PricingStrategy resolve(User buyer) {
    return standard;   // member strategy injected at line 21 but never returned
}
```
`MemberPricingStrategy.java` is a complete, tested implementation of a 5% discount. `PricingStrategyTest` tests both strategies. But no buyer ever receives the member price. The infrastructure for extensible pricing exists but the wiring from buyer attributes to strategy selection was never completed.

---

### DF-API3 — Seller Can Update Orders for Products Not Belonging to Them

**Severity**: HIGH (P1)

**Finding**: `ProductService.updateSellerOrderStatus()` at `ProductService.java:150-156`:
```java
public void updateSellerOrderStatus(Long orderId, String sellerUsername,
                                    Order.OrderStatus status) {
    Order order = orderRepo.findById(orderId)
            .orElseThrow(...);
    order.setStatus(status);
    orderRepo.save(order);
}
```
No check that `orderId` contains items from `sellerUsername`'s products. A seller can update the status of any order in the system, including orders that contain only competitor's products.

---

## Summary Table

| ID | Category | Finding | Severity |
|----|----------|---------|----------|
| DF-A1 | Architecture | Fat controller: ProfileController queries 3 repos directly | HIGH |
| DF-A2 | Architecture | Fat controller: HomeController queries 3 repos directly | HIGH |
| DF-A3 | Architecture | Domain boundary: Order management in ProductService | HIGH |
| DF-A4 | Architecture | No authorization on PATCH /api/orders/{id}/status | HIGH |
| DF-D1 | Data Integrity | TOCTOU race in stock validation + decrement | CRITICAL |
| DF-D2 | Data Integrity | AdminService.listAllOrders() unbounded with EntityGraph | HIGH |
| DF-D3 | Data Integrity | AdminService.listUsers() unbounded findAll() | HIGH |
| DF-API1 | API Design | .size() count via full entity load in ProfileController | MEDIUM |
| DF-API2 | API Design | MemberPricingStrategy is dead code | LOW |
| DF-API3 | API Design | Seller can update status of orders not containing their products | HIGH |
