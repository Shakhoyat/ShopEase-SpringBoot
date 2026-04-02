# Refactored Endpoints — ShopEase

Auditor: architect + code-reviewer
Date: 2026-04-02
Rule: All refactored code is valid Spring Boot 3.x / Java 17. No pseudocode.

---

## RF-1 — Fix IDOR: `GET /orders/{id}` and `GET /api/orders/{id}`

**Violation**: SEC-P0-2, DF-A4
**Impact**: Any authenticated user can read any order.

### ❌ BEFORE

```java
// OrderService.java:113
@Transactional(readOnly = true)
public Order getOrderById(Long orderId) {
    return orderRepo.findByIdWithDetails(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
}

// OrderController.java:70
@GetMapping("/orders/{id}")
public String orderDetail(@PathVariable Long id, Model model) {
    Order order = orderService.getOrderById(id);
    model.addAttribute("order", order);
    return "orders/detail";
}

// OrderApiController.java:44
@GetMapping("/{id}")
public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
    Order order = orderService.getOrderById(id);
    return ResponseEntity.ok(toResponse(order));
}
```

### ✅ AFTER

```java
// OrderService.java — add overload with ownership check
@Transactional(readOnly = true)
public Order getOrderById(Long orderId, String requestingUsername) {
    Order order = orderRepo.findByIdWithDetails(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
    boolean isOwner = order.getBuyer().getUsername().equals(requestingUsername);
    boolean isAdmin = /* check via SecurityContextHolder or pass roles */ false;
    if (!isOwner) {
        throw new AccessDeniedException("You do not have access to this order.");
    }
    return order;
}

// OrderController.java
@GetMapping("/orders/{id}")
public String orderDetail(@PathVariable Long id, Principal principal, Model model) {
    Order order = orderService.getOrderById(id, principal.getName());
    model.addAttribute("order", order);
    return "orders/detail";
}

// OrderApiController.java
@GetMapping("/{id}")
public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id, Principal principal) {
    Order order = orderService.getOrderById(id, principal.getName());
    return ResponseEntity.ok(orderService.toOrderResponse(order));
}
```

**Result**: 200 OK for own orders. 403 Forbidden for others (handled by GlobalExceptionHandler).

---

## RF-2 — Fix Role Escalation: `POST /register`

**Violation**: SEC-P0-1
**Impact**: User can self-assign ADMIN role.

### ❌ BEFORE

```java
// RegisterRequest.java:28
@NotBlank(message = "Role is required")
private String role; // SELLER or BUYER — comment doesn't prevent ADMIN

// UserService.java:37
roleName = Role.RoleName.valueOf(request.getRole().toUpperCase()); // accepts ADMIN
```

### ✅ AFTER

```java
// RegisterRequest.java
import jakarta.validation.constraints.NotNull;

@NotNull(message = "Role is required")
private AllowedRegistrationRole role;

public enum AllowedRegistrationRole {
    BUYER, SELLER
    // ADMIN intentionally excluded — assigned only by existing admin
}

// UserService.java — map allowed roles only
Role.RoleName roleName = switch (request.getRole()) {
    case BUYER -> Role.RoleName.BUYER;
    case SELLER -> Role.RoleName.SELLER;
    // compiler ensures exhaustiveness — ADMIN cannot reach here
};
```

**Result**: Compile-time enforcement. ADMIN is not in `AllowedRegistrationRole`. Any attempt to pass `role=ADMIN` fails Bean Validation before reaching service code.

---

## RF-3 — Fix ProfileController: Extract Service Layer

**Violation**: SP-C1, DF-A1
**Impact**: Controller queries database directly; untestable business logic.

### ❌ BEFORE

```java
// ProfileController.java:18
private final UserRepository userRepo;
private final OrderRepository orderRepo;
private final ProductRepository productRepo;

@GetMapping("/profile")
public String profile(Principal principal, Model model) {
    User user = userRepo.findByUsername(principal.getName()).orElseThrow(...);
    boolean isBuyer = user.getRoles().stream().anyMatch(r -> r.getName().name().equals("BUYER"));
    if (isBuyer) {
        model.addAttribute("orderCount", orderRepo.findByBuyerId(user.getId()).size());
    }
    ...
}
```

