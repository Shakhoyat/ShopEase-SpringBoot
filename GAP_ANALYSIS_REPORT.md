# ShopEase — Project Gap Analysis Report

**Date:** March 8, 2026
**Evaluated Against:** CSE 3220 Software Engineering Lab Project Guidelines + SpringBoot PostgreSQL Render Deployment Guide

---

## 1. GitHub Branch Setup Guide

### Step 1: Initialize your branch strategy

```bash
# Ensure you are on main
git checkout main

# Create develop branch from main
git checkout -b develop
git push -u origin develop

# Create feature branches from develop
git checkout develop
git checkout -b feature/add-rest-api
git push -u origin feature/add-rest-api
```

### Step 2: Protect `main` branch (block direct pushes, require PR + 1 approval)

1. Go to your GitHub repository page
2. Click **Settings** → **Branches** (left sidebar, under "Code and automation")
3. Under **Branch protection rules**, click **Add rule** (or **Add classic branch protection rule**)
4. In **Branch name pattern**, type: `main`
5. Enable these checkboxes:
   - ✅ **Require a pull request before merging**
     - ✅ **Require approvals** → set to **1**
   - ✅ **Require status checks to pass before merging**
     - Search and add: `Build, Lint & Test` and `Docker Build Verification` (your CI job names from `ci.yml`)
   - ✅ **Do not allow bypassing the above settings** (optional but recommended)
   - ✅ **Restrict who can push to matching branches** (removes direct push ability)
6. Click **Create** / **Save changes**

### Step 3: Optionally protect `develop`

Repeat the above for `develop` with the same rules (or relaxed — e.g., no approval required but status checks must pass).

### Step 4: Workflow for feature development

```
feature/xyz → PR to develop (review + CI pass) → merge
develop     → PR to main   (review + CI pass) → merge → triggers deploy
```

### Step 5: GitHub Actions permissions for protected branches

1. Go to **Settings** → **Actions** → **General**
2. Under **Workflow permissions**, select **Read and write permissions**
3. Check ✅ **Allow GitHub Actions to create and approve pull requests** (only if you need auto-merge bots)
4. Your existing `ci.yml` triggers on `push` to `main`, `develop`, `feature/**` and PRs to `main`/`develop` — this is correct and compatible with branch protection.

### Step 6: Verify it works

- Try pushing directly to `main` → should be **rejected**
- Create a PR from `develop` → should require 1 approval + green CI before merge is allowed

---

## 2. Gap Analysis — What You Are Missing

### Architecture & Code Quality (20 marks)

| Sub-criteria | Status | Finding |
|---|---|---|
| Layered architecture (5) | ✅ PASS | Controller → Service → Repository pattern is properly implemented across all 7 controllers, 5 services, and 6 repositories. |
| Clean code & naming (5) | ✅ PASS | Consistent naming conventions, packages well-organized (`controller`, `service`, `repository`, `entity`, `dto`, `exception`, `event`, `config`). |
| DTO usage (5) | ✅ PASS | 7 DTOs exist: `RegisterRequest`, `LoginRequest`, `ProductCreateRequest`, `ProductResponse`, `OrderCreateRequest`, `UserResponse`, `SellerStatsResponse`. Entities are not leaked to the view layer. |
| Exception handling (5) | ✅ PASS | `GlobalExceptionHandler` with `@ControllerAdvice` maps `ResourceNotFoundException` → 404, `AccessDeniedException` → 403, `DuplicateResourceException` → 400, `InsufficientStockException` → 400, generic `Exception` → 500. Custom error pages exist in `templates/error/`. |

**Score risk: LOW.** This section is well-covered.

---

### Spring Security & Role Management (15 marks)

