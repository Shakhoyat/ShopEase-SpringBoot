# ShopEase

> Production-grade multi-role e-commerce marketplace — buyers browse and order, sellers manage inventory, admins oversee the platform.

[![Java 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![CI](https://github.com/Shakhoyat/ShopEase-SpringBoot/actions/workflows/ci.yml/badge.svg)](https://github.com/Shakhoyat/ShopEase-SpringBoot/actions/workflows/ci.yml)
[![Live](https://img.shields.io/badge/Live-Render-46E3B7?logo=render&logoColor=white)](https://shopease-springboot-6h9x.onrender.com)

**CSE 3220 Software Engineering Lab — Group Project**

> ![Home Page](docs/screenshots/1.png)

ShopEase is a Spring Boot monolith serving three roles (BUYER, SELLER, ADMIN) through both server-rendered Thymeleaf views and a versioned REST API (`/api/v1/**`). It goes well beyond the academic baseline with production-grade features: per-IP token-bucket rate limiting, RFC 7807 error responses, pessimistic DB-level locking against stock race conditions, optimistic locking with `@Version` on every entity, price snapshots for financial integrity, and hardened security headers — all backed by 156 automated tests across three test layers.

**Live:** https://shopease-springboot-6h9x.onrender.com

---

## Table of Contents

- [ShopEase](#shopease)
  - [Table of Contents](#table-of-contents)
  - [Screenshots](#screenshots)
    - [Public Site](#public-site)
    - [Authentication](#authentication)
    - [Buyer Flow](#buyer-flow)
    - [Seller Dashboard](#seller-dashboard)
    - [Admin Panel](#admin-panel)
  - [Team](#team)
  - [Tech Stack](#tech-stack)
  - [Architecture](#architecture)
    - [Package Structure](#package-structure)
    - [Design Patterns](#design-patterns)
  - [ER Diagram](#er-diagram)
  - [Production Features](#production-features)
  - [Quick Start](#quick-start)
    - [Prerequisites](#prerequisites)
    - [Option A — Docker Compose (recommended)](#option-a--docker-compose-recommended)
    - [Option B — Maven](#option-b--maven)
    - [Demo Accounts](#demo-accounts)
  - [API Reference](#api-reference)
    - [Products](#products)
    - [Orders](#orders)
    - [Admin](#admin)
    - [Error Responses (RFC 7807 Problem Detail)](#error-responses-rfc-7807-problem-detail)
    - [Example cURL](#example-curl)
  - [Security](#security)
  - [Testing](#testing)
  - [CI/CD Pipeline](#cicd-pipeline)
  - [Deployment (Render)](#deployment-render)
  - [Configuration Reference](#configuration-reference)
  - [Screenshots Index](#screenshots-index)
    - [Advanced Feature Screenshots](#advanced-feature-screenshots)
  - [Known Limitations](#known-limitations)
  - [License](#license)

---

## Screenshots

### Public Site

| Homepage | Product List | Product Detail |
|----------|--------------|----------------|
| ![Homepage](docs/screenshots/1.png) | ![Product List](docs/screenshots/2.png) | ![Product Detail](docs/screenshots/3.png) |

### Authentication

| Login | Register |
|-------|----------|
| ![Login](docs/screenshots/4.png) | ![Register](docs/screenshots/5.png) |

### Buyer Flow

| Profile | Browse | Place Order | My Orders |
|---------|--------|-------------|-----------|
| ![Profile](docs/screenshots/6.png) | ![Browse](docs/screenshots/7.png) | ![Order](docs/screenshots/9.png) | ![Orders](docs/screenshots/11.png) |

### Seller Dashboard

| Products | Create Product | Edit Product | Orders |
|----------|---------------|--------------|--------|
| ![Products](docs/screenshots/13.png) | ![Create](docs/screenshots/14.png) | ![Edit](docs/screenshots/16.png) | ![Orders](docs/screenshots/17.png) |

### Admin Panel

| Dashboard | User Management | Order Management |
|-----------|----------------|-----------------|
| ![Dashboard](docs/screenshots/19.png) | ![Users](docs/screenshots/20.png) | ![Orders](docs/screenshots/22.png) |

---

## Team

| Name | Roll | Responsibilities |
|------|------|-----------------|
| Shakhoyat | 2107104 | Backend architecture, Spring Security, CI/CD, Render deployment |
| Jony | 2107119 | Frontend (Thymeleaf + Tailwind), testing, documentation |

---

## Tech Stack

| Layer | Technology | Version | Purpose |
|-------|------------|---------|---------|
| Backend | Spring Boot (MVC) | 4.0.3 | Application framework |
| Language | Java | 17 | |
| Database | PostgreSQL | 15 | Primary datastore |
| Auth | Spring Security | 7.x | Session-based RBAC |
| Templates | Thymeleaf + Tailwind CSS | 3.x + 3.x | Server-rendered UI |
| Build | Maven | 3.x | |
| Rate Limiting | Bucket4j | 8.10.1 | Token-bucket per IP |
| Monitoring | Spring Actuator | — | Health endpoint |
| Test DB | H2 (in-memory) | — | CI / integration tests |
| Container | Docker + Compose | — | Local dev + prod build |
| CI/CD | GitHub Actions | — | Test + build + deploy |
| Hosting | Render | — | Cloud deployment |
| Container     | Docker + Docker Compose         |         |
| CI/CD         | GitHub Actions                  |         |
| Hosting       | Render                          |         |

---

## Architecture

ShopEase follows a strict **three-tier layered architecture**. Each tier has a single responsibility and only communicates downward — controllers never call repositories, services never know about HTTP.

```
Browser / REST Client
        │
   ┌────┴────────────────────────────────────────────────┐
   │  Security Filter Chain (Spring Security)            │
   │  ┌─────────────────────────────────────────────┐    │
   │  │  RateLimitFilter — Bucket4j token bucket    │    │
   │  │  20 req/min/IP on login, register, orders   │    │
   │  └─────────────────────────────────────────────┘    │
   │  → Authentication (session)                         │
   │  → URL authorisation (RBAC)                         │
   └────┬────────────────────────────────────────────────┘
        │
   ┌────┴────────────────────────────────────────────────┐
   │  Controller Layer  (@Controller / @RestController)  │
   │  Routing · input binding · HTTP status codes        │
   │  MVC: AdminController, ProductController, ...       │
   │  REST: /api/v1/products, /api/v1/orders, ...        │
   └────┬────────────────────────────────────────────────┘
        │
   ┌────┴────────────────────────────────────────────────┐
   │  Service Layer  (@Service @Transactional)           │
   │  All business logic · pricing strategy · events     │
   │  OrderService: pessimistic lock + atomic decrement  │
   └────┬────────────────────────────────────────────────┘
        │
   ┌────┴────────────────────────────────────────────────┐
   │  Repository Layer  (Spring Data JPA + Hibernate)    │
   │  JPQL · JOIN FETCH · EntityGraph · PESSIMISTIC_WRITE│
   └────┬────────────────────────────────────────────────┘
        │
   ┌────┴────────────────────────────────────────────────┐
   │  PostgreSQL 15                                      │
   │  7 tables · indexes on FK + query columns           │
   │  @Version optimistic locking on all entities        │
   └────────────────────────────────────────────────────┘
```

### Package Structure

```
src/main/java/com/mini_markerplace/shopease/
├── config/         SecurityConfig, CacheConfig, RateLimitFilter, DataInitializer, DataSourceConfig
├── controller/     AdminController, AuthController, HomeController,
│   │               OrderController, ProductController, ProfileController, SellerController
│   └── api/        AdminApiController, OrderApiController, ProductApiController
├── dto/            RegisterRequest, ProductCreateRequest, OrderCreateRequest,
│                   OrderResponse, ProductResponse, UserResponse (DTO isolation)
├── entity/         User, Role, Product, Order, OrderItem, AuditLog (@Version on all)
├── event/          OrderPlacedEvent → StockUpdateListener + AuditLogListener
├── exception/      ResourceNotFoundException, InsufficientStockException,
│                   DuplicateResourceException, GlobalExceptionHandler (RFC 7807)
├── repository/     UserRepository, ProductRepository, OrderRepository,
│                   OrderItemRepository, RoleRepository, AuditLogRepository
└── service/
    ├── AdminService, OrderService, ProductService, UserService,
    │   ProfileService, CustomUserDetailsService
    └── pricing/    PricingStrategy (interface), StandardPricingStrategy,
                    MemberPricingStrategy, PricingContext
```

### Design Patterns

| Pattern | Location | What it solves |
|---------|----------|---------------|
| **Strategy** | `service/pricing/` | Swap pricing algorithms (standard / 5% member discount) without modifying `OrderService` |
| **Observer** | `event/` | `OrderPlacedEvent` decouples audit logging and stock update from order placement — zero coupling |
| **Repository** | All `*Repository` interfaces | Isolates data access; targeted `JOIN FETCH` prevents N+1 queries |
| **Proxy (AOP)** | `@Transactional`, `@Cacheable` | Spring CGLIB proxies; `readOnly=true` skips Hibernate dirty-checking on reads |
| **Chain of Responsibility** | Security filter chain + `RateLimitFilter` | Sequential request gate-checks; each filter short-circuits or passes along |

---

## ER Diagram

```
┌──────────────┐      M:M      ┌─────────────┐
│    users     │◄─────────────►│    roles    │
│──────────────│  via          │─────────────│
│ id (PK)      │  user_roles   │ id (PK)     │
│ username     │               │ name        │
│ email        │               │ ADMIN       │
│ password     │               │ SELLER      │
│ is_active    │               │ BUYER       │
│ version      │               └─────────────┘
└──────┬───────┘
       │ 1 (seller_id)              1 (buyer_id)
       ▼ M                          ▼ M
┌──────────────┐           ┌──────────────────┐
│   products   │           │     orders       │
│──────────────│           │──────────────────│
│ id (PK)      │           │ id (PK)          │
│ name         │           │ buyer_id (FK)    │
│ description  │           │ status           │
│ category IDX │           │ PENDING          │
│ price        │           │ CONFIRMED        │
│ stock        │           │ SHIPPED          │
│ is_available │           │ total_amount     │
│ seller_id FK │           │ version          │
│ version      │           │ created_at IDX   │
└──────┬───────┘           └────────┬─────────┘
       │ M:1                         │ 1
       │                             ▼ M
       │                   ┌──────────────────┐
       └──────────────────►│   order_items    │
           product_id FK   │──────────────────│
                           │ order_id (FK)    │
                           │ product_id (FK)  │
                           │ quantity         │
                           │ unit_price ◄─── snapshot at purchase time
                           └──────────────────┘

┌──────────────────────────────────────────┐
│  audit_logs  (written on every order)    │
│  action · performed_by · details · ts    │
└──────────────────────────────────────────┘
```

**Key relationships:** User ↔ Role (M:M), User → Product (1:M seller), User → Order (1:M buyer), Order → OrderItem (1:M, cascade ALL), OrderItem → Product (M:1 snapshot).

---

## Production Features

Features that go beyond the course baseline and reflect real engineering practice:

| Feature | Implementation | Why it matters |
|---------|---------------|----------------|
| **Token-bucket rate limiting** | Bucket4j, 20 req/min/IP on login, register, orders | Prevents brute-force and order-flood DoS |
| **Reverse-proxy IP extraction** | `X-Forwarded-For` header parsing in `RateLimitFilter` | Without this, all users share one bucket behind Render's proxy |
| **Pessimistic DB locking** | `PESSIMISTIC_WRITE` on product SELECT in `placeOrder()` | Prevents TOCTOU stock overselling under concurrent orders |
| **Optimistic locking** | `@Version` on `User`, `Product`, `Order` | Detects concurrent edit conflicts on non-hot-path writes |
| **RFC 7807 error format** | `ProblemDetail` in `GlobalExceptionHandler` | Industry-standard `application/problem+json`; machine-readable error types |
| **Price snapshot** | `unit_price` stored in `OrderItem` | Historical order totals are immutable; seller price changes don't alter past orders |
| **JOIN FETCH / EntityGraph** | Targeted JPQL queries in `OrderRepository` | Eliminates N+1 queries on order list and detail views |
| **`readOnly` transactions** | `@Transactional(readOnly=true)` on all reads | Skips Hibernate dirty-checking; signals read-replica routing capability |
| **Security headers** | CSP + Referrer-Policy in `SecurityConfig` | Reduces XSS surface; prevents URL leakage to third parties |
| **Actuator access control** | `/actuator/health` public; rest requires ADMIN | Avoids internal state exposure (common misconfiguration) |
| **ADMIN self-assign prevention** | `RegisterRequest.AllowedRole` enum: BUYER/SELLER only | Type-system enforcement — impossible to pass ADMIN at registration |
| **Audit log** | `AuditLogListener` on every order via Spring Events | Immutable record of all orders; zero coupling to `OrderService` |

---

## Quick Start

### Prerequisites

- Java 17
- Maven 3.6+
- PostgreSQL 15 (for local Maven run only — Docker Compose includes it)

### Option A — Docker Compose (recommended)

```bash
git clone https://github.com/Shakhoyat/ShopEase-SpringBoot
cd ShopEase-SpringBoot

# (Optional) set known seed passwords
export SEED_ADMIN_PASSWORD=admin123
export SEED_SELLER_PASSWORD=seller123
export SEED_BUYER_PASSWORD=buyer123

docker compose up --build
# App at http://localhost:8080
# PostgreSQL health-checked before app starts; DataInitializer seeds demo data on first run
```

### Option B — Maven

```bash
git clone https://github.com/Shakhoyat/ShopEase-SpringBoot
cd ShopEase-SpringBoot

# Create the database
psql -U postgres -c "CREATE DATABASE shopease;"

./mvnw spring-boot:run
# App at http://localhost:8080
```

### Demo Accounts

Set these environment variables before first run to get known login credentials:

| Role | Username | Env var | Default login |
|------|----------|---------|--------------|
| ADMIN | `admin` | `SEED_ADMIN_PASSWORD` | see startup logs if not set |
| SELLER | `techstore` | `SEED_SELLER_PASSWORD` | |
| SELLER | `fashionhub` | `SEED_SELLER_PASSWORD` | |
| BUYER | `buyer1` | `SEED_BUYER_PASSWORD` | |

If env vars are not set, random passwords are generated and logged once at startup.

---

## API Reference

All REST endpoints are under `/api/v1/`. Authentication uses Spring Security sessions — login at `/login`, then pass the session cookie with subsequent requests.

### Products

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `GET` | `/api/v1/products` | Public | List products — paginated, searchable, filterable |
| `GET` | `/api/v1/products/{id}` | Public | Get single product |
| `POST` | `/api/v1/products` | SELLER | Create product |
| `PUT` | `/api/v1/products/{id}` | SELLER (owner) | Update product |
| `DELETE` | `/api/v1/products/{id}` | SELLER (owner) | Delete product |

Query params for `GET /api/v1/products`: `page`, `size`, `search`, `category`, `sort`

### Orders

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `POST` | `/api/v1/orders` | BUYER | Place new order (rate-limited) |
| `GET` | `/api/v1/orders` | Authenticated | My orders, paginated |
| `GET` | `/api/v1/orders/{id}` | Authenticated | Get single order (ownership enforced; ADMIN sees all) |
| `PATCH` | `/api/v1/orders/{id}/status` | ADMIN / SELLER | Update status |

Status flow: `PENDING` → `CONFIRMED` → `SHIPPED`

### Admin

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `GET` | `/api/v1/admin/users` | ADMIN | List all users, paginated |
| `PATCH` | `/api/v1/admin/users/{id}/toggle` | ADMIN | Enable / disable user |
| `GET` | `/api/v1/admin/stats` | ADMIN | Platform statistics |

### Error Responses (RFC 7807 Problem Detail)

All API errors return `Content-Type: application/problem+json`:

```json
{
  "type": "https://shopease.example.com/problems/not-found",
  "title": "Resource Not Found",
  "status": 404,
  "detail": "Product with id 99 not found",
  "timestamp": "2026-04-03T10:15:30Z"
}
```

### Example cURL

```bash
# 1. Login (saves session cookie)
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "username=buyer1&password=buyer123" \
  -c cookies.txt -L

# 2. Place an order
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{"items":[{"productId":1,"quantity":2}]}'

# 3. Admin stats
curl http://localhost:8080/api/v1/admin/stats -b admin-cookies.txt
```

---

## Security

| Control | Implementation | Detail |
|---------|---------------|--------|
| Password hashing | BCrypt | Default cost factor; rainbow tables ineffective due to per-hash salt |
| URL-level RBAC | `SecurityConfig.filterChain()` | `/admin/**` → ADMIN; `/seller/**` → ADMIN or SELLER; `/orders/**` → BUYER |
| Method-level RBAC | `@PreAuthorize` | Order status update: ADMIN or SELLER only |
| Self-assign prevention | `RegisterRequest.AllowedRole` enum | BUYER / SELLER only — ADMIN excluded at the type level |
| Rate limiting | Bucket4j token bucket | 20 req/min/IP on `/login`, `/register`, `/api/v1/orders/**` |
| Proxy-aware IP | `X-Forwarded-For` extraction | Correct per-client limiting behind Render's reverse proxy |
| CSRF | Enabled for MVC; disabled for `api/v1/**` | Session-based forms protected; stateless REST exempt |
| Security headers | CSP + Referrer-Policy | Mitigates XSS; prevents URL leakage to third parties |
| Actuator exposure | `/actuator/health` public; rest requires ADMIN | Prevents internal state leakage |
| No hardcoded secrets | All credentials via env vars | `.env` gitignored; seed passwords via `SEED_*_PASSWORD` env vars |

---

## Testing

```bash
# All tests (uses H2 in-memory — no PostgreSQL needed)
./mvnw test

# Single class
./mvnw test -Dtest=OrderServiceTest

# Integration tests only
./mvnw test -Dtest="*IntegrationTest"

# Full verify (runs tests against real Postgres if available)
./mvnw verify
```

**156 tests across 25+ test classes:**

| Layer | Strategy | Examples |
|-------|----------|---------|
| Service (unit) | JUnit 5 + Mockito | `OrderServiceTest`, `ProductServiceTest`, `PricingStrategyTest` |
| Controller (slice) | `@WebMvcTest` + MockMvc | `AdminControllerTest`, `ProductControllerIT`, `AuthControllerIT` |
| Integration | `@SpringBootTest` + H2 | `OrderFlowIntegrationTest`, `ProductApiIntegrationTest`, `UserRegistrationIntegrationTest` |

---

## CI/CD Pipeline

[![CI Pipeline](docs/screenshots/29.png)](https://github.com/Shakhoyat/ShopEase-SpringBoot/actions/workflows/ci.yml)

> **119 workflow runs — all green** · [View on GitHub Actions →](https://github.com/Shakhoyat/ShopEase-SpringBoot/actions)

```
Push to any branch
        |
        v
+-------------------------------------------------+
|  test  (GitHub Actions)                         |
|  - Spin up postgres:15-alpine service container |
|  - mvn verify  (unit + slice + integration)     |
+-------------------------------------------------+
                  | on success
                  v
        +------------------------------+
        |  docker-build                |
        |  - docker build -t shopease  |
        |  (smoke-tests the image)     |
        +------------------------------+
```

Render auto-deploys from `main` via a deploy hook — no separate deploy job in CI.

**Branch strategy:**
- `main` — protected; direct push disabled; merges via PR from `develop`
- `develop` — integration branch; all features merge here first
- `feature/<username>/<description>` — one logical change per branch

Every merge to `main` automatically triggers a Render redeploy via GitHub deploy hook.

---

## Deployment (Render)

Render is connected to this GitHub repository. Every push to `main` triggers an automatic redeploy via Render's deploy hook (no `render.yaml` needed — the service is configured in the Render dashboard).

**Required environment variables (set in Render Dashboard → Environment):**

| Variable | Source | Notes |
|----------|--------|-------|
| `DATABASE_URL` | Render managed PostgreSQL | Format: `postgresql://user:pass@host/dbname` — parsed by `DataSourceConfig` |
| `SPRING_PROFILES_ACTIVE` | Manual | Set to `prod` |
| `SEED_ADMIN_PASSWORD` | Manual | Strong unique value; hashed at startup |
| `SEED_SELLER_PASSWORD` | Manual | Strong unique value |
| `SEED_BUYER_PASSWORD` | Manual | Strong unique value |
| `HIKARI_MAX_POOL_SIZE` | Optional | Default `20` in prod profile |

**Health check:** Render pings `GET /actuator/health` every 30 s. Returns `{"status":"UP"}` when the application and database connection are healthy.

```bash
# Manual redeploy trigger
curl -X POST "$RENDER_DEPLOY_HOOK"
```

---

## Configuration Reference

All environment variables have safe local defaults. Never commit real credentials.

| Env var                  | Dev default                                        | Required in prod |
|--------------------------|-----------------------------------------------------|------------------|
| `DATABASE_URL`           | parsed from `spring.datasource.*` in `application.yml` | YES (Render provides) |
| `PORT`                   | `8080`                                              | NO               |
| `HIKARI_MAX_POOL_SIZE`   | `10` (dev) / `20` (prod)                            | NO               |
| `HIKARI_MIN_IDLE`        | `2` (dev) / `5` (prod)                              | NO               |
| `SEED_ADMIN_PASSWORD`    | random nanotime suffix if unset                     | YES              |
| `SEED_SELLER_PASSWORD`   | random nanotime suffix if unset                     | YES              |
| `SEED_BUYER_PASSWORD`    | random nanotime suffix if unset                     | YES              |
| `SPRING_PROFILES_ACTIVE` | (none = dev)                                        | set to `prod`    |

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