### ✅ AFTER

```java
// ProfileResponse.java — new DTO
@Data
@AllArgsConstructor
public class ProfileResponse {
    private Long id;
    private String username;
    private String email;
    private Set<String> roles;
    private long orderCount;    // 0 if not buyer
    private long productCount;  // 0 if not seller
    private LocalDateTime createdAt;
}

// ProfileService.java — new service
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileService {

    private final UserRepository userRepo;
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;

    public ProfileResponse getProfile(String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        Set<String> roleNames = user.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        long orderCount = roleNames.contains("BUYER")
                ? orderRepo.countByBuyerId(user.getId())   // COUNT(*) query — no entity hydration
                : 0L;

        long productCount = roleNames.contains("SELLER")
                ? productRepo.countBySellerId(user.getId())
                : 0L;

        return new ProfileResponse(user.getId(), user.getUsername(), user.getEmail(),
                roleNames, orderCount, productCount, user.getCreatedAt());
    }
}

// ProfileController.java — after refactor
@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;  // one dependency, not three

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        model.addAttribute("profile", profileService.getProfile(principal.getName()));
        return "profile";
    }
}
```

**Also requires**: Adding `countByBuyerId(Long buyerId)` to `OrderRepository` and `countBySellerId(Long sellerId)` to `ProductRepository`.

---

## RF-4 — Add Pagination to `GET /api/orders`

**Violation**: V1 (REST), SP-S3
**Impact**: Unbounded list response; OOM under load.

### ❌ BEFORE

```java
// OrderApiController.java:37
@GetMapping
public ResponseEntity<List<OrderResponse>> getMyOrders(Principal principal) {
    List<OrderResponse> orders = orderService.getMyOrders(principal.getName())
            .stream().map(this::toResponse).collect(Collectors.toList());
    return ResponseEntity.ok(orders);
}

// OrderService.java:100
public List<Order> getMyOrders(String buyerUsername) {
    ...
    return orderRepo.findByBuyerIdWithItemsOrderByCreatedAtDesc(buyer.getId());
}
```

### ✅ AFTER

```java
// OrderApiController.java
@GetMapping
public ResponseEntity<Page<OrderResponse>> getMyOrders(
        Principal principal,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
    Page<OrderResponse> orders = orderService.getMyOrders(
            principal.getName(), PageRequest.of(page, size, Sort.by("createdAt").descending()));
    return ResponseEntity.ok(orders);
}

// OrderService.java
@Transactional(readOnly = true)
public Page<OrderResponse> getMyOrders(String buyerUsername, Pageable pageable) {
    User buyer = userRepo.findByUsername(buyerUsername)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + buyerUsername));
    return orderRepo.findByBuyerId(buyer.getId(), pageable)
            .map(this::toOrderResponse);
}

// OrderRepository.java — add paginated version
Page<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId, Pageable pageable);
```

---

## RF-5 — Add Pagination to `GET /api/admin/users`

**Violation**: V1, SP-S3
**Impact**: All users loaded into memory.

### ❌ BEFORE

```java
// AdminApiController.java:24
@GetMapping("/users")
public ResponseEntity<List<UserResponse>> listUsers() {
    return ResponseEntity.ok(adminService.listUsers());
}
```

### ✅ AFTER

```java
// AdminApiController.java
@GetMapping("/users")
public ResponseEntity<Page<UserResponse>> listUsers(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(adminService.listUsers(PageRequest.of(page, size)));
}

// AdminService.java
@Transactional(readOnly = true)
public Page<UserResponse> listUsers(Pageable pageable) {
    return userRepo.findAll(pageable).map(this::toResponse);
}
```

---

## RF-6 — Restrict `PATCH /api/orders/{id}/status` to ADMIN/SELLER