| Sub-criteria | Status | Finding |
|---|---|---|
| Spring Security implemented (5) | ✅ PASS | `SecurityConfig` uses `HttpSecurity`, `DaoAuthenticationProvider`, custom `UserDetailsService`. |
| Password encryption (3) | ✅ PASS | `BCryptPasswordEncoder` bean defined. `DataInitializer` encodes all seed passwords via `passwordEncoder.encode()`. |
| Role-based access enforced (7) | ✅ PASS | URL-based: `/admin/**` → ADMIN, `/seller/**` → SELLER/ADMIN, `/orders/**` → BUYER. Method-level: `@EnableMethodSecurity` is present. `@PreAuthorize` annotations are used on service methods. |

**Score risk: LOW.** Security is solid.

---

### REST API Design (15 marks — implied from "REST API Design" in guidelines)

| Sub-criteria | Status | Finding |
|---|---|---|
| Follow REST principles | ❌ **FAIL** | **All 7 controllers use `@Controller` and return Thymeleaf view names (`String`).** None use `@RestController` or `ResponseEntity<T>`. There is zero JSON API surface. |
| Proper HTTP methods | ⚠️ PARTIAL | GET and POST are used, but several mutations use POST where REST would require PUT/PATCH/DELETE (e.g., `POST /seller/products/{id}/delete` should be `DELETE /seller/products/{id}`, `POST /admin/users/{id}/toggle` should be `PATCH`). |
| Proper status codes | ❌ **FAIL** | Controllers return view names or `redirect:` strings. No explicit `ResponseEntity` with HTTP status codes (200, 201, 204, 404, etc.). |
| Minimum 3 controllers | ✅ PASS | 7 controllers exist. |
| CRUD for 2+ entities | ⚠️ PARTIAL | Product has Create/Read/Delete (no Update). Order has Create/Read (no Update/Delete for buyers). Full CRUD is not present for any entity. |

**Score risk: HIGH.** The guidelines explicitly require "REST API Design" — your app is a server-rendered MVC app with no REST endpoints. You need to either: (a) add `@RestController` API endpoints alongside the Thymeleaf controllers, or (b) argue that your MVC controllers satisfy the requirement (risky interpretation). Missing Update operations for Product and Order means CRUD is incomplete.

---

### Database (10 marks)

| Sub-criteria | Status | Finding |
|---|---|---|
| 4+ tables | ✅ PASS | 6 entities → 6 tables: `users`, `products`, `orders`, `order_items`, `roles`, `audit_logs` + `user_roles` join table = **7 tables**. |
| Proper relationships | ✅ PASS | `User ↔ Role` (M:M via `user_roles`), `User → Product` (1:M), `User → Order` (1:M), `Order → OrderItem` (1:M), `OrderItem → Product` (M:1). All mapped with JPA annotations (`@ManyToMany`, `@ManyToOne`, `@OneToMany`). |
| JPA mappings | ✅ PASS | Proper use of `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`, `@Enumerated`, `@CreationTimestamp`, `cascade = ALL`, `orphanRemoval`, fetch types. |

**Score risk: LOW.** Database is well-designed.

---

### Testing (15 marks)

| Sub-criteria | Status | Finding |
|---|---|---|
| Unit tests quality (7) | ✅ PASS | **37+ unit tests** across service layer: `AdminServiceEnhancementTest` (10), `ProductServiceEnhancementTest` (12), `ProductServiceTest` (3), `UserServiceTest` (3), `OrderServiceTest` (2), `AdminServiceTest` (1), `PricingStrategyTest` (3), `StockUpdateListenerTest` (2), `ProductServiceSellerStatsTest` (1). Uses Mockito with `@ExtendWith(MockitoExtension.class)`. Far exceeds the 15-test minimum. |
| Integration tests (5) | ⚠️ QUESTIONABLE | Files named `*IT.java` exist (`AuthControllerIT`, `OrderControllerIT`, `ProductControllerIT`) but they use `@WebMvcTest`, NOT `@SpringBootTest`. `@WebMvcTest` loads only the web layer with mocked services — it does **not** test the full stack. Only `ShopeaseApplicationTests` uses `@SpringBootTest` (1 context-loads test). **Strictly speaking, you have 1 true integration test and 0 proper end-to-end controller integration tests.** The IT files are web-layer unit tests mislabeled as integration tests. A professor who checks the annotations will see this. |
| Tests run in CI (3) | ✅ PASS | `ci.yml` runs `mvn test` and `mvn verify`. Tests are executed in the pipeline with a PostgreSQL service container. |

