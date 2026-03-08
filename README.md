# ShopEase — Mini Marketplace

A full-stack mini marketplace web application built with **Spring Boot 4**, **Thymeleaf**, **PostgreSQL**, and **Spring Security**. Supports three roles: **Admin**, **Seller**, and **Buyer**.

> **Live URL:** _https://shopease-springboot.onrender.com_ (update after Render deployment)
>
> **GitHub:** _https://github.com/Shakhoyat/ShopEase-SpringBoot_

---

## Quick Start

```bash
# Windows PowerShell
.\run.ps1 up          # build & start everything (Docker)
.\run.ps1 down        # stop
.\run.ps1 test        # run all 125 tests
.\run.ps1 help        # list all commands

# Linux / macOS / WSL
make up               # build & start everything (Docker)
make down             # stop
make test             # run all 125 tests
make help             # list all commands
```

App available at **http://localhost:8080** after `up`.

---

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [ER Diagram](#er-diagram)
- [API Endpoints](#api-endpoints)
- [Tech Stack](#tech-stack)
- [Quick Start / Commands](#quick-start)
- [Run Locally](#run-locally)
- [Docker](#docker)
- [CI/CD Pipeline](#cicd-pipeline)
- [Testing](#testing)
- [Team](#team)

---

## Features

| Role | Capabilities |
|------|-------------|
| **Buyer** | Browse products, search/filter, place orders, view order history, profile |
| **Seller** | Product CRUD (create, read, update, delete), seller dashboard with stats, manage orders |
| **Admin** | User management (toggle active), order management, dashboard with KPIs, audit logs |

- **Spring Security** with BCrypt password encryption and role-based access control
- **Event-driven architecture** — order placement triggers stock updates and audit logging
- **Strategy Pattern** — extensible pricing (Standard, Member discount)
- **REST API** alongside server-rendered Thymeleaf views

---

## Architecture

```
┌──────────────┐     ┌──────────────────────────────────────────────────┐
│   Browser    │────▶│                Spring Boot App                   │
│  (Thymeleaf) │     │                                                  │
└──────────────┘     │  ┌────────────┐  ┌───────────┐  ┌────────────┐  │
                     │  │ Controllers│─▶│  Services  │─▶│Repositories│  │
┌──────────────┐     │  │ (MVC+REST) │  │ (Business) │  │   (JPA)    │  │
│  REST Client │────▶│  └────────────┘  └───────────┘  └────────────┘  │
│  (JSON API)  │     │        │               │               │        │
└──────────────┘     │        ▼               ▼               ▼        │
                     │  ┌──────────┐   ┌───────────┐   ┌────────────┐  │
                     │  │   DTOs   │   │  Events   │   │ PostgreSQL │  │
                     │  └──────────┘   │ (Observer) │   │  Database  │  │
                     │                 └───────────┘   └────────────┘  │
                     │  ┌──────────────────────────────────────────┐   │
                     │  │         Spring Security (RBAC)           │   │
                     │  │    BCrypt · URL rules · @PreAuthorize    │   │
                     │  └──────────────────────────────────────────┘   │
                     └──────────────────────────────────────────────────┘
```

**Layered Architecture:** Controller → Service → Repository → Database

**Design Patterns:**
- **Strategy Pattern** — `PricingContext` resolves pricing strategy at runtime
- **Observer Pattern** — `OrderPlacedEvent` decouples stock/audit side-effects
- **DAO Pattern** — Spring Data JPA repositories

---

## ER Diagram

```
┌──────────┐       ┌─────────────┐       ┌──────────┐
│  users   │──M:M──│ user_roles  │──M:1──│  roles   │
│──────────│       │─────────────│       │──────────│
│ id (PK)  │       │ user_id(FK) │       │ id (PK)  │
│ username │       │ role_id(FK) │       │ name     │
│ email    │       └─────────────┘       └──────────┘
│ password │
│ is_active│
│ createdAt│
└──────────┘
     │ 1:M                    │ 1:M
     ▼                        ▼
┌──────────┐           ┌──────────┐
│ products │           │  orders  │
│──────────│           │──────────│
│ id (PK)  │           │ id (PK)  │
│ name     │           │ buyer_id │
│ desc     │           │ status   │
│ category │           │ total_amt│
│ price    │           │ createdAt│
│ stock    │           └──────────┘
│ available│                │ 1:M
│seller_id │                ▼
│ createdAt│         ┌─────────────┐
└──────────┘         │ order_items │
      ▲              │─────────────│
      │              │ id (PK)     │
      └──── M:1 ─────│ order_id    │
                     │ product_id  │
                     │ quantity    │
                     │ unit_price  │
                     └─────────────┘

┌─────────────┐
│ audit_logs  │
│─────────────│
│ id (PK)     │
│ action      │
│ performedBy │
│ details     │
│ createdAt   │
└─────────────┘
```

**Tables:** users, roles, user_roles, products, orders, order_items, audit_logs (7 total)

---

## API Endpoints

### Thymeleaf (Server-Rendered) Endpoints

| Method | Path | Role | Description |
|--------|------|------|-------------|
| GET | `/` | Public | Home page with featured products |
| GET | `/login` | Public | Login form |
| GET | `/register` | Public | Registration form |
| POST | `/register` | Public | Register new user |
| GET | `/products` | Authenticated | Product listing with search/filter |
| GET | `/products/{id}` | Authenticated | Product detail page |
| POST | `/orders` | BUYER | Place an order |
| GET | `/orders/{id}/confirm` | BUYER | Order confirmation |
| GET | `/my-orders` | BUYER | Buyer's order history |
| GET | `/orders/{id}` | BUYER | Order detail |
| GET | `/seller/products` | SELLER | Seller's product dashboard |
| POST | `/seller/products` | SELLER | Create product |
| GET | `/seller/products/{id}/edit` | SELLER | Edit product form |
| POST | `/seller/products/{id}/edit` | SELLER | Update product |
| POST | `/seller/products/{id}/delete` | SELLER | Delete product |
| GET | `/seller/orders` | SELLER | Seller's orders |
| POST | `/seller/orders/{id}/status` | SELLER | Update order status |
| GET | `/admin` | ADMIN | Admin dashboard |
| GET | `/admin/users` | ADMIN | User management |
| POST | `/admin/users/{id}/toggle` | ADMIN | Toggle user active status |
| GET | `/admin/orders` | ADMIN | All orders |
| POST | `/admin/orders/{id}/status` | ADMIN | Update order status |
| GET | `/profile` | Authenticated | User profile |

### REST API Endpoints (JSON)

| Method | Path | Role | Status Codes | Description |
|--------|------|------|-------------|-------------|
| GET | `/api/products` | Authenticated | 200 | List products (paginated) |
| GET | `/api/products/{id}` | Authenticated | 200, 404 | Get product by ID |
| POST | `/api/products` | SELLER | 201, 400 | Create product |
| PUT | `/api/products/{id}` | SELLER | 200, 403, 404 | Update product |
| DELETE | `/api/products/{id}` | SELLER | 204, 403, 404 | Delete product |
| POST | `/api/orders` | BUYER | 201, 400 | Place order |
| GET | `/api/orders` | BUYER | 200 | Get my orders |
| GET | `/api/orders/{id}` | Any | 200, 404 | Get order by ID |
| PATCH | `/api/orders/{id}/status` | ADMIN/SELLER | 200, 404 | Update order status |
| GET | `/api/admin/users` | ADMIN | 200 | List all users |
| PATCH | `/api/admin/users/{id}/toggle` | ADMIN | 200, 404 | Toggle user status |
| GET | `/api/admin/stats` | ADMIN | 200 | Dashboard statistics |

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 4.0.3, Java 17 |
| Security | Spring Security 6, BCrypt |
| Database | PostgreSQL 15 |
| ORM | Spring Data JPA / Hibernate |
| Frontend | Thymeleaf, Tailwind CSS, Lucide Icons |
| Testing | JUnit 5, Mockito, MockMvc, H2 |
| Containerization | Docker, Docker Compose |
| CI/CD | GitHub Actions |
| Deployment | Render |

---

## Run Locally

### Prerequisites
- Java 17+
- Maven 3.9+
- PostgreSQL 15+ (or use Docker)

### Option 1: With Docker (Recommended)

```bash
docker compose up --build
```

The app will be available at **http://localhost:8080**.

### Option 2: Without Docker

1. Create a PostgreSQL database:
   ```sql
   CREATE DATABASE shopease;
   ```

2. Set environment variables:
   ```bash
   export DB_URL=jdbc:postgresql://localhost:5432/shopease
   export DB_USER=postgres
   export DB_PASS=your_password
   ```

3. Build and run:
   ```bash
   ./mvnw spring-boot:run
   ```

### Default Accounts (seeded on first startup)

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |
| techstore | seller123 | SELLER |
| fashionhub | seller123 | SELLER |
| buyer1 | buyer123 | BUYER |

---

## Docker

### Dockerfile

Multi-stage build for minimal image size:
- **Stage 1:** Maven builder compiles the JAR
- **Stage 2:** JRE-only runtime (~200MB)

### docker-compose.yml

Starts both PostgreSQL and the Spring Boot app:

```powershell
# Windows (run.ps1 shortcuts)
.\run.ps1 up           # build & start (detached)
.\run.ps1 run          # start + stream logs
.\run.ps1 down         # stop (keep data)
.\run.ps1 clean        # stop + delete DB volume
.\run.ps1 restart      # stop → start
.\run.ps1 logs         # tail all logs
.\run.ps1 logs-app     # tail app logs only
.\run.ps1 db-shell     # open psql in container
.\run.ps1 db-reset     # wipe DB and restart
```

```bash
# Linux / macOS / WSL (Makefile shortcuts)
make up                # build & start (detached)
make run               # start + stream logs
make down              # stop (keep data)
make clean             # stop + delete DB volume
make restart           # stop → start
make logs              # tail all logs
make logs-app          # tail app logs only
make db-shell          # open psql in container
make db-reset          # wipe DB and restart
```

Environment variables are read from `.env` (not committed to git).

---

## CI/CD Pipeline

**File:** `.github/workflows/ci.yml`

```
Push / PR
    │
    ▼
┌──────────────────┐
│ Build & Test      │
│ • Unit tests      │
│ • Integration     │
│ • Template check  │
│ • RBAC validation │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ Docker Build      │
│ • Build image     │
│ • Compose up      │
│ • Health check    │
└────────┬─────────┘
         │ (main branch only)
         ▼
┌──────────────────┐
│ Deploy to Render  │
│ • Deploy hook     │
└──────────────────┘
```

**Triggers:** Push to `main`, `develop`, `feature/**`; PRs to `main`, `develop`

**Branch protection:** `main` requires PR with 1 approval + passing CI status checks before merge.

---

## Testing

| Category | Count | Framework |
|----------|-------|-----------|
| Unit tests (Service layer) | 37+ | JUnit 5, Mockito |
| Controller tests (Web layer) | 80+ | MockMvc, @WebMvcTest |
| Integration tests (Full stack) | 11+ | @SpringBootTest, H2 |
| **Total** | **130+** | |

Run all tests:

```bash
./mvnw test
```

Run with coverage:

```bash
./mvnw verify
```

---

## Team

| Member | GitHub | Contributions |
|--------|--------|---------------|
| Shakhoyat | @Shakhoyat | Backend, Services, DTOs, Testing, Docker, CI/CD |
| Jony | @Jony | Controllers, Views, UI/UX, Admin, Templates |
