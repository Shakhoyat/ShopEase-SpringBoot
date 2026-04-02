# ShopEase

> A multi-role e-commerce marketplace built with Spring Boot  buyers browse and order, sellers manage inventory, admins oversee the platform.

[![Java 17](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-brightgreen)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue)](https://www.postgresql.org/)
[![CI](https://github.com/Shakhoyat/ShopEase-SpringBoot/actions/workflows/ci.yml/badge.svg)](https://github.com/Shakhoyat/ShopEase-SpringBoot/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

**CSE 3220 Software Engineering Lab  Group Project**

> ![Home Page](docs/screenshots/1.png)

ShopEase is a Spring Boot monolith serving three roles (BUYER, SELLER, ADMIN) through both server-rendered Thymeleaf views and a versioned REST API (`/api/v1/**`). It demonstrates a complete production-grade development workflow: layered architecture, role-based security, 125 automated tests, Docker containerisation, GitHub Actions CI/CD, and Render deployment.

**Live URL:** _https://shopease-springboot.onrender.com_ _(update after first Render deploy)_

## UI Screenshots

### Public Site

| Homepage | Product List | Product Detail |
|----------|--------------|----------------|
| ![Homepage](docs/screenshots/1.png) | ![Product List](docs/screenshots/2.png) | ![Product Detail](docs/screenshots/3.png) |

---

## Team

| Name | Student ID | Role |
|------|------------|------|
| Shakhoyat Roll : 2107104 |  | Backend / Security / CI |
| Jony Roll : 2107119 |  | Frontend / Testing / Docs |

---

## Tech Stack

| Layer         | Technology                      | Version  |
|---------------|---------------------------------|----------|
| Backend       | Spring Boot (MVC)               | 4.0.3    |
| Language      | Java                            | 17       |
| Database      | PostgreSQL                      | 15       |
| Auth          | Spring Security (session-based) | 6.x      |
| Templates     | Thymeleaf + Tailwind CSS        | 3.x      |
| Build         | Maven                           | 3.x      |
| Rate Limiting | Bucket4j                        | 8.10.1   |
| Monitoring    | Spring Actuator                 |         |
| Test DB       | H2 (in-memory)                  |         |
| Container     | Docker + Docker Compose         |         |
| CI/CD         | GitHub Actions                  |         |
| Hosting       | Render                          |         |

---

## Architecture

ShopEase follows a strict **three-tier layered architecture**. Each tier has a single responsibility and only depends on the tier directly below it.

```
Browser / REST Client
        |
   +----+---------------------------------------------------+
   |  Controller Layer  (@Controller / @RestController)     |
   |  Routing, input binding, HTTP status                   |
   +----+---------------------------------------------------+
        |
   +----+---------------------------------------------------+
   |  Service Layer     (@Service / @Transactional)         |
   |  Business logic, events, pricing strategy              |
   +----+---------------------------------------------------+
        |
   +----+---------------------------------------------------+
   |  Repository Layer  (@Repository / JPA)                |
   |  JPQL queries, pessimistic locking                     |
   +----+---------------------------------------------------+
        |
   +----+---------------------------------------------------+
   |  PostgreSQL Database                                   |
   +------------------------------------------------------- +

Cross-cutting: Spring Security filter chain -> RateLimitFilter (Bucket4j)
               -> Authentication -> URL/method-level RBAC
```

### Component Map

```
src/main/java/com/mini_markerplace/shopease/
+-- config/         SecurityConfig, CacheConfig, RateLimitFilter, DataInitializer
+-- controller/     AdminController, AuthController, HomeController,
|   |               OrderController, ProductController, ProfileController, SellerController
|   +-- api/        AdminApiController, OrderApiController, ProductApiController
+-- dto/            LoginRequest, RegisterRequest, ProductCreateRequest,
|                   OrderCreateRequest, OrderResponse, ProductResponse, UserResponse
+-- entity/         User, Role, Product, Order, OrderItem, AuditLog
+-- event/          OrderPlacedEvent -> StockUpdateListener + AuditLogListener
+-- exception/      ResourceNotFoundException, InsufficientStockException,
|                   DuplicateResourceException, GlobalExceptionHandler
+-- repository/     UserRepository, ProductRepository, OrderRepository,
|                   OrderItemRepository, RoleRepository, AuditLogRepository
+-- service/
|   +-- AdminService, OrderService, ProductService, UserService,
|   |   ProfileService, CustomUserDetailsService
|   +-- pricing/    PricingStrategy (interface), StandardPricingStrategy,
|                   MemberPricingStrategy, PricingContext
+-- ShopeaseApplication.java
```

### Design Patterns

| Pattern | Where | Why |
|---------|-------|-----|
| **Strategy** | `pricing/` package | Swap pricing algorithms (standard/member) without changing `OrderService` |
| **Observer** | `event/` package | `OrderPlacedEvent` decouples stock update and audit from order placement |
| **Repository** | All `*Repository` interfaces | Isolates data access; `findByIdWithLock` uses PESSIMISTIC_WRITE to prevent TOCTOU race on stock |
| **Proxy (AOP)** | `@Transactional`, `@Cacheable` | Spring CGLIB proxies; readOnly=true on reads, cache on categories and featuredProducts |
| **Chain of Responsibility** | Security filter chain + `RateLimitFilter` | Rate-limits (20 req/min/IP) on login, register, and order endpoints via Bucket4j |

---

## ER Diagram

```
+------------------+       +------------------+
|      users       |       |      roles       |
|------------------|  M:M  |------------------|
| id (PK)          |<----->| id (PK)          |
| username         |  via  | name             |
| email            | user_ |  (ADMIN/SELLER/  |
| password_hash    | roles |   BUYER)         |
| enabled          |       +------------------+
| created_at       |
+--------+---------+
         | 1
         | (seller_id)
         v M
+------------------+       +------------------+
|     products     |       |     orders       |
|------------------|       |------------------|
| id (PK)          |       | id (PK)          |
| name             |       | buyer_id (FK) ---+----> users.id
| description      |       | total_price      |
| category         |       | status           |
| price            |       |  (PENDING /      |
| stock            |       |   CONFIRMED /    |
| available        |       |   SHIPPED /      |
| seller_id (FK)   |       |   CANCELLED)     |
| version          |       | version          |
| created_at       |       | created_at       |
+------------------+       +--------+---------+
         ^                          | 1
         |                          v M
         |                 +------------------+
         |                 |   order_items    |
         |                 |------------------|
         |                 | id (PK)          |
         +-----------------+ product_id (FK)  |
           M:1             | order_id (FK)    |
                           | quantity         |
                           | unit_price       |
                           +------------------+

+------------------+
|    audit_logs    |   (written by AuditLogListener on every order)
|------------------|
| id (PK)          |
| action           |
| entity_type      |
| entity_id        |
| performed_by     |
| timestamp        |
+------------------+
```

**Relationships:** User <-> Role (M:M via `user_roles`), User -> Product (1:M, seller), User -> Order (1:M, buyer), Order -> OrderItem (1:M, cascade ALL), OrderItem -> Product (M:1). All entities use `@Version` for optimistic locking and indexed foreign keys.

---

## Quick Start

### Local (Maven)

**Prerequisites:** Java 17, Maven 3.x, PostgreSQL 15

```bash
# Clone
git clone https://github.com/Shakhoyat/ShopEase-SpringBoot
cd ShopEase-SpringBoot

# Create the database
psql -U postgres -c "CREATE DATABASE shopease;"

# Environment variables (optional  defaults are shown)
# DB_URL=jdbc:postgresql://localhost:5432/shopease
# DB_USER=postgres
# DB_PASS=postgres

# Run
./mvnw spring-boot:run

# App starts at http://localhost:8080
# DataInitializer seeds roles and demo users on first run
```

### Docker Compose

```bash
# Build and start application + PostgreSQL in one command
docker compose up --build

# App at http://localhost:8080
# PostgreSQL health-checked before app starts
```

**Screenshots — Authentication Flow**

| Login | Register |
|-------|----------|
| ![Login](docs/screenshots/4.png) | ![Register](docs/screenshots/5.png) |

**Default seed accounts** (set passwords via environment variables before first run):

| Role  | Username   | Env var for password     |
|-------|------------|--------------------------|
| ADMIN | admin      | `SEED_ADMIN_PASSWORD`    |
| SELLER| techstore  | `SEED_SELLER_PASSWORD`   |
| BUYER | buyer1     | `SEED_BUYER_PASSWORD`    |

---

## API Reference

**Screenshots — Core Buyer Flow**

| Profile | Browse Products | Product Detail |
|---------|-----------------|----------------|
| ![Profile](docs/screenshots/6.png) | ![Browse Products](docs/screenshots/7.png) | ![Buyer Product Detail](docs/screenshots/8.png) |

| Place Order | My Orders | Order Details |
|-------------|-----------|---------------|
| ![Place Order](docs/screenshots/9.png) | ![My Orders](docs/screenshots/11.png) | ![Order Details](docs/screenshots/12.png) |

_Screenshot #10 (Order Confirmation) was skipped during capture, so it is intentionally not linked here._

All REST endpoints are under `/api/v1/`. Authentication uses Spring Security sessions  login first at `/login`, then pass the session cookie.

### Products

| Method   | Endpoint                       | Auth          | Description                               |
|----------|--------------------------------|---------------|-------------------------------------------|
| `GET`    | `/api/v1/products`             | Public        | List products (paginated, search, filter) |
| `GET`    | `/api/v1/products/{id}`        | Public        | Get single product                        |
| `POST`   | `/api/v1/products`             | SELLER        | Create product                            |
| `PUT`    | `/api/v1/products/{id}`        | SELLER (owner)| Update product                            |
| `DELETE` | `/api/v1/products/{id}`        | SELLER (owner)| Delete product                            |

Query params for `GET /api/v1/products`: `page`, `size`, `search`, `category`

### Orders

| Method   | Endpoint                       | Auth          | Description                               |
|----------|--------------------------------|---------------|-------------------------------------------|
| `POST`   | `/api/v1/orders`               | BUYER         | Place new order                           |
| `GET`    | `/api/v1/orders`               | Authenticated | My orders, paginated                      |
| `GET`    | `/api/v1/orders/{id}`          | Authenticated | Get order (own; ADMIN sees all)           |
| `PATCH`  | `/api/v1/orders/{id}/status`   | ADMIN/SELLER  | Update order status                       |

Status flow: `PENDING`  `CONFIRMED`  `SHIPPED`  `CANCELLED`

### Admin

| Method   | Endpoint                          | Auth  | Description             |
|----------|-----------------------------------|-------|-------------------------|
| `GET`    | `/api/v1/admin/users`             | ADMIN | List users, paginated   |
| `PATCH`  | `/api/v1/admin/users/{id}/toggle` | ADMIN | Enable / disable user   |
| `GET`    | `/api/v1/admin/stats`             | ADMIN | Dashboard statistics    |

### Error Responses (RFC 7807 Problem Detail)

All API errors return `application/problem+json`:
```json
{
  "type": "https://shopease.example.com/problems/not-found",
  "title": "Resource Not Found",
  "status": 404,
  "detail": "Product with id 99 not found",
  "timestamp": "2025-01-15T10:30:00Z"
}
```

### Example cURL Flow

```bash
# 1. Register as buyer
curl -X POST http://localhost:8080/register \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "username=alice&email=alice@example.com&password=Pass1234&role=BUYER" \
  -c cookies.txt

# 2. Place an order
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{"items":[{"productId":1,"quantity":2}]}'

# 3. Admin: get dashboard stats
curl http://localhost:8080/api/v1/admin/stats -b admin-cookies.txt
```

---

## Security

**Screenshots — Seller & Admin Dashboards**

| Seller Dashboard | Create Product Form | Edit Product |
|------------------|---------------------|--------------|
| ![Seller Dashboard](docs/screenshots/13.png) | ![Create Product Form](docs/screenshots/14.png) | ![Edit Product](docs/screenshots/16.png) |

| Seller Orders | Seller Order Status Update | Admin Dashboard |
|---------------|----------------------------|-----------------|
| ![Seller Orders](docs/screenshots/17.png) | ![Seller Order Status Update](docs/screenshots/18.png) | ![Admin Dashboard](docs/screenshots/19.png) |

| User Management | Toggle User Status | Admin Order Management |
|-----------------|--------------------|------------------------|
| ![User Management](docs/screenshots/20.png) | ![Toggle User Status](docs/screenshots/21.png) | ![Admin Order Management](docs/screenshots/22.png) |

| Admin Order Status Update |
|---------------------------|
| ![Admin Order Status Update](docs/screenshots/23.png) |

_Screenshot #15 (Product Created Success) was skipped during capture, so it is intentionally not linked here._

- **BCrypt** password hashing (strength 12)
- **URL-based RBAC**: `/admin/**`  ADMIN only; `/seller/**`  ADMIN or SELLER; `/orders/**`  authenticated
- **Method-level security**: `@PreAuthorize` on order status updates
- **Rate limiting**: 20 requests/min per IP on `/login`, `/register`, `/api/v1/orders/**` (Bucket4j)
- **Security headers**: Content-Security-Policy, Referrer-Policy via `SecurityConfig`
- **CSRF**: Enabled for Thymeleaf views; disabled for `/api/v1/**` (session-authenticated REST)
- **No hardcoded credentials**: All secrets via environment variables; `.env` is gitignored

---

## Testing

```bash
# All tests (uses H2 in-memory  no PostgreSQL needed)
./mvnw test

# Single class
./mvnw test -Dtest=OrderServiceTest

# Integration tests only
./mvnw test -Dtest="*IntegrationTest"
```

**125 tests across 28 test classes:**

| Layer | Strategy | Examples |
|-------|----------|---------|
| Service (unit) | JUnit 5 + Mockito | `OrderServiceTest`, `ProductServiceTest`, `PricingStrategyTest` |
| Controller (slice) | `@WebMvcTest` + MockMvc | `AdminControllerTest`, `ProductControllerIT`, `AuthControllerIT` |
| Integration | `@SpringBootTest` + H2 | `OrderFlowIntegrationTest`, `ProductApiIntegrationTest`, `UserRegistrationIntegrationTest` |

---

## CI/CD Pipeline

```
Push to feature/* branch
        |
        v
+-----------------------------------------+
|  build-and-test  (GitHub Actions)       |
|  - Spin up PostgreSQL service container |
|  - mvn test (unit + WebMvcTest slices)  |
|  - mvn verify (integration tests)       |
|  - Template rendering validation        |
|  - RBAC configuration validation        |
+-----------------------------------------+
                  | on success
                  v
        +------------------------------+
        |  docker-build                |
        |  - docker build --no-cache   |
        |  - docker compose up -d      |
        |  - Health check /actuator/   |
        +------------------------------+
                  | on push to main only
                  v
           +---------------------+
           |  deploy             |
           |  - POST Render      |
           |    deploy hook      |
           |  - Auto-deploy from |
           |    main branch      |
           +---------------------+
```

**Branch protection rules:**
- `main`  protected; merges only via PR from `develop`
- `develop`  all feature work integrates here first
- `feature/<username>/<description>`  one logical change per branch

No direct pushes to `main`. Every merge to `main` triggers an automatic Render redeploy.

---

## Deployment (Render)

The project includes `render.yaml` for Infrastructure-as-Code deployment:

```bash
# Render auto-deploys on push to main via deploy hook
# Manual trigger:
curl -X POST "$RENDER_DEPLOY_HOOK"
```

**Environment variables to set in Render:**
- `DB_URL`, `DB_USER`, `DB_PASS`  provided by Render's managed PostgreSQL
- `SEED_ADMIN_PASSWORD`, `SEED_SELLER_PASSWORD`, `SEED_BUYER_PASSWORD`  strong unique values
- `SPRING_PROFILES_ACTIVE=prod`

Health check: `GET /actuator/health` returns `{"status":"UP"}`

---

## Configuration Reference

All environment variables have safe local defaults. Never commit real credentials.

| Env var                  | Dev default                                  | Required in prod |
|--------------------------|----------------------------------------------|------------------|
| `DB_URL`                 | `jdbc:postgresql://localhost:5432/shopease`  | YES              |
| `DB_USER`                | `postgres`                                   | YES              |
| `DB_PASS`                | `postgres`                                   | YES              |
| `PORT`                   | `8080`                                       | NO               |
| `HIKARI_MAX_POOL_SIZE`   | `10`                                         | NO               |
| `SEED_ADMIN_PASSWORD`    | random (logged once at startup)              | YES              |
| `SPRING_PROFILES_ACTIVE` | (none = dev)                                 | set to `prod`    |

---

## Screenshots Index

> All screenshots live in `docs/screenshots/` and follow the original capture workflow numbering. Screenshot 10 and 15 were skipped, so the folder contains the remaining numbered files.

| # | File | Screen |
|---|------|--------|
| 1 | `1.png` | Homepage |
| 2 | `2.png` | Product List |
| 3 | `3.png` | Product Detail |
| 4 | `4.png` | Login Page |
| 5 | `5.png` | Register Page |
| 6 | `6.png` | Buyer Dashboard / Profile |
| 7 | `7.png` | Browse Products |
| 8 | `8.png` | Buyer Product Detail with Buy Button |
| 9 | `9.png` | Place Order |
| 10 | Skipped | Order Confirmation |
| 11 | `11.png` | My Orders |
| 12 | `12.png` | Order Details |
| 13 | `13.png` | Seller Dashboard |
| 14 | `14.png` | Create Product Form |
| 15 | Skipped | Product Created Success |
| 16 | `16.png` | Edit Product |
| 17 | `17.png` | Seller Orders |
| 18 | `18.png` | Update Seller Order Status |
| 19 | `19.png` | Admin Dashboard |
| 20 | `20.png` | User Management |
| 21 | `21.png` | Toggle User Status |
| 22 | `22.png` | Order Management |
| 23 | `23.png` | Update Admin Order Status |
| 24 | `24.png` | Search Products |
| 25 | `25.png` | Category Filter |
| 26 | `26.png` | Price Sort (Ascending) |
| 27 | `27.png` | Price Sort (Descending) |
| 28 | `28.png` | Combined Search, Filter, and Sort |

### Advanced Feature Screenshots

| Search | Category Filter | Price Sort Asc |
|--------|-----------------|----------------|
| ![Search Products](docs/screenshots/24.png) | ![Category Filter](docs/screenshots/25.png) | ![Price Sort Asc](docs/screenshots/26.png) |

| Price Sort Desc | Combined Search and Filter |
|-----------------|----------------------------|
| ![Price Sort Desc](docs/screenshots/27.png) | ![Combined Search and Filter](docs/screenshots/28.png) |

---

## Known Limitations

- **No email notifications**  order confirmations are not emailed; buyers must check the orders page.
- **In-process rate limiter**  Bucket4j state is in-memory (`ConcurrentHashMap`). Not shared across multiple instances; a Redis backend would be needed for horizontal scaling.
- **Session-based REST auth**  the REST API shares session-based auth with the web views. A stateless JWT layer would be more appropriate for external API consumers or mobile clients.

---

## License

MIT