**Score risk: MEDIUM.** Unit test count is excellent (126 total @Test methods). But the "integration test" classification is shaky — none of the `*IT.java` files use `@SpringBootTest` with a real database. You should add at least 3 true `@SpringBootTest` integration tests that hit the database (using H2 or Testcontainers).

---

### Dockerfile & docker-compose (10 marks)

| Sub-criteria | Status | Finding |
|---|---|---|
| Proper Dockerfile (4) | ✅ PASS | Multi-stage build: Maven builder stage → JRE runtime stage. Matches the deployment guide exactly. |
| docker-compose works (4) | ❌ **BROKEN** | Both `db` and `app` services have `profiles: ["dev", "prod"]`. This means **`docker compose up --build` will start NOTHING** — Docker Compose only starts services whose profile is active. The requirement states the app must run using exactly `docker compose up --build`. You must either remove the `profiles` key or add a default profile. |
| Environment config handled correctly (2) | ⚠️ PARTIAL | `application.yml` correctly uses `${DB_URL}`, `${DB_USER}`, `${DB_PASS}` with fallback defaults. However, `docker-compose.yml` hardcodes `POSTGRES_PASSWORD: postgres` and `DB_PASS: postgres` directly instead of using a `.env` file. The guidelines say "no hardcoded credentials." |

**Score risk: HIGH.** `docker compose up --build` literally does not work due to the profiles configuration. This could be interpreted as "App not deployed / no Dockerization" which is an automatic failure condition.

---

### CI/CD Pipeline (15 marks)

| Sub-criteria | Status | Finding |
|---|---|---|
| Branch protection configured (5) | ❌ **UNKNOWN / NOT VERIFIED** | Branch protection is a GitHub settings configuration, not in the code. If you haven't set it up yet, it's missing. Follow Section 1 of this report. |
| GitHub Actions workflow correct (5) | ✅ PASS | `ci.yml` exists with: build, unit tests, integration tests, Thymeleaf validation, RBAC validation, Docker build verification. Triggers on push/PR for `main`, `develop`, `feature/**`. |
| Automatic deployment to Render (5) | ❌ **MISSING** | **The pipeline has NO deploy step.** It stops at Docker build verification. There is no Render deploy hook, no `render.yaml`, no deploy API call, no webhook trigger. The guidelines require: "Use GitHub Actions to build the project, run tests, and deploy to Render automatically from the main branch." You are missing the entire deployment phase. |

**Score risk: HIGH.** Missing Render deployment is a significant gap. You need to add a deploy job that triggers on `main` branch merges.

---

### Deployment (10 marks)

| Sub-criteria | Status | Finding |
|---|---|---|
| App runs without error (5) | ❌ **NOT DEPLOYED** | No evidence of a Render deployment. No live URL exists. The requirement states "Application must be publicly accessible. Submit live URL and GitHub repository link." |
| Proper demonstration (5) | N/A | Cannot assess until deployed. |

**Score risk: CRITICAL.** "App not deployed" is listed as an **automatic failure condition**.

---

### Documentation (5 marks)

| Sub-criteria | Status | Finding |
|---|---|---|
| Clear README (5) | ❌ **MISSING** | **No `README.md` file exists in the repository.** The guidelines require: project description, architecture diagram, ER diagram, API endpoints, run instructions, CI/CD explanation. You have zero of these. |

**Score risk: HIGH.** Full 5 marks at risk.

---

