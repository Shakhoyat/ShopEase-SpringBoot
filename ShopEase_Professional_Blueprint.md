# ShopEase Mini Marketplace — Professional Execution Blueprint
### CSE 3220 — Software Engineering & Project Management Laboratory
**Team:** skt & jony | **Stack:** Spring Boot 3 · Thymeleaf · PostgreSQL · Docker · GitHub Actions · Render  
**Version:** 2.0 | Industry-Grade Submission

---

## Table of Contents
1. [Project Overview & Scope](#section-1)
2. [GitHub & Version Control Strategy](#section-2)
3. [Task Ownership & Role Mapping](#section-3)
4. [CI/CD Pipeline & DevOps Practices](#section-4)
5. [Testing Strategy](#section-5)
6. [Design Patterns](#section-6)
7. [1-Week Sprint Execution Calendar](#section-7)
8. [System Architecture & Database Design](#section-8)
9. [Pre-Submission Evaluation Checklist](#section-9)
10. [Viva Preparation Cheat Sheet](#section-10)
11. [Risk Register & Mitigations](#section-11)
12. [Professional Standards Summary](#section-12)

---

## Section 1 — Project Overview & Scope <a name="section-1"></a>

### 1.1 Theme & Justification

ShopEase is a Mini Marketplace web application. The theme was selected because it provides a natural mapping to all three mandatory roles (ADMIN, SELLER, BUYER), exercises all required JPA relationship types (1:M, M:M), and is fully demonstrable within the 5-minute viva window.

### 1.2 Business Domain Summary

| Actor | Core Capability | Key Entities Touched |
|-------|----------------|----------------------|
| SELLER | List products with price and stock; manage own inventory | Product, OrderItem |
| BUYER | Browse catalogue, place orders, view order history | Order, OrderItem, Product |
| ADMIN | Manage all users, activate/deactivate sellers, view all orders | User, Role, Order |

### 1.3 Technology Stack

| Layer | Technology | Justification |
|-------|-----------|---------------|
| Backend Framework | Spring Boot 3.x | Industry standard; built-in DI, auto-configuration |
| Presentation | Thymeleaf + Bootstrap 5 | Server-side rendering; Thymeleaf Security dialect for role-aware UI |
| Persistence | Spring Data JPA + PostgreSQL | Mature ORM; supports all required relationship types |
| Security | Spring Security 6 | Method-level + URL-level RBAC; BCrypt password hashing |
| Containerisation | Docker + Docker Compose | Reproducible dev & prod environments; rubric requirement |
| CI/CD | GitHub Actions | Native GitHub integration; free for public repos; rubric requirement |
| Deployment | Render.com | Git-push triggered deploys; supports Docker; free tier |

---

## Section 2 — GitHub & Version Control Strategy <a name="section-2"></a>

### 2.1 Branching Model

Three branch tiers are maintained throughout the sprint:

| Branch | Purpose | Lifetime | Protected? |
|--------|---------|----------|------------|
| `main` | Production-ready code only. Every commit = a deployable release. | Permanent | Yes — PR + CI required |
| `develop` | Integration branch. All feature work merged here first and validated before promoting to `main`. | Permanent | Yes — CI required |
| `feature/<developer>/<task>` | Short-lived per-task branch. Created from `develop`, merged back to `develop` via PR. | 1–2 days | No (deleted after merge) |

### 2.2 Branch Naming Convention

All feature branches follow the pattern: `feature/<developer-id>/<kebab-case-description>`

| Developer | Task | Branch Name |
|-----------|------|-------------|
| skt | Spring Boot scaffold + entities | `feature/skt/scaffold` |
| jony | Docker + GitHub + CI skeleton | `feature/jony/infra-setup` |
| skt | UserService + ProductService + DTOs | `feature/skt/services-dtos` |
| jony | AuthController + ProductController + views | `feature/jony/controllers-views` |
| skt | OrderService + Strategy Pattern + 8 unit tests | `feature/skt/order-strategy-tests` |
| jony | OrderController + Buyer/Seller views + exceptions | `feature/jony/order-ui-exceptions` |
| skt | AdminService + 7 unit tests (total 15) | `feature/skt/admin-service-tests` |
| jony | Admin views + 3 integration tests + SecurityConfig | `feature/jony/admin-ui-security` |
| skt | Dockerfile + docker-compose local validation | `feature/skt/docker-local` |
| jony | GitHub Actions final + Render deploy + env vars | `feature/jony/ci-render-deploy` |

### 2.3 Branch Protection Rules

#### `main` branch
- Require at least **1 approving review** before merge (from the other developer)
- Require **status checks to pass** before merging: `ci / build-and-test` job must be green
- Require branches to be **up to date** before merging
- **Do not allow bypassing** the above settings — applies to administrators too
- **Restrict direct push** — not even the repo owner can push directly to `main`
- Require **linear history** (squash merges preferred)

#### `develop` branch
- Require status checks to pass: `ci / build-and-test` must be green
- At least 1 PR review recommended but not strictly enforced
- Direct push allowed only for trivial non-code changes (README typos) — must be documented in commit message

### 2.4 Pull Request Protocol

Every merge follows this lifecycle:

| PR # | From Branch | Into Branch | Trigger Day | Reviewer | Merge Method |
|------|------------|-------------|-------------|----------|--------------|
| PR-01 | `feature/skt/scaffold` | `develop` | Monday EOD | jony | Squash & merge |
| PR-02 | `feature/jony/infra-setup` | `develop` | Monday EOD | skt | Squash & merge |
| PR-03 | `feature/skt/services-dtos` | `develop` | Tuesday EOD | jony | Squash & merge |
| PR-04 | `feature/jony/controllers-views` | `develop` | Tuesday EOD | skt | Squash & merge |
| PR-05 | `feature/skt/order-strategy-tests` | `develop` | Wednesday EOD | jony | Squash & merge |
| PR-06 | `feature/jony/order-ui-exceptions` | `develop` | Wednesday EOD | skt | Squash & merge |
| PR-07 | `feature/skt/admin-service-tests` | `develop` | Thursday EOD | jony | Squash & merge |
| PR-08 | `feature/jony/admin-ui-security` | `develop` | Thursday EOD | skt | Squash & merge |
| PR-09 | `feature/skt/docker-local` | `develop` | Friday EOD | jony | Squash & merge |
| PR-10 | `feature/jony/ci-render-deploy` | `develop` | Friday EOD | skt | Squash & merge |
| **PR-11 (RELEASE)** | `develop` | `main` | Saturday | **Both — final sign-off** | Merge commit |

> **Note:** PR-11 is the sprint release PR. Both developers must review and approve before merge. This PR triggers automatic deployment to Render.

### 2.5 Commit Message Convention (Conventional Commits)

All commits must follow the [Conventional Commits](https://www.conventionalcommits.org/) specification.

```
<type>(<scope>): <imperative summary — max 72 chars>

[optional body: explain WHY, not what]

[optional footer: BREAKING CHANGE, Closes #issue]
```

| Type | When to Use | Example |
|------|------------|---------|
| `feat` | New feature or endpoint added | `feat(order): implement placeOrder with Strategy pricing` |
| `fix` | Bug fix in existing code | `fix(security): correct BUYER role URL pattern in SecurityConfig` |
| `test` | Adding or modifying tests | `test(order-service): add unit tests for placeOrder edge cases` |
| `refactor` | Code restructuring without behaviour change | `refactor(product): extract DTO mapping to ProductMapper` |
| `chore` | Build scripts, CI config, Docker files | `chore(ci): add Checkstyle quality gate to GitHub Actions` |
| `docs` | README, diagrams, comments only | `docs(readme): add architecture diagram and ER diagram` |
| `style` | Formatting, whitespace only | `style: apply Google Java Format to all service classes` |

**Scope** should reflect the module: `scaffold`, `infra`, `user`, `product`, `order`, `admin`, `security`, `docker`, `ci`, `docs`.

---

## Section 3 — Task Ownership & Role Mapping <a name="section-3"></a>

### 3.1 Developer Responsibility Matrix

| Day | skt Owns | jony Owns |
|-----|---------|----------|
| Monday | Spring Boot scaffold, JPA entities (User, Role, Product, Order, OrderItem), DataInitializer, `application.yml`, SecurityConfig skeleton | GitHub repo creation, branch protection rules, multi-stage Dockerfile, `docker-compose.yml` with healthcheck, `ci.yml` skeleton, `.gitignore` |
| Tuesday | UserService, ProductService, all DTOs (Request/Response), CustomUserDetailsService, PasswordEncoder bean, validation annotations | AuthController (register/login/logout), ProductController (list/detail), SellerController, 9 Thymeleaf templates, GlobalExceptionHandler |
| Wednesday | OrderService (placeOrder, getMyOrders, updateStatus), Strategy Pattern (PricingStrategy interface + 2 implementations + PricingContext), Spring Event (OrderPlacedEvent + StockUpdateListener), 8 unit tests | OrderController, Buyer/Seller order views, AuditLogListener, review PR-05 |
| Thursday | AdminService (listUsers, toggleUserStatus, listAllOrders), `@PreAuthorize` annotations, 7 additional unit tests (total ≥ 15) | Admin views (users.html, orders.html), 3 integration tests (AuthControllerIT, ProductControllerIT, OrderControllerIT), SecurityConfig URL hardening |
| Friday | Final Dockerfile validation, `docker compose up --build` full local test, verify all 3 roles via Docker env | GitHub Actions final workflow, Render service config, environment variables in Render dashboard, first production deploy |
| Saturday | Full code review pass, fix CI failures, verify surefire report shows ≥ 15 unit + 3 integration tests | README.md complete (architecture diagram, ER diagram, API table, local run instructions, CI/CD paragraph) |
| Sunday | Final demo run-through, viva Q&A rehearsal | Tag `v1.0.0` release, submit repo URL + live Render URL |

### 3.2 Feature Branch → PR Responsibility Map

| Branch | Owner (Author) | Reviewer (Approver) | Key Deliverable |
|--------|--------------|--------------------|-----------------| 
| `feature/skt/scaffold` | skt | jony | All JPA entities compile; DataInitializer seeds DB; app starts |
| `feature/jony/infra-setup` | jony | skt | CI green; `docker compose up` works; branch protection active |
| `feature/skt/services-dtos` | skt | jony | UserService + ProductService compile; DTOs validated |
| `feature/jony/controllers-views` | jony | skt | `/register` and `/products` render; GlobalExceptionHandler active |
| `feature/skt/order-strategy-tests` | skt | jony | Order placed end-to-end; 8 unit tests green in CI |
| `feature/jony/order-ui-exceptions` | jony | skt | Buyer can place order via UI; 403/404 pages render |
| `feature/skt/admin-service-tests` | skt | jony | AdminService functional; total 15+ unit tests pass |
| `feature/jony/admin-ui-security` | jony | skt | 3 integration tests green; `/admin/**` returns 403 for BUYER |
| `feature/skt/docker-local` | skt | jony | `docker compose up --build`: app runs at `localhost:8080` |
| `feature/jony/ci-render-deploy` | jony | skt | Actions badge green; Render URL accessible |

> **Evaluator Note:** Squash commits on `develop` preserve one clean commit per task. The PR history on GitHub shows exactly who reviewed what and when — direct evidence of a professional Git workflow.

---

## Section 4 — CI/CD Pipeline & DevOps Practices <a name="section-4"></a>

### 4.1 Pipeline Architecture

```
On every push to feature/**, develop, main:

  ┌─────────────┐    ┌──────────────────────┐    ┌──────────────────┐
  │  CHECKOUT   │───▶│  BUILD (mvn compile) │───▶│  CHECKSTYLE LINT │
  └─────────────┘    └──────────────────────┘    └────────┬─────────┘
                                                           │
                      ┌────────────────────────┐           ▼
                      │  UNIT TESTS (Mockito)  │◀── postgres service
                      │  INTEGRATION TESTS     │    container spun up
                      │  (SpringBootTest/MVC)  │    automatically
                      └────────────┬───────────┘
                                   │
                      ┌────────────▼───────────┐
                      │  UPLOAD SUREFIRE REPORT│
                      └────────────────────────┘

On merge to main only:
  ┌──────────────────────────┐
  │  RENDER WEBHOOK TRIGGER  │──▶  Docker build ──▶  Deploy
  └──────────────────────────┘
```

### 4.2 Full `ci.yml`

```yaml
name: CI Pipeline

on:
  push:
    branches: [ main, develop, 'feature/**' ]
  pull_request:
    branches: [ main, develop ]

jobs:
  build-and-test:
    name: Build, Lint & Test
    runs-on: ubuntu-latest

    services:
      postgres:
        image: postgres:15-alpine
        env:
          POSTGRES_DB: shopease_test
          POSTGRES_USER: postgres
          POSTGRES_PASSWORD: postgres
        ports:
          - 5432:5432
        options: >-
          --health-cmd pg_isready
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up JDK 17 (Temurin)
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: 'maven'

      - name: Checkstyle — enforce coding standards
        run: mvn checkstyle:check -q

      - name: Build and run all tests
        run: mvn clean verify
        env:
          DB_URL:  jdbc:postgresql://localhost:5432/shopease_test
          DB_USER: postgres
          DB_PASS: postgres

      - name: Upload Surefire test report
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: surefire-reports
          path: target/surefire-reports/
```

### 4.3 When CI Runs & Merge Gate Conditions

| Event | CI Runs? | Must Pass Before Merge? |
|-------|---------|------------------------|
| Push to any `feature/**` branch | Yes — validates branch in isolation | No (informational) |
| PR opened/updated → `develop` | Yes — validates integration | Yes — `build-and-test` must be green |
| PR opened/updated → `main` | Yes — final production gate | Yes — `build-and-test` + 1 PR approval |
| Direct push to `develop` (emergency) | Yes — post-push check | N/A |
| Direct push to `main` | **Blocked by branch protection** | N/A — not permitted |

### 4.4 Deployment Workflow

#### Render Deployment via GitHub Webhook
- On GitHub → Settings → Webhooks, Render registers a webhook URL
- When PR-11 (`develop` → `main`) is merged, GitHub fires the webhook to Render
- Render clones `main`, runs `docker build` using the multi-stage Dockerfile
- The resulting image is deployed; environment variables are injected from the Render dashboard
- Render performs a zero-downtime rolling restart

#### Environment Variables & Secrets Management

| Variable | Set Where | Value in Production |
|----------|----------|---------------------|
| `DB_URL` | Render dashboard → Environment | Internal Render Postgres connection string |
| `DB_USER` | Render dashboard → Environment | Render-managed Postgres user |
| `DB_PASS` | Render dashboard → Environment | Render-managed Postgres password |
| `PORT` | Render auto-injects | Typically `10000` |
| `SPRING_PROFILES_ACTIVE` | Render dashboard → Environment | `prod` |

**Security rules:**
- No credentials in `application.yml`, `Dockerfile`, `docker-compose.yml`, or any committed file
- `.gitignore` excludes `.env` and `.env.local`
- GitHub Actions CI uses throwaway test credentials — acceptable for ephemeral test DB only
- Any Render deploy API key is stored in GitHub repository Secrets and referenced as `${{ secrets.RENDER_API_KEY }}`

---

## Section 5 — Testing Strategy <a name="section-5"></a>

### 5.1 Testing Philosophy

The strategy follows the **Test Pyramid**: a broad base of fast, isolated unit tests; a smaller middle tier of integration tests; manual verification at the top. Tests are the primary validation gate for every PR — not an afterthought.

### 5.2 Unit Tests — Service Layer (Minimum 15)

| Test Class | Author | # Tests | What Is Validated |
|-----------|--------|---------|-------------------|
| `UserServiceTest` | skt | 3 | register happy path; duplicate username throws `DuplicateResourceException`; invalid role throws exception |
| `ProductServiceTest` | skt | 3 | correct DTO returned; non-SELLER throws `AccessDeniedException`; `findAll` returns `Page<ProductResponse>` |
| `OrderServiceTest` | skt | 3 | total computed by `StandardPricingStrategy`; insufficient stock throws `InsufficientStockException`; `OrderPlacedEvent` published |
| `PricingStrategyTest` | skt | 3 | Standard: 3 × 100.00 = 300.00; Member: 3 × 100.00 × 0.95 = 285.00; `PricingContext` resolves correct strategy |
| `StockUpdateListenerTest` | skt | 2 | stock decremented by ordered quantity; `productRepo.save` called once per item |
| `AdminServiceTest` | skt | 1 | `toggleUserStatus` flips active flag and saves |

All unit tests use `@ExtendWith(MockitoExtension.class)`. Repository dependencies are mocked with `@Mock`. No Spring context is loaded — tests run in milliseconds.

### 5.3 Integration Tests — Controller Layer (Minimum 3)

| Test Class | Author | Scenarios Covered |
|-----------|--------|-------------------|
| `AuthControllerIT` | jony | `POST /register` → 302 redirect; valid login → session created; bad password → stays on login with error |
| `ProductControllerIT` | jony | `GET /products` → 200; `POST /seller/products` as SELLER → creates + redirects; same as BUYER → 403 |
| `OrderControllerIT` | jony | `POST /orders` as BUYER → order created; `GET /admin/orders` as BUYER → 403; as ADMIN → 200 |

All integration tests use `@SpringBootTest(webEnvironment = RANDOM_PORT)` with `@AutoConfigureMockMvc`. Test transactions roll back automatically via `@Transactional` on the test class.

### 5.4 How Testing Integrates with CI

- `mvn clean verify` in `ci.yml` runs Surefire (unit) and Failsafe (integration) plugins in one command
- A **real PostgreSQL container** is used in CI — not H2. This catches JPA dialect and constraint issues that H2 would mask
- Test results are uploaded as a GitHub Actions artifact and visible in the Actions tab — viva evidence
- If any test fails, the job exits non-zero and branch protection blocks the PR from merging
- The CI badge in the README reflects the current `develop` branch status in real time

> **Viva Ready:** `PricingStrategyTest` proves Strategy Pattern correctness with zero mocking. `StockUpdateListenerTest` uses `@RecordApplicationEvents` to assert Observer event propagation.

---

## Section 6 — Design Patterns <a name="section-6"></a>

### 6.1 Overview

| # | Pattern | Category | Where Applied |
|---|---------|---------|---------------|
| 1 | Strategy | Behavioural | `PricingService` — discount calculation per order |
| 2 | Observer (Spring Events) | Behavioural | `OrderService` publishes event; `StockUpdateListener` + `AuditLogListener` subscribe |
| 3 | Repository | Structural / Architectural | Spring Data JPA repositories as the single data-access abstraction |
| 4 | DTO (Data Transfer Object) | Structural | All controller inputs and service outputs; entities never cross layer boundaries |

---

### 6.2 Pattern 1 — Strategy (Behavioural)

#### Where It Is Used
The `PricingStrategy` interface is used inside `OrderService.placeOrder()` to calculate the order total. Two concrete strategies exist: `StandardPricingStrategy` (no discount) and `MemberPricingStrategy` (5% discount). `PricingContext` selects the appropriate strategy at runtime based on the buyer's profile.

```java
// PricingStrategy.java
public interface PricingStrategy {
    BigDecimal calculateFinalPrice(BigDecimal unitPrice, int quantity);
    String getStrategyName();
}

// StandardPricingStrategy.java
@Component("standardPricing")
public class StandardPricingStrategy implements PricingStrategy {
    @Override
    public BigDecimal calculateFinalPrice(BigDecimal unitPrice, int quantity) {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    @Override public String getStrategyName() { return "STANDARD"; }
}

// MemberPricingStrategy.java (5% loyalty discount)
@Component("memberPricing")
public class MemberPricingStrategy implements PricingStrategy {
    private static final BigDecimal DISCOUNT = new BigDecimal("0.95");
    @Override
    public BigDecimal calculateFinalPrice(BigDecimal unitPrice, int quantity) {
        return unitPrice.multiply(BigDecimal.valueOf(quantity))
                        .multiply(DISCOUNT)
                        .setScale(2, RoundingMode.HALF_UP);
    }
    @Override public String getStrategyName() { return "MEMBER_5PCT"; }
}

// PricingContext.java
@Service @RequiredArgsConstructor
public class PricingContext {
    @Qualifier("standardPricing") private final PricingStrategy standard;
    @Qualifier("memberPricing")   private final PricingStrategy member;

    public PricingStrategy resolve(User buyer) {
        // Extensible: check buyer tier, promo codes, etc.
        return standard;
    }
}
```

#### Why It Is Appropriate
- Pricing rules change frequently (promotions, loyalty tiers, seasonal sales). Without Strategy, every rule change requires modifying `OrderService` — violating the **Open/Closed Principle**.
- With Strategy, adding a new pricing rule means adding one class. `OrderService` is never touched.
- Each strategy is independently unit-testable with **zero mocking** — `PricingStrategyTest` calls `calculateFinalPrice()` directly.
- `PricingContext.resolve(buyer)` is the single decision point, extensible to inspect buyer tier or promotional codes without altering order logic.

#### SOLID Connection
**Open/Closed Principle:** `OrderService` is closed for modification, open for extension via new `PricingStrategy` implementations. **Single Responsibility:** each strategy class has exactly one job — implement one pricing algorithm.

---

### 6.3 Pattern 2 — Observer via Spring Application Events (Behavioural)

#### Where It Is Used
When `OrderService.placeOrder()` successfully persists an `Order`, it publishes an `OrderPlacedEvent` via Spring's `ApplicationEventPublisher`. Two independent listeners subscribe: `StockUpdateListener` decrements product stock; `AuditLogListener` records the event to an audit trail. Neither listener knows about the other, and `OrderService` knows nothing about either listener.

```java
// OrderPlacedEvent.java
public class OrderPlacedEvent extends ApplicationEvent {
    private final Order order;
    public OrderPlacedEvent(Object source, Order order) {
        super(source); this.order = order;
    }
    public Order getOrder() { return order; }
}

// OrderService.java — publishes the event
eventPublisher.publishEvent(new OrderPlacedEvent(this, saved));

// StockUpdateListener.java
@Component @RequiredArgsConstructor
public class StockUpdateListener {
    private final ProductRepository productRepo;

    @EventListener
    @Transactional
    public void onOrderPlaced(OrderPlacedEvent event) {
        event.getOrder().getItems().forEach(item -> {
            Product p = item.getProduct();
            p.setStock(p.getStock() - item.getQuantity());
            productRepo.save(p);
        });
    }
}
```

#### Why It Is Appropriate
- Order placement has side effects (stock decrement, audit logging) that are not the responsibility of `OrderService`. Placing them directly there would make it a God Class.
- Spring's IoC container wires listeners — no manual `Subject.addObserver()` bookkeeping, no `NullPointerException` risk.
- Adding a new side effect (e.g. email notification) requires only a new `@EventListener` class. `OrderService` is untouched.
- Testable with `@RecordApplicationEvents` — assert that `publishEvent` was called with the correct payload without starting a full `ApplicationContext`.

#### SOLID Connection
**Dependency Inversion Principle:** `OrderService` depends on the abstraction `ApplicationEventPublisher`, not on concrete listeners. **Open/Closed Principle:** new behaviours are added by new listener classes, not by modifying `OrderService`.

---

### 6.4 Pattern 3 — Repository (Structural / Architectural)

#### Where It Is Used
Every entity has a dedicated Spring Data JPA repository: `UserRepository`, `ProductRepository`, `OrderRepository`, `OrderItemRepository`, `RoleRepository`. All database interactions in the service layer go exclusively through these interfaces. No service holds an `EntityManager` directly.

#### Why It Is Appropriate
- Creates a clean abstraction boundary between the domain/service layer and the persistence mechanism. Services work with Java objects and method calls — no JPQL or SQL in service code.
- If the project migrated from PostgreSQL to MongoDB, only repository interfaces change — service code is untouched.
- In unit tests, repositories are replaced with Mockito mocks in one line.
- Spring Data JPA implements the pattern automatically from the interface definition — no boilerplate DAO classes, less code surface, fewer bugs.

#### SOLID Connection
**Dependency Inversion Principle:** services depend on the repository interface, not JPA implementation details. **Single Responsibility:** repositories own all data-access logic for their entity.

---

### 6.5 Pattern 4 — Data Transfer Object (Structural)

#### Where It Is Used
All data crossing layer boundaries moves via DTOs, never via JPA entity objects. Examples: `RegisterRequest` (registration input), `ProductCreateRequest` (product creation input), `ProductResponse` / `OrderResponse` (output DTOs rendered in Thymeleaf). Mapping happens inside the service layer.

#### Why It Is Appropriate
- Entities contain JPA proxies and bidirectional relationships that cause `LazyInitializationException` or infinite JSON recursion if serialised directly. DTOs are plain POJOs free of this risk.
- The DTO layer acts as an **anti-corruption boundary**: the API contract is decoupled from the database schema. A column rename does not break the controller layer.
- Input DTOs carry Bean Validation annotations (`@NotBlank`, `@Size`, `@Email`). Validation is handled declaratively with `@Valid` — no manual null-checks in service code.
- Critical for **security**: a `User` entity contains a hashed password. `UserResponse` DTO explicitly omits this field, preventing accidental exposure.

#### SOLID Connection
**Single Responsibility:** DTOs define the public contract of each use case independently of the persistence model. **Interface Segregation:** input DTOs expose only the fields needed for a given operation.

---

## Section 7 — Detailed 1-Week Sprint Execution Calendar <a name="section-7"></a>

### Step 1 — Monday: Project Scaffold & Repository Setup

---

#### STEP 1A — skt: Spring Boot Project + Entities + Security Skeleton

**Branch:** `feature/skt/scaffold`

**Tasks:**
1. Generate project at `start.spring.io` with: Spring Web, Spring Data JPA, Spring Security, Thymeleaf, Validation, Lombok, PostgreSQL Driver
2. Create entity classes: `User`, `Role`, `Product`, `Order`, `OrderItem`
3. Create `DataInitializer` — seeds roles and admin user on startup
4. Create skeleton `SecurityConfig` (permit-all temporarily, hardened Thursday)
5. Create `application.yml` with env-var placeholders

```yaml
# application.yml
spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/shopease}
    username: ${DB_USER:postgres}
    password: ${DB_PASS:postgres}
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
    database-platform: org.hibernate.dialect.PostgreSQLDialect
    show-sql: false
  thymeleaf:
    cache: false
server:
  port: ${PORT:8080}
```

```java
// User.java
@Entity @Table(name = "users")
@Data @NoArgsConstructor
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false, length = 50)
    private String username;
    @Column(unique = true, nullable = false, length = 100)
    private String email;
    @Column(nullable = false)
    private String password;
    @Column(name = "is_active")
    private boolean active = true;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();
}

// Role.java
@Entity @Table(name = "roles")
@Data @NoArgsConstructor @AllArgsConstructor
public class Role {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(unique = true, length = 20)
    private RoleName name;

    public enum RoleName { ADMIN, SELLER, BUYER }
}

// DataInitializer.java
@Component @RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {
    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    @Override
    public void run(ApplicationArguments args) {
        Arrays.stream(Role.RoleName.values()).forEach(n -> {
            if (!roleRepo.existsByName(n))
                roleRepo.save(new Role(null, n));
        });
        if (!userRepo.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@shopease.com");
            admin.setPassword(encoder.encode("admin123"));
            admin.setRoles(Set.of(roleRepo.findByName(Role.RoleName.ADMIN).orElseThrow()));
            userRepo.save(admin);
        }
    }
}
```

**Acceptance Criteria:**
- `mvn clean compile` → BUILD SUCCESS
- `mvn spring-boot:run` starts without error
- `roles` and `users` tables exist in DB with admin seeded

---

#### STEP 1B — jony: Docker + GitHub + CI Skeleton

**Branch:** `feature/jony/infra-setup`

**Tasks:**
1. Create GitHub repository `shopease`
2. Push initial commit on `main`, create `develop` branch
3. Configure branch protection: `main` requires 1 PR review + CI pass
4. Write `docker-compose.yml`, `Dockerfile`, `ci.yml`, `.gitignore`

```dockerfile
# Dockerfile
# Stage 1: Build
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

# Stage 2: Run (JRE only — ~200MB vs builder ~500MB)
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```yaml
# docker-compose.yml
version: '3.8'
services:
  db:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: shopease
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 10s
      timeout: 5s
      retries: 5

  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      DB_URL: jdbc:postgresql://db:5432/shopease
      DB_USER: postgres
      DB_PASS: postgres
    depends_on:
      db:
        condition: service_healthy
```

**Acceptance Criteria:**
- `docker compose up --build` starts app at `localhost:8080`
- GitHub Actions badge shows passing on `develop`
- Pushing directly to `main` is blocked

**Merge Strategy:** Both PR-01 and PR-02 go to `develop`. skt reviews jony's infra; jony reviews skt's scaffold. Merge with squash commit.

---

### Step 2 — Tuesday: Services, DTOs, Controllers, Views

---

#### STEP 2A — skt: UserService + ProductService + DTOs

**Branch:** `feature/skt/services-dtos`

**Tasks:**
1. `UserService`: `register()`, `findByUsername()`, `existsByEmail()`
2. `ProductService`: `createProduct()`, `findAll(Pageable)`, `findById()`, `deleteById()`
3. DTOs: `RegisterRequest`, `LoginRequest`, `ProductCreateRequest`, `ProductResponse`, `UserResponse`
4. `CustomUserDetailsService` implementing `UserDetailsService`

```java
// ProductService.java (excerpt)
@Service @RequiredArgsConstructor @Transactional
public class ProductService {
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    public ProductResponse createProduct(ProductCreateRequest req, String sellerUsername) {
        User seller = userRepo.findByUsername(sellerUsername)
            .orElseThrow(() -> new ResourceNotFoundException("Seller not found"));
        boolean isSeller = seller.getRoles().stream()
            .anyMatch(r -> r.getName() == Role.RoleName.SELLER);
        if (!isSeller) throw new AccessDeniedException("Only sellers can create products");

        Product product = new Product();
        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setPrice(req.getPrice());
        product.setStock(req.getStock());
        product.setSeller(seller);
        product.setAvailable(true);
        return toResponse(productRepo.save(product));
    }

    public Page<ProductResponse> findAll(Pageable pageable) {
        return productRepo.findByIsAvailableTrue(pageable).map(this::toResponse);
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(),
            p.getPrice(), p.getStock(), p.getSeller().getUsername());
    }
}
```

---

#### STEP 2B — jony: Controllers + Thymeleaf Views + GlobalExceptionHandler

**Branch:** `feature/jony/controllers-views`

**Tasks:**
1. `AuthController`: `GET/POST /register`, `GET/POST /login`, `GET /logout`
2. `ProductController`: `GET /products` (list), `GET /products/{id}` (detail)
3. `SellerController`: `GET /seller/products`, `POST /seller/products`, `DELETE /seller/products/{id}`
4. Thymeleaf templates: `login.html`, `register.html`, `products/list.html`, `products/detail.html`, `seller/products.html`
5. `GlobalExceptionHandler` (`@ControllerAdvice`)

```java
// GlobalExceptionHandler.java
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        return "error/404";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(Model model) {
        model.addAttribute("error", "You do not have permission to access this resource.");
        return "error/403";
    }
}
```

**Thymeleaf Template Structure:**
```
resources/templates/
  layout/base.html         (header nav, footer fragments)
  login.html
  register.html
  products/list.html
  products/detail.html
  seller/products.html
  admin/users.html
  admin/orders.html
  error/403.html
  error/404.html
```

---

### Step 3 — Wednesday: Order Management + Strategy Pattern + 8 Unit Tests

---

#### STEP 3A — skt: OrderService + Strategy Pattern + Spring Events + 8 Unit Tests

**Branch:** `feature/skt/order-strategy-tests`

**Tasks:**
1. `OrderService`: `placeOrder()`, `getMyOrders()`, `getOrderById()`, `updateStatus()`
2. Strategy Pattern: `PricingStrategy` interface + `StandardPricingStrategy` + `MemberPricingStrategy` + `PricingContext`
3. Spring Event: `OrderPlacedEvent` + `StockUpdateListener` + `AuditLogListener`
4. Write 8 unit tests

```java
// OrderService.java
@Service @RequiredArgsConstructor @Transactional
public class OrderService {
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;
    private final PricingContext pricingContext;
    private final ApplicationEventPublisher eventPublisher;

    public Order placeOrder(OrderCreateRequest req, String buyerUsername) {
        User buyer = userRepo.findByUsername(buyerUsername)
            .orElseThrow(() -> new ResourceNotFoundException("Buyer not found"));
        Product product = productRepo.findById(req.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (product.getStock() < req.getQuantity())
            throw new InsufficientStockException("Not enough stock");

        PricingStrategy strategy = pricingContext.resolve(buyer);
        BigDecimal total = strategy.calculateFinalPrice(product.getPrice(), req.getQuantity());

        Order order = new Order();
        order.setBuyer(buyer);
        order.setStatus(Order.Status.PENDING);
        order.setTotalAmount(total);

        OrderItem item = new OrderItem();
        item.setOrder(order); item.setProduct(product);
        item.setQuantity(req.getQuantity());
        item.setUnitPrice(product.getPrice());
        order.setItems(List.of(item));

        Order saved = orderRepo.save(order);
        eventPublisher.publishEvent(new OrderPlacedEvent(this, saved));
        return saved;
    }
}
```

**Unit Tests (8 tests):**

```java
// UserServiceTest.java (3 tests)
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository userRepo;
    @Mock RoleRepository roleRepo;
    @Mock PasswordEncoder encoder;
    @InjectMocks UserService userService;

    @Test void register_happyPath_savesUser() { /* ... */ }
    @Test void register_duplicateUsername_throwsDuplicateResourceException() { /* ... */ }
    @Test void register_invalidRole_throwsException() { /* ... */ }
}

// PricingStrategyTest.java (3 tests — no mocks needed)
class PricingStrategyTest {
    @Test void standard_threeItemsAt100_returns300() {
        BigDecimal result = new StandardPricingStrategy()
            .calculateFinalPrice(new BigDecimal("100.00"), 3);
        assertEquals(new BigDecimal("300.00"), result);
    }
    @Test void member_threeItemsAt100_returns285() {
        BigDecimal result = new MemberPricingStrategy()
            .calculateFinalPrice(new BigDecimal("100.00"), 3);
        assertEquals(new BigDecimal("285.00"), result);
    }
    @Test void pricingContext_regularBuyer_resolvesStandardStrategy() { /* ... */ }
}
```

---

#### STEP 3B — jony: OrderController + Buyer/Seller Views + AuditLogListener

**Branch:** `feature/jony/order-ui-exceptions`

**Tasks:**
1. `OrderController`: `POST /orders`, `GET /my-orders`, `GET /orders/{id}`
2. Views: `orders/confirm.html`, `orders/my-orders.html`, `orders/detail.html`
3. `AuditLogListener` subscribing to `OrderPlacedEvent`

---

### Step 4 — Thursday: Admin + Security Hardening + Remaining Tests

---

#### STEP 4A — skt: AdminService + 7 More Unit Tests (Total ≥ 15)

**Branch:** `feature/skt/admin-service-tests`

```java
// AdminService.java
@Service @RequiredArgsConstructor @Transactional
public class AdminService {
    private final UserRepository userRepo;
    private final OrderRepository orderRepo;

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> listAllUsers() {
        return userRepo.findAll().stream().map(this::toResponse).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void toggleUserStatus(Long userId) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(!user.isActive());
        userRepo.save(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<OrderResponse> listAllOrders() {
        return orderRepo.findAll().stream().map(this::toOrderResponse).toList();
    }
}
```

---

#### STEP 4B — jony: Admin Views + 3 Integration Tests + SecurityConfig Hardening

**Branch:** `feature/jony/admin-ui-security`

```java
// SecurityConfig.java (hardened)
@Configuration @EnableWebSecurity @EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/register", "/login", "/css/**", "/js/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/seller/**").hasAnyRole("ADMIN", "SELLER")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/products", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

// AuthControllerIT.java (integration test)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
class AuthControllerIT {
    @Autowired MockMvc mockMvc;

    @Test void register_validInput_redirectsToLogin() throws Exception {
        mockMvc.perform(post("/register")
                .param("username", "testbuyer")
                .param("email", "buyer@test.com")
                .param("password", "password123")
                .param("role", "BUYER")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?registered"));
    }

    @Test void adminEndpoint_asBuyer_returns403() throws Exception {
        mockMvc.perform(get("/admin/users").with(user("buyer").roles("BUYER")))
            .andExpect(status().isForbidden());
    }

    @Test void adminEndpoint_asAdmin_returns200() throws Exception {
        mockMvc.perform(get("/admin/users").with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk());
    }
}
```

---

### Step 5 — Friday: Docker Validation + CI Final + Render Deploy

---

#### STEP 5A — skt: Docker Local Validation

**Branch:** `feature/skt/docker-local`

```bash
# Full local validation sequence
docker compose down --volumes   # clean slate
docker compose up --build       # should start both db and app
# Verify:
# - localhost:8080 loads login page
# - Register as SELLER, list a product
# - Register as BUYER, place an order
# - Login as admin/admin123, view admin panel
docker compose logs app         # check for any errors
```

---

#### STEP 5B — jony: GitHub Actions Final + Render Deploy

**Branch:** `feature/jony/ci-render-deploy`

**Render Setup:**
1. Connect GitHub repo to Render
2. Create a new Web Service → select Docker runtime
3. Set environment variables in Render dashboard (DB_URL, DB_USER, DB_PASS from Render's managed Postgres)
4. Set deploy trigger to `main` branch only
5. Verify: merge PR-10 → CI green → Render auto-deploys → live URL accessible

---

### Steps 6 & 7 — Saturday & Sunday: Polish, Release, Submit

**Saturday:**
- Code review pass across all merged code
- Fix any CI failures
- Complete README with architecture + ER diagrams
- Open PR-11: `develop` → `main`
- Both developers review and approve PR-11
- Merge triggers Render production deploy

**Sunday:**
- Tag `v1.0.0` on `main`
- Verify live URL is up
- Submit repo URL + live URL
- Viva run-through using cheat sheet below

---

## Section 8 — System Architecture & Database Design <a name="section-8"></a>

### 8.1 Layered Architecture

```
┌────────────────────────────────────────────────────────────┐
│  Presentation Layer (Thymeleaf + Bootstrap 5)              │
│  login.html  register.html  products/list.html             │
│  seller/products.html  admin/users.html                    │
└──────────────────────┬─────────────────────────────────────┘
                       │ HTTP request/response
┌──────────────────────▼─────────────────────────────────────┐
│  Controller Layer (@Controller + @RestController)          │
│  AuthController  ProductController  OrderController        │
│  AdminController  SellerController                         │
│  [Zero business logic — delegates immediately to service]  │
└──────────────────────┬─────────────────────────────────────┘
                       │ Method calls (service interfaces)
┌──────────────────────▼─────────────────────────────────────┐
│  Service Layer — all business logic lives here             │
│  UserService  ProductService  OrderService  AdminService   │
│  PricingContext (Strategy)  EventListeners (Observer)      │
└──────────────────────┬─────────────────────────────────────┘
                       │ Spring Data JPA calls
┌──────────────────────▼─────────────────────────────────────┐
│  Repository Layer (Spring Data JPA interfaces)             │
│  UserRepository  ProductRepository  OrderRepository        │
│  OrderItemRepository  RoleRepository                       │
└──────────────────────┬─────────────────────────────────────┘
                       │ JDBC / Hibernate SQL
┌──────────────────────▼─────────────────────────────────────┐
│  PostgreSQL Database                                       │
│  users  roles  user_roles  products  orders  order_items   │
└────────────────────────────────────────────────────────────┘
```

### 8.2 Database Schema

```
users                           roles
─────────────────────          ──────────────────
id           BIGINT PK          id    BIGINT PK
username     VARCHAR(50) UNIQ   name  VARCHAR(20)  ADMIN|SELLER|BUYER
email        VARCHAR(100) UNIQ
password     VARCHAR(255)       user_roles (M:M join)
is_active    BOOLEAN            ─────────────────────
created_at   TIMESTAMP          user_id  FK → users
                                role_id  FK → roles

products                        orders
────────────────────────       ──────────────────────────
id           BIGINT PK         id           BIGINT PK
name         VARCHAR(100)      buyer_id     FK → users
description  TEXT              status       PENDING|CONFIRMED|SHIPPED
price        DECIMAL(10,2)     total_amount DECIMAL(10,2)
stock        INTEGER           created_at   TIMESTAMP
is_available BOOLEAN
seller_id    FK → users        order_items (1:M from orders)
created_at   TIMESTAMP         ──────────────────────────────
                               id          BIGINT PK
                               order_id    FK → orders
                               product_id  FK → products
                               quantity    INTEGER
                               unit_price  DECIMAL(10,2)
```

**Relationships:**
- `users` 1:M → `products` (seller)
- `users` 1:M → `orders` (buyer)
- `users` M:M → `roles` via `user_roles`
- `orders` 1:M → `order_items`
- `order_items` M:1 → `products`

---

## Section 9 — Pre-Submission Evaluation Checklist <a name="section-9"></a>

### Architecture & Code Quality (20 marks)

| Checkpoint | Mark Source | How to Verify |
|-----------|------------|---------------|
| 4-layer architecture: Controller → Service → Repository → DB | Layered arch (5) | Package structure in IDE; no repo imports in controllers |
| DTOs for all request/response — entities never in controllers | DTO usage (5) | `grep '@RestController' src/` — no `User`/`Product`/`Order` return type |
| `GlobalExceptionHandler` covering 404 and 403 | Exception handling (5) | Open `GlobalExceptionHandler.java`; demo a 404 URL |
| Clean naming: PascalCase classes, camelCase vars, no `temp`/`data`/`obj` | Clean code (5) | Quick scan on GitHub PR diff |

### Security & Role Management (15 marks)

| Checkpoint | Mark Source | How to Verify |
|-----------|------------|---------------|
| Spring Security with `SecurityFilterChain` (not deprecated `WebSecurityConfigurerAdapter`) | Security (5) | Open `SecurityConfig.java` |
| Passwords stored as BCrypt (`$2a$` prefix) | BCrypt (3) | `SELECT password FROM users WHERE username='admin'` |
| `/admin/**` returns 403 for BUYER and SELLER | Role access (7) | Integration test + live demo |
| `/seller/**` returns 403 for BUYER | Role access (7) | Integration test |
| `@PreAuthorize("hasRole('ADMIN')")` on `AdminService` | Method-level (7) | Open `AdminService.java` |

### Testing (15 marks)

| Checkpoint | Mark Source | How to Verify |
|-----------|------------|---------------|
| ≥ 15 unit tests with Mockito — service layer | Unit quality (7) | `mvn test`; count in `target/surefire-reports/` |
| ≥ 3 integration tests with MockMvc / `@SpringBootTest` | Integration (5) | `AuthControllerIT`, `ProductControllerIT`, `OrderControllerIT` |
| All tests pass in GitHub Actions CI | CI tests (3) | Actions tab → `build-and-test` → green |
| `PricingStrategyTest` validates Strategy Pattern | Unit quality (7) | Open `PricingStrategyTest.java` — zero mocks |
| `StockUpdateListenerTest` validates Observer Pattern | Unit quality (7) | `@RecordApplicationEvents` assertion |

### Docker (10 marks)

| Checkpoint | Mark Source | How to Verify |
|-----------|------------|---------------|
| Multi-stage `Dockerfile`: builder stage + JRE-only run stage | Dockerfile (4) | `cat Dockerfile` — must show `AS builder` and `FROM eclipse-temurin:17-jre` |
| `docker compose up --build` starts app with no manual steps | docker-compose (4) | Run from project root; confirm `localhost:8080` |
| Zero hardcoded credentials | Env config (2) | `grep -r 'password' src/main/resources/` → only `${DB_PASS}` |

### CI/CD & Git (15 marks)

| Checkpoint | Mark Source | How to Verify |
|-----------|------------|---------------|
| `main` branch protection: PR + CI required; no direct push | Branch protection (5) | GitHub → Settings → Branches → `main` rule |
| `git log main` shows only merge commits | Branch protection (5) | `git log --oneline main` — all entries are `Merge pull request #N` |
| `ci.yml` triggers on PR to `main`/`develop` AND feature pushes | Actions correct (5) | Actions tab — verify triggers |
| Auto-deploy on merge to `main` (Render webhook) | Auto deploy (5) | Render dashboard → Deploys — shows `Triggered by GitHub push to main` |
| Conventional commits throughout | Git quality | `git log --oneline` |

### Database (10 marks)

| Checkpoint | Mark Source | How to Verify |
|-----------|------------|---------------|
| 6 tables: users, roles, user_roles, products, orders, order_items | Relationships (10) | `\dt` in psql |
| M:M User ↔ Role via `user_roles` join table | Relationships (10) | ER diagram |
| 1:M User(seller) → Product | Relationships (10) | ER diagram |
| 1:M User(buyer) → Order → OrderItem M:1 Product | Relationships (10) | ER diagram |

### Deployment & Demo (10 marks)

| Checkpoint | Mark Source | How to Verify |
|-----------|------------|---------------|
| App runs on Render without error | Runs (5) | Open live URL |
| All 3 roles demonstrated in ≤ 5 minutes | Demo (5) | Demo script |
| Login works with seeded admin (`admin / admin123`) | Runs (5) | Live demo |
| Buyer places order → stock decrements (Observer effect) | Demo (5) | Before/after stock count |

---

## Section 10 — Viva Preparation Cheat Sheet <a name="section-10"></a>

**Q: Why Mini Marketplace?**
> Mini Marketplace cleanly maps to all three required roles with natural interactions. The product-order-user relationship exercises all required JPA relationship types (1:M, M:M) without artificial complexity. It is demonstrable in 5 minutes.

**Q: Explain your layered architecture.**
> The Controller receives HTTP requests and delegates immediately to the Service — no business logic in controllers. The Service contains all business rules: authorization checks, pricing, event publishing, DTO mapping. The Repository handles all JPA queries. This enforces Single Responsibility, makes each layer independently testable, and means a UI technology change does not require rewriting business logic.

**Q: Why Strategy Pattern for pricing?**
> Pricing rules change frequently — promotions, loyalty tiers, seasonal discounts. By defining `PricingStrategy` as an interface, `OrderService` is closed for modification but open for extension: adding a new pricing rule means adding one class, never modifying existing logic. This is the Open/Closed Principle. Each strategy is also independently unit-testable with zero mocking, which `PricingStrategyTest` demonstrates.

**Q: How is the Observer Pattern implemented and why Spring Events specifically?**
> `OrderService` publishes an `OrderPlacedEvent` via `ApplicationEventPublisher` when an order is persisted. `StockUpdateListener` and `AuditLogListener` subscribe via `@EventListener`. Manual observer interfaces would require `OrderService` to hold a list of concrete listeners — tight coupling. Spring Events use the IoC container: listeners self-register. Adding email notification requires only a new listener class — `OrderService` is never touched. This is the Dependency Inversion Principle.

**Q: Why Repository Pattern?**
> Spring Data JPA repositories create a clean abstraction between domain/service logic and persistence. Services call repository methods by domain concept without writing SQL. In unit tests, repositories are mocked in one annotation. If persistence technology changed, only repository interfaces change — service logic is insulated. Directly demonstrates Dependency Inversion Principle.

**Q: Why DTOs?**
> JPA entities carry Hibernate proxies, bidirectional relationship cycles that cause infinite recursion in JSON, and sensitive fields like hashed passwords. DTOs expose only what each use case requires, carry validation annotations, and act as an anti-corruption boundary: the database schema can be restructured without breaking the API contract.

**Q: Explain your CI/CD pipeline end-to-end.**
> Every push triggers GitHub Actions: checkout → JDK 17 setup → Checkstyle lint → `mvn clean verify` (unit + integration tests against a real PostgreSQL service container) → upload surefire report. A PR to `main` additionally requires one approving review. On merge to `main`, Render detects the push via webhook and triggers a Docker build using our multi-stage Dockerfile. The JRE-only production image is deployed with environment variables injected from the Render dashboard. Only tested, reviewed code reaches production.

**Q: Why multi-stage Dockerfile?**
> Stage 1 uses `maven:3.9.6-eclipse-temurin-17` to compile and package the JAR — approximately 500 MB. Stage 2 uses `eclipse-temurin:17-jre` — approximately 200 MB. The production image contains only the JRE and the JAR — no Maven, no source code, no build tools. This reduces image size, startup time, and the attack surface.

**Q: How did you handle credentials securely?**
> All credentials are injected via environment variables: `${DB_URL}`, `${DB_USER}`, `${DB_PASS}`. Nothing is hardcoded in `application.yml`, `Dockerfile`, or `docker-compose.yml`. On Render, credentials are set in the dashboard and injected at runtime. GitHub Actions CI uses throwaway test credentials — acceptable because that database is destroyed after the job.

**Q: Walk me through your Git branching strategy.**
> Three levels: `main` is production-only, protected with PR review and CI required — no direct push allowed even by the repo owner. `develop` is the integration branch where all features land after review. `feature/developer/description` branches are short-lived, created per task, merged back via squash commit for a clean history. When the sprint is complete, `develop` is merged to `main` via PR-11 — a merge commit preserving the sprint boundary in the log. Every commit follows Conventional Commits: `type(scope): imperative description`.

---

## Section 11 — Risk Register & Mitigations <a name="section-11"></a>

| Risk | Probability | Impact | Mitigation |
|------|-------------|--------|------------|
| Render free tier sleeps after 15 min — app appears down at demo start | High | Demo failure | Open live URL 5 minutes before demo. Add `/health` endpoint returning 200 as a warm-up ping. |
| PostgreSQL JPA dialect error on Render | Medium | App won't start | Explicitly set `spring.jpa.database-platform: org.hibernate.dialect.PostgreSQLDialect` — never rely on auto-detection. |
| `@Transactional` integration tests accidentally commit to test DB | Medium | Flaky tests | Annotate test class with `@Transactional` — Spring rolls back after each test method automatically. |
| Feature branch diverges from `develop` causing merge conflicts | Medium | Lost time | Each developer runs `git rebase develop` on their feature branch before opening a PR. |
| CI fails due to missing env vars in GitHub Actions | Low | PR blocked | The `ci.yml` `env:` block sets `DB_URL`, `DB_USER`, `DB_PASS` — committed in plaintext because these are throwaway test credentials only. |
| `DataInitializer` fails on Render DB with duplicate key on redeploy | Low | App fails to start | `existsByName()` check before inserting. Wrap in try-catch for `DataIntegrityViolationException` as secondary safety net. |
| Render free Postgres connection pool exhausted | Low | 500 errors under load | Set `spring.datasource.hikari.maximum-pool-size: 3` in `application.yml` for the `prod` profile. |

---

## Section 12 — Professional Standards Summary <a name="section-12"></a>

| Dimension | What We Did | Industry Standard Demonstrated |
|-----------|------------|-------------------------------|
| Clean Architecture | Strict 4-layer separation; entities never cross layer boundaries; zero business logic in controllers | Domain-Driven Design layering; Separation of Concerns |
| Security by Design | BCrypt hashing; method-level `@PreAuthorize`; URL pattern restriction; no credentials in codebase | OWASP Top 10 mitigations; principle of least privilege |
| Test Coverage | 15+ unit tests for all service logic; 3 integration tests covering security scenarios; patterns independently testable | Test-Driven Development discipline; CI-enforced quality gate |
| Git Hygiene | Conventional Commits; squash merges for clean `develop` history; merge commit for release boundary; PR-driven cross-review | Professional team Git workflow; fully auditable history |
| DevOps Maturity | Multi-stage Docker builds; no build tools in production image; environment-variable-only credential management; automated deploy on main merge | 12-Factor App methodology; immutable infrastructure |
| Design Patterns | 4 patterns integrated naturally: Strategy, Observer, Repository, DTO — each with SOLID justification | Gang of Four patterns applied in context, not superficially |
| Documentation | README with architecture diagram, ER diagram, API table, local run and CI/CD explanations; in-code JavaDoc on public service methods | Production-grade documentation standards |

---

> **Every element of this plan — from commit message format to Docker image layering — has a justifiable engineering reason. This is the difference between a project that implements features and a project that demonstrates software engineering.**

---
*Document Version 2.0 | CSE 3220 Software Engineering Lab | ShopEase Mini Marketplace | Team: skt & jony*
