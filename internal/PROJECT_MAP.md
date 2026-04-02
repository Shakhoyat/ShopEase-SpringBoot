# ShopEase — Full Project Map

Generated: 2026-04-02 | Branch: feature/skt/gap-fixes

---

## Package Structure

```
com.mini_markerplace.shopease
├── config/
│   ├── DataInitializer.java        — Seeds roles, users, products on startup
│   └── SecurityConfig.java         — Spring Security filter chain + BCrypt
├── controller/
│   ├── AdminController.java        — MVC: /admin/** (Thymeleaf views)
│   ├── AuthController.java         — MVC: /login, /register
│   ├── HomeController.java         — MVC: / (homepage)
│   ├── OrderController.java        — MVC: /orders/**, /my-orders
│   ├── ProductController.java      — MVC: /products/**
│   ├── ProfileController.java      — MVC: /profile
│   ├── SellerController.java       — MVC: /seller/**
│   └── api/
│       ├── AdminApiController.java — REST: /api/admin/**
│       ├── OrderApiController.java — REST: /api/orders/**
│       └── ProductApiController.java — REST: /api/products/**
├── dto/
│   ├── LoginRequest.java           — Username + password (form login)
│   ├── OrderCreateRequest.java     — Items list with productId + quantity
│   ├── OrderResponse.java          — Order + buyer + items (no entity exposure)
│   ├── ProductCreateRequest.java   — Validated product creation payload
│   ├── ProductResponse.java        — Product fields (no entity exposure)
│   ├── RegisterRequest.java        — Username, email, password, role
│   ├── SellerStatsResponse.java    — Aggregated seller metrics
│   └── UserResponse.java           — User fields (no password)
├── entity/
│   ├── AuditLog.java               — Persistent audit trail (action, performedBy, details)
│   ├── Order.java                  — orders table; enum: PENDING, CONFIRMED, SHIPPED
│   ├── OrderItem.java              — order_items table (order + product + qty + unitPrice)
│   ├── Product.java                — products table (name, desc, category, price, stock, available)
│   ├── Role.java                   — roles table; enum: ADMIN, SELLER, BUYER
│   └── User.java                   — users table (username, email, password, active, roles)
├── event/
│   ├── AuditLogListener.java       — @EventListener: persists AuditLog on OrderPlacedEvent
│   ├── OrderPlacedEvent.java       — Domain event wrapping a placed Order
│   └── StockUpdateListener.java    — @EventListener: decrements product stock on OrderPlacedEvent
├── exception/
│   ├── DuplicateResourceException  — Thrown on username/email collision → 409 Conflict
│   ├── GlobalExceptionHandler.java — @ControllerAdvice; handles API + MVC separately
│   ├── InsufficientStockException  — Thrown when order qty exceeds stock → 400 Bad Request
│   └── ResourceNotFoundException   — Thrown on missing entity → 404 Not Found
├── repository/
│   ├── AuditLogRepository.java     — JpaRepository<AuditLog, Long>
│   ├── OrderItemRepository.java    — JpaRepository<OrderItem, Long>; findByProductSellerId
│   ├── OrderRepository.java        — JpaRepository<Order, Long>; custom JPQL with @EntityGraph
│   ├── ProductRepository.java      — JpaRepository<Product, Long>; searchProducts, findAllCategories
│   ├── RoleRepository.java         — JpaRepository<Role, Long>; findByName
│   └── UserRepository.java         — JpaRepository<User, Long>; findByUsername, countSellers
├── service/
│   ├── AdminService.java           — @PreAuthorize("hasRole('ADMIN')") class-level
│   ├── CustomUserDetailsService.java — Spring Security UserDetailsService implementation
│   ├── OrderService.java           — placeOrder, getMyOrders, getOrderById, updateStatus
│   ├── ProductService.java         — CRUD + search + stats + seller order management (domain leak)
│   ├── UserService.java            — register, findByUsername, existsByEmail
│   └── pricing/
│       ├── MemberPricingStrategy.java  — 5% discount; @Component("memberPricing")
│       ├── PricingContext.java         — Resolves strategy per buyer (currently always standard)
│       ├── PricingStrategy.java        — Interface: calculateFinalPrice, getStrategyName
│       └── StandardPricingStrategy.java — No discount; @Component("standardPricing")
└── ShopeaseApplication.java        — @SpringBootApplication entry point
```