### Failure Risk Assessment

The guidelines list these **automatic failure conditions**:

| Condition | Status | Assessment |
|---|---|---|
| No role-based access control | ✅ SAFE | RBAC is implemented with ADMIN/SELLER/BUYER roles. |
| Direct push to main branch | ⚠️ **UNKNOWN** | Depends on whether branch protection is configured on GitHub. If not set up, this is an automatic fail. |
| No Dockerization | ⚠️ **AT RISK** | Dockerfile exists, docker-compose exists, BUT `docker compose up --build` does not work due to `profiles` configuration. A strict evaluator could fail you on this. |
| Tests not implemented | ✅ SAFE | 126 test methods across 25 test classes. |
| App not deployed | ❌ **FAIL** | No Render deployment exists. No live URL. **This is an automatic failure right now.** |

---

## 3. Prioritized Action Plan

### 🔴 Blockers (fix first — causes automatic failure)

| # | Task | File/Location | Details |
|---|---|---|---|
| 1 | **Deploy to Render** | Render Dashboard + `ci.yml` | Create a PostgreSQL database on Render. Create a Web Service connected to your GitHub repo. Add `DB_URL`, `DB_USER`, `DB_PASS` environment variables. Get a live public URL. This is the #1 blocker — "App not deployed" = automatic fail. |
| 2 | **Fix `docker-compose.yml` profiles** | `docker-compose.yml` | Remove `profiles: ["dev", "prod"]` from BOTH the `db` and `app` services, OR add a service without a profile. The app must start with `docker compose up --build` with no additional flags. |
| 3 | **Add Render deploy step to CI/CD** | `.github/workflows/ci.yml` | Add a `deploy` job that runs after `docker-build`, only on `main` branch. Use Render's deploy hook URL: `curl -X POST ${{ secrets.RENDER_DEPLOY_HOOK }}`. Store the hook as a GitHub secret. Example job to add at the end of `ci.yml`: |

```yaml
  deploy:
    name: Deploy to Render
    runs-on: ubuntu-latest
    needs: docker-build
    if: github.ref == 'refs/heads/main'
    steps:
      - name: Trigger Render Deploy
        run: curl -X POST "${{ secrets.RENDER_DEPLOY_HOOK }}"
```

| # | Task | File/Location | Details |
|---|---|---|---|
| 4 | **Configure branch protection on GitHub** | GitHub Settings → Branches | Follow Section 1 of this report. Block direct pushes to `main`. Require PR + 1 approval + passing CI. "Direct push to main" = automatic fail. |
| 5 | **Create `README.md`** | `/README.md` (root) | Must include: project description, architecture diagram (can be ASCII/Mermaid), ER diagram, API endpoint list, local run instructions (`docker compose up --build`), CI/CD pipeline explanation, deployed URL. Missing README loses 5 marks and weakens your demo. |

---

### 🟡 Required (loses significant marks if missing)

| # | Task | File/Location | Details |
|---|---|---|---|
| 6 | **Add REST API endpoints** | New file: `controller/api/ProductApiController.java`, `controller/api/OrderApiController.java` | Create `@RestController` classes that return `ResponseEntity<T>` with proper HTTP status codes. Keep existing Thymeleaf controllers as-is. Add at minimum: `GET /api/products`, `GET /api/products/{id}`, `POST /api/products` (201 Created), `PUT /api/products/{id}`, `DELETE /api/products/{id}` (204 No Content), `POST /api/orders` (201 Created), `GET /api/orders/{id}`. This satisfies "REST API Design" with proper methods and status codes. |
| 7 | **Add Product Update (PUT/PATCH)** | `SellerController.java`, `ProductService.java` | Product currently has Create, Read, Delete but NO Update. Add an edit form for sellers and a corresponding service method. This is needed for "CRUD for at least 2 main entities." |
| 8 | **Add true `@SpringBootTest` integration tests** | New files under `src/test/java/.../controller/` | Create at least 3 tests using `@SpringBootTest(webEnvironment = RANDOM_PORT)` with `TestRestTemplate` or `@AutoConfigureMockMvc` that load the full application context with H2. Example: test order placement flow end-to-end, test product creation, test user registration. Your current `*IT.java` files use `@WebMvcTest` which is NOT a full integration test. |
| 9 | **Move hardcoded credentials out of `docker-compose.yml`** | `docker-compose.yml` + new `.env` file | Create a `.env` file (already in `.gitignore`) with `POSTGRES_PASSWORD`, `DB_PASS`, etc. Reference them in docker-compose via `${POSTGRES_PASSWORD}`. The guidelines say "Use environment variables (no hardcoded credentials)." |