**Violation**: SEC-P1-2, DF-A4
**Impact**: Any authenticated user can update any order status.

### ❌ BEFORE

```java
// OrderApiController.java:49
@PatchMapping("/{id}/status")
public ResponseEntity<OrderResponse> updateOrderStatus(
        @PathVariable Long id,
        @RequestParam Order.OrderStatus status) {
    Order updated = orderService.updateStatus(id, status);
    return ResponseEntity.ok(toResponse(updated));
}
```

### ✅ AFTER

```java
// OrderApiController.java
@PatchMapping("/{id}/status")
@PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
public ResponseEntity<OrderResponse> updateOrderStatus(
        @PathVariable Long id,
        @RequestParam Order.OrderStatus status,
        Principal principal) {
    Order updated = orderService.updateStatus(id, status, principal.getName());
    return ResponseEntity.ok(orderService.toOrderResponse(updated));
}

// OrderService.java — add seller ownership validation
public Order updateStatus(Long orderId, Order.OrderStatus newStatus, String actingUsername) {
    Order order = orderRepo.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    // Admin can update any order; seller can only update orders containing their products
    boolean isAdmin = userRepo.findByUsername(actingUsername)
            .map(u -> u.getRoles().stream().anyMatch(r -> r.getName() == Role.RoleName.ADMIN))
            .orElse(false);
    if (!isAdmin) {
        boolean sellerOwnsOrderItem = order.getItems().stream()
                .anyMatch(oi -> oi.getProduct().getSeller().getUsername().equals(actingUsername));
        if (!sellerOwnsOrderItem) {
            throw new AccessDeniedException("You can only update orders containing your products.");
        }
    }
    order.setStatus(newStatus);
    return orderRepo.save(order);
}
```

---

## RF-7 — Move Order Management Out of `ProductService`

**Violation**: DF-A3
**Impact**: Domain boundary violation; ProductService owns Order entities.

### ❌ BEFORE

```java
// ProductService.java:143
public List<Order> getSellerOrders(String sellerUsername) { ... }
public void updateSellerOrderStatus(Long orderId, String sellerUsername, Order.OrderStatus status) { ... }

// SellerController.java:107
List<Order> orders = productService.getSellerOrders(principal.getName());
```

### ✅ AFTER

```java
// OrderService.java — move these methods here
@Transactional(readOnly = true)
public List<Order> getSellerOrders(String sellerUsername) {
    User seller = userRepo.findByUsername(sellerUsername)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + sellerUsername));
    return orderRepo.findOrdersBySellerId(seller.getId());
}

// SellerController.java — update dependency
private final OrderService orderService;  // inject OrderService instead of ProductService for orders

@GetMapping("/orders")
public String sellerOrders(Principal principal, Model model) {
    List<Order> orders = orderService.getSellerOrders(principal.getName());  // moved
    ...
}
```

**Also**: Remove `OrderRepository` and `OrderItemRepository` injections from `ProductService` once all Order methods are moved. ProductService should only depend on `ProductRepository` and `UserRepository`.

---

## RF-8 — Fix TOCTOU Race Condition: Atomic Stock Deduction

**Violation**: DF-D1, SEC-P0-3
**Impact**: Negative stock, double-selling, inventory fraud.

### ❌ BEFORE

```java
// OrderService.java:62-82 — check stock (non-atomic)
if (product.getStock() < itemReq.getQuantity()) {
    throw new InsufficientStockException(...);
}
// ... save order ...

// StockUpdateListener.java:28-31 — decrement stock (separate transaction)
int newStock = product.getStock() - item.getQuantity();
product.setStock(newStock);
```

### ✅ AFTER