---

## Entity Relationships

```
User (1) ──────────────── (N) Product       [seller_id FK]
User (1) ──────────────── (N) Order         [buyer_id FK]
Order (1) ─────────────── (N) OrderItem     [order_id FK; CascadeType.ALL, orphanRemoval=true]
Product (1) ────────────── (N) OrderItem    [product_id FK]
User (N) ──────────────── (N) Role          [user_roles join table]
```

## Database Tables

| Table | Key Columns | Notes |
|-------|-------------|-------|
| users | id, username (unique), email (unique), password, is_active, created_at | EAGER roles |
| roles | id, name (unique enum: ADMIN/SELLER/BUYER) | Seeded at startup |
| user_roles | user_id, role_id | Join table |
| products | id, name, description, category, price, stock, is_available, seller_id, created_at | No index on category/seller_id |
| orders | id, buyer_id, status (enum), total_amount, created_at | No index on buyer_id |
| order_items | id, order_id, product_id, quantity, unit_price | No index on FK columns |
| audit_logs | id, action, performed_by, details, created_at | Append-only |

---

## Security Configuration Summary

| URL Pattern | Access |
|-------------|--------|
| /, /register, /login, /css/**, /js/**, /images/** | Public |
| /api/admin/** | ADMIN role |
| /api/products/** | Authenticated |
| /api/orders/** | Authenticated |
| /admin/** | ADMIN role |
| /seller/** | ADMIN or SELLER role |
| /orders/**, /my-orders | BUYER role |
| /profile | Authenticated |
| Any other | Authenticated |

CSRF: Disabled for `/api/**` paths only.
Auth mechanism: Form login → session-based (no JWT).
Password encoder: BCryptPasswordEncoder (default 10 rounds).

---

## Design Patterns Present

| Pattern | Category | Location |
|---------|----------|----------|
| Strategy | Behavioral | `PricingStrategy` / `PricingContext` / `MemberPricingStrategy` / `StandardPricingStrategy` |
| Observer | Behavioral | `ApplicationEventPublisher` + `OrderPlacedEvent` + `StockUpdateListener` + `AuditLogListener` |
| Repository | Architectural | All `JpaRepository` interfaces |
| DTO | Architectural | All `*Request` / `*Response` classes |
| Facade | Structural | `OrderService` / `ProductService` hiding repository complexity |
| Chain of Responsibility | Behavioral | Spring Security `SecurityFilterChain` |
| Template Method | Behavioral | `JpaRepository` provides template; custom `@Query` methods override steps |
| Unit of Work | Architectural | `@Transactional` boundaries on service methods |
| Singleton | Creational | All Spring `@Service`, `@Repository`, `@Component` beans |

---

## Dependency Graph (Service Layer)

```
OrderService    → OrderRepository, ProductRepository, UserRepository, PricingContext, ApplicationEventPublisher
ProductService  → ProductRepository, UserRepository, OrderItemRepository, OrderRepository  ← domain leak (owns Orders)
UserService     → UserRepository, RoleRepository, PasswordEncoder
AdminService    → UserRepository, OrderRepository, ProductRepository, AuditLogRepository
CustomUserDetailsService → UserRepository
PricingContext  → PricingStrategy (standard), PricingStrategy (member)
```

---

## Test Coverage Summary

| Test File | Type | Tests |
|-----------|------|-------|
| OrderServiceTest | Unit | placeOrder, getMyOrders, updateStatus |
| ProductServiceTest | Unit | createProduct, findById, updateProduct, deleteById |
| UserServiceTest | Unit | register, duplicate detection |
| AdminServiceTest | Unit | toggleStatus, stats |
| PricingStrategyTest | Unit | standard + member calculation |
| AuthControllerIT | Integration | register, login |
| OrderControllerIT | Integration | placeOrder flow |
| ProductControllerIT | Integration | search, detail |
| OrderFlowIntegrationTest | Integration | full order placement |
| ProductApiIntegrationTest | Integration | REST CRUD |
| UserRegistrationIntegrationTest | Integration | full registration |
| StockUpdateListenerTest | Unit | event listener |

Notable gap: No test for IDOR protection on `/orders/{id}`.
No test for role escalation via `RegisterRequest.role`.