---

### 🟢 Polish (improves score but not critical)

| # | Task | File/Location | Details |
|---|---|---|---|
| 10 | **Add `hibernate.dialect` to `application.yml`** | `src/main/resources/application.yml` | Add `spring.jpa.database-platform: org.hibernate.dialect.PostgreSQLDialect` to avoid the "Unable to determine Dialect" error on Render (mentioned in the deployment guide). |
| 11 | **Use proper HTTP methods for mutations** | `SellerController.java`, `AdminController.java` | Change `POST /seller/products/{id}/delete` to use `@DeleteMapping`. Change `POST /admin/users/{id}/toggle` to use `@PatchMapping`. (Note: Thymeleaf forms only support GET/POST natively — you'd need a hidden `_method` field and `HiddenHttpMethodFilter`, or leave this for the REST API controllers.) |
| 12 | **Add architecture + ER diagrams** | `README.md` or `docs/` | Use Mermaid syntax in your README for both diagrams. Architecture: `Client → Controller → Service → Repository → PostgreSQL`. ER: Show all 6 entities with relationships. |
| 13 | **Add Order Update/Cancel for buyers** | `OrderController.java`, `OrderService.java` | Currently buyers can only place and view orders. Adding cancel (status → CANCELLED) would strengthen your CRUD completeness. |
| 14 | **Improve DataInitializer security** | `config/DataInitializer.java` | Move seed credentials to `application-dev.yml` properties instead of hardcoding them in Java source. Not a rubric item, but a professor might flag it during code review. |
| 15 | **Add `@Validated` on REST API controllers** | New REST API controllers | When you create the REST API controllers (#6), add `@Validated` class annotation and `@Valid` on request body parameters. Pair with `MethodArgumentNotValidException` handler in `GlobalExceptionHandler` returning JSON error responses (not Thymeleaf views). |
| 16 | **Add `spring.jpa.show-sql: false` note** | `application.yml` | Currently `show-sql: false` — this is correct for production. Good as-is. |

---

## Summary

| Category | Max Marks | Estimated Score | Notes |
|---|---|---|---|
| Architecture & Code Quality | 20 | **18-20** | Solid layering, DTOs, exception handling |
| Security & Role Management | 15 | **14-15** | BCrypt, RBAC, method-level security all present |
| Testing | 15 | **10-12** | 126 tests but no true `@SpringBootTest` integration tests |
| Dockerization | 10 | **3-5** | Dockerfile good, but `docker compose up --build` broken by profiles |
| CI/CD & Git Workflow | 15 | **5-8** | CI exists but no deploy step; branch protection unknown |
| Database Design | 10 | **10** | 7 tables, proper relationships |
| Deployment & Demo | 10 | **0** | Not deployed |
| Documentation | 5 | **0** | No README |
| **TOTAL** | **100** | **60-70** | **At risk of automatic failure (no deployment)** |

**Bottom line:** Your code quality, architecture, security, and test coverage are strong. But you are heading toward an automatic failure because the app is not deployed to Render, branch protection may not be configured, and `docker compose up --build` doesn't work. Fix the 5 red blockers first before touching anything else.