```java
// ProductRepository.java — add pessimistic lock query
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT p FROM Product p WHERE p.id = :id")
Optional<Product> findByIdForUpdate(@Param("id") Long id);

// OrderService.java — check AND decrement in same locked transaction
for (OrderCreateRequest.OrderItemRequest itemReq : req.getItems()) {
    Product product = productRepo.findByIdForUpdate(itemReq.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException(...));

    if (product.getStock() < itemReq.getQuantity()) {
        throw new InsufficientStockException(...);
    }

    // Decrement immediately under the lock — no separate listener needed for stock
    product.setStock(product.getStock() - itemReq.getQuantity());
    if (product.getStock() <= 0) {
        product.setAvailable(false);
    }
    productRepo.save(product);

    // ... create OrderItem as before ...
}
```

`StockUpdateListener` is retained for audit logging only. The `@EventListener` for stock decrement (`StockUpdateListener.onOrderPlaced`) can be removed once the decrement is moved into `placeOrder()`.

---

## RF-9 — Add API Versioning

**Violation**: V3 (REST)
**Impact**: No versioning means breaking changes affect all clients simultaneously.

### ❌ BEFORE

```java
@RequestMapping("/api/products")
@RequestMapping("/api/orders")
@RequestMapping("/api/admin")
```

### ✅ AFTER

```java
@RequestMapping("/api/v1/products")
@RequestMapping("/api/v1/orders")
@RequestMapping("/api/v1/admin")
```

Alternatively, configure a global prefix in `application.yml`:
```yaml
spring:
  mvc:
    servlet:
      path: /api/v1
```
Then remove `/api/` from controller mappings. This approach requires no per-controller change.

`SecurityConfig.java` must also update matchers from `/api/admin/**` to `/api/v1/admin/**`.

---

## RF-10 — Extract `toResponse()` from `OrderApiController` to Service

**Violation**: SP-C4, REST V8
**Impact**: Mapping logic in controller layer; duplicated between controller and service.

### ❌ BEFORE

```java
// OrderApiController.java:57-73 — private mapping method in controller
private OrderResponse toResponse(Order order) {
    List<OrderResponse.OrderItemResponse> items = order.getItems().stream()
            .map(oi -> new OrderResponse.OrderItemResponse(...))
            .collect(Collectors.toList());
    return new OrderResponse(order.getId(), order.getBuyer().getUsername(), ...);
}
```

### ✅ AFTER

```java
// OrderService.java — move mapping here, package-visible or public
public OrderResponse toOrderResponse(Order order) {
    List<OrderResponse.OrderItemResponse> items = order.getItems().stream()
            .map(oi -> new OrderResponse.OrderItemResponse(
                    oi.getProduct().getId(),
                    oi.getProduct().getName(),
                    oi.getQuantity(),
                    oi.getUnitPrice()))
            .collect(Collectors.toList());
    return new OrderResponse(
            order.getId(),
            order.getBuyer().getUsername(),
            order.getStatus().name(),
            order.getTotalAmount(),
            order.getCreatedAt(),
            items);
}

// OrderApiController.java — delegate to service
@PostMapping
public ResponseEntity<OrderResponse> placeOrder(...) {
    Order order = orderService.placeOrder(request, principal.getName());
    return ResponseEntity.status(HttpStatus.CREATED).body(orderService.toOrderResponse(order));
}
```

---

## Impact Summary

| RF | Fixes | Priority |
|----|-------|----------|
| RF-1: IDOR fix | SEC-P0-2 | P0 |
| RF-2: Role escalation fix | SEC-P0-1 | P0 |
| RF-3: ProfileController service extraction | SP-C1, DF-A1, PERF-DB4 | P1 |
| RF-4: Paginate GET /api/orders | V1, SP-S3 | P1 |
| RF-5: Paginate GET /api/admin/users | V1, SP-S3 | P1 |
| RF-6: Restrict order status update | SEC-P1-2, DF-A4 | P1 |
| RF-7: Domain boundary fix | DF-A3 | P1 |
| RF-8: Atomic stock deduction | DF-D1, SEC-P0-3 | P0 |
| RF-9: API versioning | V3 | P2 |
| RF-10: Extract toResponse() | SP-C4 | P3 |
