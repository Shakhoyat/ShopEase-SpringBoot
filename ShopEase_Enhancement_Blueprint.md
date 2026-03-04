# ShopEase Enhancement Blueprint — Production-Grade UI with Tailwind CSS & shadcn/ui
### CSE 3220 — Software Engineering & Project Management Laboratory
**Team:** skt & jony | **Goal:** Transform ShopEase into a modern, visually stunning application  
**Version:** 3.0 — Tailwind CSS + shadcn/ui Edition

---

## Table of Contents
1. [Enhancement Overview & Philosophy](#section-1)
2. [Technology Stack — Why Tailwind + shadcn/ui](#section-2)
3. [Branch Strategy & Execution Order](#section-3)
4. [PHASE 1 — skt: Tailwind Setup + Backend Foundation](#phase-1)
5. [PHASE 2 — jony: Template Refactoring + Landing Page](#phase-2)
6. [PHASE 3 — skt: Admin & Seller Backend](#phase-3)
7. [PHASE 4 — jony: shadcn/ui Analytics Dashboards](#phase-4)
8. [PHASE 5 — Final Polish & Integration](#phase-5)
9. [Testing Strategy — Unit & Integration Tests](#section-testing)
10. [Docker & CI/CD Pipeline Changes](#section-docker-ci)
11. [What NOT to Change (Lab Constraints Preserved)](#section-9)
12. [Post-Enhancement Demo Script](#section-10)

---

## Section 1 — Enhancement Overview & Philosophy <a name="section-1"></a>

### 1.1 The Problem

The current ShopEase is **functionally correct** but uses outdated Bootstrap 5 styling, making it look like generic homework rather than a modern web application.

### 1.2 The Solution — Modern Stack

Transform ShopEase with:
- **Tailwind CSS** — utility-first CSS framework for rapid, consistent styling
- **shadcn/ui-inspired components** — modern, accessible UI patterns for dashboards
- **Lucide Icons** — beautiful, consistent icon set (used by shadcn/ui)
- **Inter font** — clean, modern typography
- **Analytics dashboards** with professional KPI cards, charts, and data tables

### 1.3 Key Constraints (MUST NOT BREAK)

| Constraint | Status After Enhancement |
|-----------|------------------------|
| 4-layer architecture | Preserved — UI changes touch templates only |
| Strategy Pattern (PricingStrategy) | **NO CHANGES** to pricing package |
| Observer Pattern (Spring Events) | **NO CHANGES** to event package |
| Repository Pattern | Only add query methods, never modify existing |
| 15+ unit tests pass | **Original tests untouched** — new tests ADDED per phase |
| 3+ integration tests pass | **Original tests untouched** — new integration tests ADDED per phase |
| Docker + CI/CD | **Incrementally updated** — health checks, test stages, multi-env support |

---

## Section 2 — Technology Stack — Why Tailwind + shadcn/ui <a name="section-2"></a>

### 2.1 Why Replace Bootstrap with Tailwind CSS?

| Aspect | Bootstrap 5 | Tailwind CSS |
|--------|-------------|--------------|
| Approach | Pre-built components | Utility-first classes |
| Customization | Override CSS variables | Build exactly what you need |
| Bundle Size | ~150KB+ | Only used classes (~10-30KB) |
| Modern Feel | Dated, recognizable look | Fresh, unique designs |
| Flexibility | Limited by component structure | Unlimited design freedom |
| Learning | Component names | Utility class patterns |
| 2024+ Trend | Declining | Industry standard |

### 2.2 shadcn/ui Philosophy

shadcn/ui isn't a component library — it's a collection of **copy-paste UI patterns** built with:
- Tailwind CSS for styling
- Radix UI for accessibility (we'll use pure Tailwind for server-rendered Thymeleaf)
- Lucide Icons for consistent iconography

Since we're using **server-side Thymeleaf** (not React), we'll implement shadcn/ui-inspired designs using pure Tailwind CSS classes.

### 2.3 CDN Setup (No npm Required)

```html
<!-- Tailwind CSS via CDN (Play CDN for development) -->
<script src="https://cdn.tailwindcss.com"></script>
<script>
  tailwind.config = {
    theme: {
      extend: {
        colors: {
          border: "hsl(214.3 31.8% 91.4%)",
          input: "hsl(214.3 31.8% 91.4%)",
          ring: "hsl(222.2 84% 4.9%)",
          background: "hsl(0 0% 100%)",
          foreground: "hsl(222.2 84% 4.9%)",
          primary: { DEFAULT: "hsl(222.2 47.4% 11.2%)", foreground: "hsl(210 40% 98%)" },
          secondary: { DEFAULT: "hsl(210 40% 96.1%)", foreground: "hsl(222.2 47.4% 11.2%)" },
          muted: { DEFAULT: "hsl(210 40% 96.1%)", foreground: "hsl(215.4 16.3% 46.9%)" },
          accent: { DEFAULT: "hsl(210 40% 96.1%)", foreground: "hsl(222.2 47.4% 11.2%)" },
          destructive: { DEFAULT: "hsl(0 84.2% 60.2%)", foreground: "hsl(210 40% 98%)" },
          card: { DEFAULT: "hsl(0 0% 100%)", foreground: "hsl(222.2 84% 4.9%)" },
        },
        borderRadius: { lg: "0.5rem", md: "calc(0.5rem - 2px)", sm: "calc(0.5rem - 4px)" },
      }
    }
  }
</script>

<!-- Lucide Icons -->
<script src="https://unpkg.com/lucide@latest"></script>

<!-- Inter Font -->
<link rel="preconnect" href="https://fonts.googleapis.com">
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
```

---

## Section 3 — Branch Strategy & Execution Order <a name="section-3"></a>

### 3.1 Enhancement Branch Naming Convention

All enhancement branches follow: `feature/<developer>/enhance-<component>`

### 3.2 Execution Order & Dependencies

```
PHASE 1 (skt)               PHASE 2 (jony)              PHASE 3 (skt)              PHASE 4 (jony)
┌─────────────────┐         ┌─────────────────┐         ┌─────────────────┐         ┌─────────────────┐
│ Branch:         │         │ Branch:         │         │ Branch:         │         │ Branch:         │
│ feature/skt/    │───────▶│ feature/jony/   │───────▶│ feature/skt/    │───────▶│ feature/jony/   │
│ enhance-ui-core │         │ enhance-templates│        │ enhance-admin   │         │ enhance-views   │
└─────────────────┘         └─────────────────┘         └─────────────────┘         └─────────────────┘
     │                           │                           │                           │
     ├─ Tailwind config          ├─ Fragment refactor        ├─ AdminService             ├─ shadcn dashboard
     ├─ fragments/layout.html    ├─ index.html (landing)     ├─ AdminController          ├─ analytics cards
     ├─ Product.category field   ├─ products/list.html       ├─ ProfileController        ├─ data tables
     ├─ DataInitializer          ├─ products/detail.html     ├─ SellerStatsDTO           ├─ seller/orders
     ├─ Search/filter queries    ├─ login/register redesign  ├─ SecurityConfig update    ├─ profile.html
     └─ HomeController           └─ Error pages redesign     └─ Repository queries       └─ chart components
```

### 3.3 PR Strategy

| PR # | From Branch | Into Branch | Author | Reviewer | When |
|------|-------------|-------------|--------|----------|------|
| PR-E1 | `feature/skt/enhance-ui-core` | `develop` | skt | jony | After PHASE 1 complete |
| PR-E2 | `feature/jony/enhance-templates` | `develop` | jony | skt | After PHASE 2 complete |
| PR-E3 | `feature/skt/enhance-admin` | `develop` | skt | jony | After PHASE 3 complete |
| PR-E4 | `feature/jony/enhance-views` | `develop` | jony | skt | After PHASE 4 complete |
| PR-E5 | `develop` | `main` | both | both | Final release |

### 3.4 Commit Message Convention

```
feat(ui): add Tailwind CSS configuration and layout fragments
feat(data): seed 18 products with categories
feat(admin): add AdminService with dashboard stats
style(products): redesign with shadcn/ui card components
```

---

## PHASE 1 — skt: Tailwind Setup + Backend Foundation <a name="phase-1"></a>

### Branch: `feature/skt/enhance-ui-core`

**Create this branch from develop:**
```bash
git checkout develop
git pull origin develop
git checkout -b feature/skt/enhance-ui-core
```

---

### STEP 1.1 — Create Tailwind-Based Layout Fragments

**File to CREATE:** `src/main/resources/templates/fragments/layout.html`

**EXACT PROMPT TO EXECUTE:**

```
Create src/main/resources/templates/fragments/layout.html for my ShopEase Spring Boot
Thymeleaf project using Tailwind CSS and Lucide Icons (shadcn/ui style).

Requirements:

1. HEAD fragment (th:fragment="head(title)"):
   - Meta charset, viewport
   - Dynamic <title> from parameter
   - Google Fonts: Inter (300-700 weights)
   - Tailwind CSS via CDN Play: <script src="https://cdn.tailwindcss.com"></script>
   - Tailwind config script with shadcn/ui color palette:
     theme.extend.colors: border, input, ring, background, foreground, 
     primary (DEFAULT + foreground), secondary, muted, accent, destructive, card
     Use HSL values matching shadcn/ui default theme
   - Lucide Icons: <script src="https://unpkg.com/lucide@latest"></script>
   - Custom style block for Inter font: body { font-family: 'Inter', sans-serif; }
   
2. NAVBAR fragment (th:fragment="navbar"):
   - Tailwind classes: sticky top-0 z-50 w-full border-b bg-background/95 backdrop-blur
   - Container: max-w-7xl mx-auto px-4 h-16 flex items-center justify-between
   - Left: Brand with Lucide "shopping-bag" icon + "ShopEase" text (font-bold text-xl)
   - Center nav (hidden md:flex gap-6):
     • Products link — always visible when authenticated
     • My Products — sec:authorize hasRole('SELLER')
     • My Orders — sec:authorize hasRole('BUYER')
     • Seller Orders — sec:authorize hasRole('SELLER')
     • Admin — sec:authorize hasRole('ADMIN')
     • Links styled: text-sm font-medium text-muted-foreground hover:text-primary transition
   - Right nav:
     • When authenticated: Avatar circle with first letter, dropdown with Profile + Logout
     • When not authenticated: Login + Register buttons
       Login: ghost button (hover:bg-accent)
       Register: primary button (bg-primary text-primary-foreground hover:bg-primary/90)
   - Mobile: hamburger menu with Lucide "menu" icon

3. FOOTER fragment (th:fragment="footer"):
   - Tailwind: border-t bg-muted/50 mt-auto
   - Container: max-w-7xl mx-auto px-4 py-12
   - 4-column grid (grid-cols-1 md:grid-cols-4 gap-8):
     • Col 1: ShopEase brand + tagline "Your trusted mini marketplace"
     • Col 2: Quick Links — Products, Categories, Search
     • Col 3: Account — Login, Register, Profile
     • Col 4: Built With — Spring Boot, Tailwind CSS, PostgreSQL badges
   - Bottom: border-t pt-8, copyright text-sm text-muted-foreground

4. TOASTS fragment (th:fragment="toasts"):
   - Fixed position: fixed top-4 right-4 z-50 flex flex-col gap-2
   - Toast container with max-w-sm w-full
   - Success toast: bg-green-50 border border-green-200 text-green-800 rounded-lg p-4
     Lucide "check-circle" icon + ${success} message
   - Error toast: bg-red-50 border border-red-200 text-red-800 rounded-lg p-4
     Lucide "alert-circle" icon + ${error} message
   - Auto-dismiss JavaScript (4 seconds fade out)

5. SCRIPTS fragment (th:fragment="scripts"):
   - Lucide icons initialization: <script>lucide.createIcons();</script>
   - Toast auto-dismiss JavaScript
   - Mobile menu toggle JavaScript

Use Thymeleaf sec: namespace for Spring Security.
xmlns:th="http://www.thymeleaf.org" and xmlns:sec="http://www.thymeleaf.org/extras/spring-security"
```

**COMMIT:**
```bash
git add src/main/resources/templates/fragments/layout.html
git commit -m "feat(ui): add Tailwind CSS layout fragments with shadcn/ui styling"
```

---

### STEP 1.2 — Create shadcn/ui Component Fragments

**File to CREATE:** `src/main/resources/templates/fragments/components.html`

**EXACT PROMPT TO EXECUTE:**

```
Create src/main/resources/templates/fragments/components.html with reusable shadcn/ui-style
Thymeleaf fragments for the ShopEase project.

Include these component fragments:

1. CARD fragment (th:fragment="card"):
   - Wrapper: rounded-xl border bg-card text-card-foreground shadow
   - Slots for header, content, footer via th:insert

2. BUTTON fragments:
   - th:fragment="btn-primary": 
     inline-flex items-center justify-center rounded-md bg-primary px-4 py-2 text-sm 
     font-medium text-primary-foreground shadow hover:bg-primary/90 transition
   - th:fragment="btn-secondary":
     inline-flex items-center justify-center rounded-md border border-input bg-background 
     px-4 py-2 text-sm font-medium shadow-sm hover:bg-accent hover:text-accent-foreground
   - th:fragment="btn-destructive":
     inline-flex items-center justify-center rounded-md bg-destructive px-4 py-2 text-sm 
     font-medium text-destructive-foreground shadow hover:bg-destructive/90
   - th:fragment="btn-ghost":
     inline-flex items-center justify-center rounded-md px-4 py-2 text-sm font-medium 
     hover:bg-accent hover:text-accent-foreground

3. INPUT fragment (th:fragment="input"):
   - flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm
     ring-offset-background placeholder:text-muted-foreground
     focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring

4. BADGE fragments:
   - th:fragment="badge-default": 
     inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold
   - th:fragment="badge-success": 
     inline-flex items-center rounded-full bg-green-100 text-green-800 px-2.5 py-0.5 text-xs font-semibold
   - th:fragment="badge-warning":
     inline-flex items-center rounded-full bg-yellow-100 text-yellow-800 px-2.5 py-0.5 text-xs font-semibold
   - th:fragment="badge-destructive":
     inline-flex items-center rounded-full bg-red-100 text-red-800 px-2.5 py-0.5 text-xs font-semibold
   - th:fragment="badge-info":
     inline-flex items-center rounded-full bg-blue-100 text-blue-800 px-2.5 py-0.5 text-xs font-semibold

5. STAT-CARD fragment (th:fragment="stat-card(title, value, icon, trend)"):
   - shadcn/ui analytics card style
   - rounded-xl border bg-card p-6 shadow
   - Header: flex items-center justify-between
     • Title: text-sm font-medium text-muted-foreground
     • Icon: Lucide icon (passed as parameter)
   - Value: text-2xl font-bold mt-2
   - Trend (optional): text-xs text-muted-foreground with up/down arrow

6. TABLE fragments:
   - th:fragment="table-wrapper": w-full overflow-auto
   - th:fragment="table": w-full caption-bottom text-sm
   - th:fragment="table-header": border-b bg-muted/50
   - th:fragment="table-row": border-b transition-colors hover:bg-muted/50
   - th:fragment="table-cell": p-4 align-middle

7. AVATAR fragment (th:fragment="avatar(initial)"):
   - relative flex h-10 w-10 shrink-0 overflow-hidden rounded-full
   - bg-gradient-to-br from-primary to-primary/60 
   - flex items-center justify-center text-primary-foreground font-semibold

8. ALERT fragments:
   - th:fragment="alert-success":
     rounded-lg border border-green-200 bg-green-50 p-4 text-green-800
   - th:fragment="alert-error":
     rounded-lg border border-red-200 bg-red-50 p-4 text-red-800
   - th:fragment="alert-warning":
     rounded-lg border border-yellow-200 bg-yellow-50 p-4 text-yellow-800

9. PROGRESS fragment (th:fragment="progress(value, max)"):
   - h-2 w-full overflow-hidden rounded-full bg-secondary
   - Inner div with dynamic width based on percentage
   - Color changes: green >50%, yellow 10-50%, red <10%

10. SKELETON fragment (th:fragment="skeleton"):
    - animate-pulse rounded-md bg-muted
```

**COMMIT:**
```bash
git add src/main/resources/templates/fragments/components.html
git commit -m "feat(ui): add shadcn/ui-style component fragments"
```

---

### STEP 1.3 — Add Category Field to Product Entity

**Files to MODIFY:**
- `src/main/java/com/mini_markerplace/shopease/entity/Product.java`
- `src/main/java/com/mini_markerplace/shopease/dto/ProductResponse.java`
- `src/main/java/com/mini_markerplace/shopease/dto/ProductCreateRequest.java`
- `src/main/java/com/mini_markerplace/shopease/service/ProductService.java`

**EXACT PROMPT TO EXECUTE:**

```
In my ShopEase Spring Boot project, I need to add a "category" field to support product
categorization. Make these minimal, non-breaking changes:

1. Product.java entity (src/main/java/com/mini_markerplace/shopease/entity/Product.java):
   - Add: @Column(length = 50) private String category;
   - Place it after the "description" field

2. ProductResponse.java DTO (src/main/java/com/mini_markerplace/shopease/dto/ProductResponse.java):
   - Add: private String category;
   - Place it after the "description" field
   - Update the @AllArgsConstructor constructor order accordingly

3. ProductCreateRequest.java DTO (src/main/java/com/mini_markerplace/shopease/dto/ProductCreateRequest.java):
   - Add: private String category; (optional field, no validation annotation)

4. ProductService.java (src/main/java/com/mini_markerplace/shopease/service/ProductService.java):
   - In createProduct(): set product.setCategory(req.getCategory())
   - In toResponse(): add p.getCategory() to the constructor call

Do NOT modify any test files. Do NOT remove any existing fields.
The change must be purely additive.
```

**COMMIT:**
```bash
git add src/main/java/com/mini_markerplace/shopease/entity/Product.java
git add src/main/java/com/mini_markerplace/shopease/dto/ProductResponse.java
git add src/main/java/com/mini_markerplace/shopease/dto/ProductCreateRequest.java
git add src/main/java/com/mini_markerplace/shopease/service/ProductService.java
git commit -m "feat(product): add category field to Product entity and DTOs"
```

---

### STEP 1.4 — Extend DataInitializer with Rich Sample Data

**File to MODIFY:** `src/main/java/com/mini_markerplace/shopease/config/DataInitializer.java`

**EXACT PROMPT TO EXECUTE:**

```
Rewrite the DataInitializer.java in my ShopEase project to seed rich sample data.
Path: src/main/java/com/mini_markerplace/shopease/config/DataInitializer.java

Keep the existing role seeding and admin user seeding logic. ADD the following:

1. Seed seller "techstore" (email: techstore@shopease.com, password: seller123, role: SELLER)
2. Seed seller "fashionhub" (email: fashionhub@shopease.com, password: seller123, role: SELLER)
3. Seed buyer "buyer1" (email: buyer1@shopease.com, password: buyer123, role: BUYER)

4. Seed 18 products (only if no products exist yet — check productRepo.count() == 0):

For techstore (9 products):
- "Wireless Bluetooth Headphones" | Electronics | $79.99 | stock 45
- "USB-C Fast Charging Hub (7-Port)" | Electronics | $34.99 | stock 120
- "Mechanical Gaming Keyboard RGB" | Electronics | $129.99 | stock 30
- "Smartphone Screen Protector (3-Pack)" | Smartphones | $12.99 | stock 200
- "Universal Phone Stand — Adjustable" | Smartphones | $19.99 | stock 85
- "Portable Power Bank 20000mAh" | Smartphones | $44.99 | stock 60
- "Noise-Cancelling Study Earplugs" | Books & Stationery | $14.99 | stock 150
- "Resistance Bands Set (5 Levels)" | Fitness | $19.99 | stock 110
- "Adjustable Jump Rope — Speed Cable" | Fitness | $15.99 | stock 80

For fashionhub (9 products):
- "Stainless Steel Insulated Water Bottle" | Home & Kitchen | $24.99 | stock 150
- "Bamboo Desk Organizer with Drawers" | Home & Kitchen | $39.99 | stock 40
- "LED Desk Lamp — Touch Dimmable" | Home & Kitchen | $29.99 | stock 75
- "Classic Aviator Sunglasses — UV400" | Fashion | $22.99 | stock 100
- "Canvas Weekender Duffel Bag" | Fashion | $54.99 | stock 35
- "Minimalist Leather Wallet — RFID Block" | Fashion | $29.99 | stock 90
- "Premium Hardcover Planner 2026" | Books & Stationery | $18.99 | stock 60
- "Erasable Gel Pen Set (12 Colors)" | Books & Stationery | $9.99 | stock 200
- "Yoga Mat — Non-Slip 6mm Thick" | Fitness | $27.99 | stock 50

Each product should have a realistic multi-sentence description.
Use helper methods: seedUser() and seedProduct().
Inject ProductRepository. Only seed if entities don't exist.
```

**COMMIT:**
```bash
git add src/main/java/com/mini_markerplace/shopease/config/DataInitializer.java
git commit -m "feat(data): seed 18 products with 2 sellers and 1 buyer account"
```

---

### STEP 1.5 — Add Search and Filter Queries to ProductRepository

**Files to MODIFY:**
- `src/main/java/com/mini_markerplace/shopease/repository/ProductRepository.java`
- `src/main/java/com/mini_markerplace/shopease/service/ProductService.java`
- `src/main/java/com/mini_markerplace/shopease/controller/ProductController.java`

**EXACT PROMPT TO EXECUTE:**

```
Add search, category filtering, and sorting to the ShopEase product catalogue.

1. ProductRepository.java — add these methods:
   @Query("SELECT p FROM Product p WHERE p.available = true " +
          "AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))) " +
          "AND (:category IS NULL OR p.category = :category)")
   Page<Product> searchProducts(@Param("search") String search,
                                @Param("category") String category,
                                Pageable pageable);

   @Query("SELECT DISTINCT p.category FROM Product p WHERE p.category IS NOT NULL ORDER BY p.category")
   List<String> findAllCategories();

   long countByAvailableTrue();
   
   List<Product> findTop4ByAvailableTrueOrderByCreatedAtDesc();

2. ProductService.java — add these methods (do NOT modify existing methods):
   public Page<ProductResponse> search(String search, String category, Pageable pageable) {
       return productRepo.searchProducts(search, category, pageable).map(this::toResponse);
   }
   public List<String> getAllCategories() {
       return productRepo.findAllCategories();
   }
   public List<ProductResponse> getFeaturedProducts() {
       return productRepo.findTop4ByAvailableTrueOrderByCreatedAtDesc()
           .stream().map(this::toResponse).collect(Collectors.toList());
   }

3. ProductController.java — modify listProducts method to accept new parameters:
   @RequestParam(required = false) String search,
   @RequestParam(required = false) String category,
   @RequestParam(defaultValue = "createdAt") String sort,
   @RequestParam(defaultValue = "desc") String dir

   Build Sort object from sort+dir params (support: createdAt, price, name).
   Call productService.search(search, category, pageable).
   Add to model: products, categories (from getAllCategories()), search, category, sort, dir.

Do NOT modify the existing findAll or findById methods.
```

**COMMIT:**
```bash
git add src/main/java/com/mini_markerplace/shopease/repository/ProductRepository.java
git add src/main/java/com/mini_markerplace/shopease/service/ProductService.java
git add src/main/java/com/mini_markerplace/shopease/controller/ProductController.java
git commit -m "feat(product): add search, category filter, and sort functionality"
```

---

### STEP 1.6 — Create HomeController for Landing Page

**File to CREATE:** `src/main/java/com/mini_markerplace/shopease/controller/HomeController.java`

**Files to MODIFY:**
- `src/main/java/com/mini_markerplace/shopease/repository/UserRepository.java`
- `src/main/java/com/mini_markerplace/shopease/repository/OrderRepository.java`

**EXACT PROMPT TO EXECUTE:**

```
Create the HomeController and supporting repository queries for the ShopEase landing page.

1. Add to UserRepository.java:
   @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = 'SELLER'")
   long countSellers();

2. Create src/main/java/com/mini_markerplace/shopease/controller/HomeController.java:

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final ProductRepository productRepo;
    private final UserRepository userRepo;
    private final OrderRepository orderRepo;
    private final ProductService productService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("productCount", productRepo.countByAvailableTrue());
        model.addAttribute("sellerCount", userRepo.countSellers());
        model.addAttribute("orderCount", orderRepo.count());
        model.addAttribute("featuredProducts", productService.getFeaturedProducts());
        model.addAttribute("categories", productService.getAllCategories());
        return "index";
    }
}

Add necessary imports.
```

**COMMIT:**
```bash
git add src/main/java/com/mini_markerplace/shopease/controller/HomeController.java
git add src/main/java/com/mini_markerplace/shopease/repository/UserRepository.java
git commit -m "feat(home): add HomeController with stats and featured products"
```

---

### PHASE 1 COMPLETION

```bash
git push -u origin feature/skt/enhance-ui-core
```

**Create PR-E1: `feature/skt/enhance-ui-core` → `develop`**
- Reviewer: jony

---

### STEP 1.7 — Unit & Integration Tests for Phase 1

**Files to CREATE:**
- `src/test/java/com/mini_markerplace/shopease/service/ProductServiceEnhancementTest.java`
- `src/test/java/com/mini_markerplace/shopease/controller/HomeControllerTest.java`
- `src/test/java/com/mini_markerplace/shopease/controller/ProductControllerSearchTest.java`

> **Important:** Maven Surefire default configuration picks up `*Test` and `*Tests` suffix only.
> Name all test classes with `Test` suffix (not `IT`).

**EXACT PROMPT TO EXECUTE:**

```
Create comprehensive unit and integration tests for the Phase 1 enhancements.

1. ProductServiceEnhancementTest.java (Unit Test — @ExtendWith(MockitoExtension.class)):
   Tests for new methods added to ProductService in Phase 1.
   
   @Mock ProductRepository productRepo
   @Mock UserRepository userRepo
   @InjectMocks ProductService productService
   
   Helper methods:
   - createSeller(): creates User with SELLER role
   - createProduct(id, name, category, seller): creates Product with all fields
   
   Test cases (11 tests):
   - search_withKeyword_delegatesToRepository — verify searchProducts called with keyword
   - search_withCategory_filtersCorrectly — verify category param passed
   - search_withKeywordAndCategory_combinesFilters — both params
   - search_withNullParams_returnsAll — null search + null category
   - getAllCategories_returnsCategoryList — returns ["Electronics", "Fashion", "Fitness"]
   - getAllCategories_whenNoCategories_returnsEmptyList — empty list
   - getFeaturedProducts_returnsTop4 — verify findTop4 called, returns mapped responses
   - getFeaturedProducts_whenNoProducts_returnsEmptyList — empty list
   - createProduct_withCategory_setsCategoryField — verify category set on entity
   - createProduct_withoutCategory_categoryRemainsNull — null category
   - toResponse_includesCategoryField — verify ProductResponse has category

2. HomeControllerTest.java (Integration Test — @WebMvcTest(HomeController.class)):
   @Import(SecurityConfig.class)
   @MockBean ProductRepository, UserRepository, OrderRepository, ProductService, CustomUserDetailsService
   
   Test cases (3 tests):
   - home_unauthenticated_returnsOkWithStats — GET / → 200, has productCount/sellerCount/orderCount
   - home_authenticated_returnsOkWithFeaturedProducts — @WithMockUser → 200, has featuredProducts
   - home_allModelAttributesPopulated — verify all 5 model attributes present

3. ProductControllerSearchTest.java (Integration Test — @WebMvcTest(ProductController.class)):
   @Import(SecurityConfig.class)
   @MockBean ProductService, CustomUserDetailsService
   
   Test cases (9 tests):
   - listProducts_withSearchParam_passesToService — GET /products?search=bluetooth → verify search called
   - listProducts_withCategoryFilter_passesToService — GET /products?category=Electronics
   - listProducts_withSortByPrice_buildsSortCorrectly — sort=price&dir=asc
   - listProducts_withSortByName_buildsSortCorrectly — sort=name&dir=asc
   - listProducts_withCombinedFilters — search + category + sort + dir
   - listProducts_defaultParams_usesCreatedAtDesc — no params → createdAt desc
   - listProducts_categoriesAddedToModel — verify "categories" model attribute
   - listProducts_unauthenticated_redirectsToLogin — no auth → 302 /login
   - productDetail_withValidId_returnsDetail — GET /products/1 → 200

All unit tests use JUnit 5 assertions + Mockito verify.
Integration tests use MockMvc with .andExpect().
Test application.yml uses H2 in-memory database.
```

**COMMIT:**
```bash
git add src/test/java/com/mini_markerplace/shopease/service/ProductServiceEnhancementTest.java
git add src/test/java/com/mini_markerplace/shopease/controller/HomeControllerTest.java
git add src/test/java/com/mini_markerplace/shopease/controller/ProductControllerSearchTest.java
git commit -m "test: add unit and integration tests for Phase 1 enhancements"
```

**Run all tests to verify:**
```bash
mvn clean test
# Expected: all existing + 23 new tests pass (0 failures)
```

---

### STEP 1.8 — Docker & CI/CD Updates for Phase 1

**Files to MODIFY:**
- `.github/workflows/ci.yml`
- `docker-compose.yml`

**EXACT PROMPT TO EXECUTE:**

```
Update Docker and CI/CD configuration for Phase 1 enhancements.

1. .github/workflows/ci.yml — Add test coverage reporting and parallel jobs:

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
       
         - name: Run unit tests
           run: mvn test -Dtest="*Test,*Tests" -DfailIfNoTests=false
           env:
             DB_URL:  jdbc:postgresql://localhost:5432/shopease_test
             DB_USER: postgres
             DB_PASS: postgres
       
         - name: Run integration tests
           run: mvn verify -DskipUnitTests=true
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
       
         - name: Upload test results summary
           if: always()
           run: |
             echo "## Test Results" >> $GITHUB_STEP_SUMMARY
             echo "| Metric | Value |" >> $GITHUB_STEP_SUMMARY
             echo "|--------|-------|" >> $GITHUB_STEP_SUMMARY
             TESTS=$(grep -oP 'Tests run: \K[0-9]+' target/surefire-reports/*.txt | paste -sd+ | bc 2>/dev/null || echo "N/A")
             FAILURES=$(grep -oP 'Failures: \K[0-9]+' target/surefire-reports/*.txt | paste -sd+ | bc 2>/dev/null || echo "N/A")
             echo "| Tests Run | $TESTS |" >> $GITHUB_STEP_SUMMARY
             echo "| Failures | $FAILURES |" >> $GITHUB_STEP_SUMMARY

2. docker-compose.yml — Add health check for app service and environment labels:

   services:
     db:
       image: postgres:15-alpine
       environment:
         POSTGRES_DB: shopease
         POSTGRES_USER: postgres
         POSTGRES_PASSWORD: postgres
       ports:
         - "5432:5432"
       volumes:
         - pgdata:/var/lib/postgresql/data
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
         SPRING_JPA_HIBERNATE_DDL_AUTO: update
       depends_on:
         db:
           condition: service_healthy
       healthcheck:
         test: ["CMD", "curl", "-f", "http://localhost:8080/"]
         interval: 30s
         timeout: 10s
         retries: 3
         start_period: 40s
       labels:
         - "com.shopease.phase=1"
         - "com.shopease.description=Tailwind UI Core + Backend Foundation"
   
   volumes:
     pgdata:
```

**COMMIT:**
```bash
git add .github/workflows/ci.yml
git add docker-compose.yml
git commit -m "ci: update CI pipeline with test stages and Docker health checks"
``` — jony: Template Refactoring + Landing Page <a name="phase-2"></a>

### Prerequisites
- PR-E1 must be **merged to develop** before starting

### Branch: `feature/jony/enhance-templates`

```bash
git checkout develop
git pull origin develop
git checkout -b feature/jony/enhance-templates
```

---

### STEP 2.1 — Refactor All Existing Templates to Use Tailwind Fragments

**Files to MODIFY:** All 12 templates under `src/main/resources/templates/`

**EXACT PROMPT TO EXECUTE:**

```
Refactor all 12 existing Thymeleaf templates in my ShopEase project to use Tailwind CSS
and the layout fragments from fragments/layout.html. For each template:

1. Replace the entire <head> block with: <head th:replace="~{fragments/layout :: head('Page Title')}">
2. Replace the hardcoded <nav> with: <nav th:replace="~{fragments/layout :: navbar}"></nav>
3. Add footer: <footer th:replace="~{fragments/layout :: footer}"></footer>
4. Add toasts: <div th:replace="~{fragments/layout :: toasts}"></div>
5. Add scripts: <div th:replace="~{fragments/layout :: scripts}"></div>
6. Wrap main content in: <main class="flex-1">
7. Replace ALL Bootstrap classes with Tailwind equivalents:
   - container → max-w-7xl mx-auto px-4
   - row → grid or flex
   - col-* → grid-cols-* or w-*
   - card → rounded-xl border bg-card shadow
   - btn btn-primary → inline-flex items-center justify-center rounded-md bg-primary px-4 py-2 text-sm font-medium text-primary-foreground
   - form-control → flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm
   - alert → rounded-lg border p-4

Templates to refactor (all under src/main/resources/templates/):
- login.html, register.html
- products/list.html, products/detail.html
- seller/products.html
- orders/confirm.html, orders/my-orders.html, orders/detail.html
- error/400.html, error/403.html, error/404.html, error/500.html

Do NOT change Thymeleaf data-binding logic, form actions, or th:each loops.
Only change styling classes and structural wrappers.
```

**COMMIT:**
```bash
git add src/main/resources/templates/
git commit -m "refactor(templates): migrate all 12 templates to Tailwind CSS"
```

---

### STEP 2.2 — Create Landing Page with shadcn/ui Style

**File to CREATE:** `src/main/resources/templates/index.html`

**EXACT PROMPT TO EXECUTE:**

```
Create src/main/resources/templates/index.html for the ShopEase landing page using
Tailwind CSS with shadcn/ui-inspired design.

Use layout fragments. Sections:

1. Hero Section:
   - Full-width: min-h-[70vh] flex items-center justify-center
   - Gradient background: bg-gradient-to-br from-slate-900 via-purple-900 to-slate-900
   - Centered content: text-center max-w-4xl mx-auto px-4
   - Large heading: text-4xl md:text-6xl font-bold text-white tracking-tight
     "Your One-Stop Mini Marketplace"
   - Subheading: text-xl text-slate-300 mt-6 max-w-2xl mx-auto
     "Discover quality products from trusted sellers..."
   - CTA buttons: flex gap-4 justify-center mt-8
     • "Browse Products" → primary button style, link to /products
     • "Get Started" → outline button (border-white text-white hover:bg-white/10), link to /register
       Only show when NOT authenticated

2. Stats Section:
   - py-16 bg-white
   - max-w-7xl mx-auto px-4
   - grid grid-cols-1 md:grid-cols-3 gap-8 text-center
   - Each stat:
     • Lucide icon (package, store, shopping-cart) in text-primary text-4xl
     • Number: text-4xl font-bold text-foreground (${productCount}, ${sellerCount}, ${orderCount})
     • Label: text-muted-foreground (Products, Sellers, Orders)

3. Featured Products:
   - py-16 bg-slate-50
   - Container with section header: "Featured Products" + "View All →" link
   - grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6
   - Product cards (shadcn card style):
     • rounded-xl border bg-card shadow hover:shadow-lg transition
     • Image placeholder: h-48 bg-gradient-to-br from-slate-100 to-slate-200 
       flex items-center justify-center, Lucide icon based on category
     • Body: p-4, product name (font-semibold), price (text-lg font-bold text-primary)
     • Footer: "View Details" button

4. Categories Section:
   - py-16 bg-white
   - "Shop by Category" heading
   - grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4
   - Category cards: group cursor-pointer rounded-xl border p-6 text-center
     hover:border-primary hover:shadow-md transition
     • Lucide icon (headphones, smartphone, home, glasses, book-open, dumbbell)
     • Category name
     • Each links to /products?category=X

5. How It Works:
   - py-16 bg-slate-50
   - 3 columns: grid grid-cols-1 md:grid-cols-3 gap-8
   - Each step: text-center
     • Number in circle: w-12 h-12 rounded-full bg-primary text-primary-foreground
     • Icon below: Lucide search, shopping-cart, smile
     • Step title + description

Include th:replace for head('ShopEase - Home'), navbar, footer, scripts.
Add <script>lucide.createIcons();</script> before closing body.
```

**COMMIT:**
```bash
git add src/main/resources/templates/index.html
git commit -m "feat(ui): add shadcn/ui-style landing page with Tailwind"
```

---

### STEP 2.3 — Redesign Product List Page

**File to MODIFY:** `src/main/resources/templates/products/list.html`

**EXACT PROMPT TO EXECUTE:**

```
Redesign src/main/resources/templates/products/list.html using Tailwind CSS with
shadcn/ui component patterns.

Structure:

1. Page header:
   - flex items-center justify-between py-8
   - "Product Catalogue" (text-3xl font-bold)
   - Product count badge (rounded-full bg-primary/10 text-primary px-3 py-1 text-sm)

2. Search & Filter Bar:
   - rounded-xl border bg-card p-4 mb-6
   - Form GET to /products
   - flex flex-col md:flex-row gap-4
   - Search input: shadcn input style with Lucide "search" icon
     flex h-10 w-full md:w-80 rounded-md border border-input bg-background px-3 py-2 pl-10
   - Sort dropdown: shadcn select style
     h-10 rounded-md border border-input bg-background px-3
     Options: Newest, Price Low→High, Price High→Low, Name A-Z
   - Submit button: primary button with Lucide "filter" icon

3. Category filter pills:
   - flex flex-wrap gap-2 mb-6
   - "All" pill: rounded-full px-4 py-2 text-sm font-medium
     Active: bg-primary text-primary-foreground
     Inactive: bg-secondary text-secondary-foreground hover:bg-secondary/80
   - One pill per category from ${categories}
   - Links preserve search param

4. Product Grid:
   - grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6
   - Product card (th:each):
     • group rounded-xl border bg-card overflow-hidden hover:shadow-lg transition
     • Image area: h-48 bg-gradient-to-br from-slate-100 to-slate-200 
       flex items-center justify-center
       Lucide icon by category (headphones, smartphone, home, glasses, book-open, dumbbell)
     • Body: p-4 space-y-2
       - Name: font-semibold line-clamp-1
       - Description: text-sm text-muted-foreground line-clamp-2
       - Category badge: inline-flex rounded-full bg-secondary px-2 py-0.5 text-xs
       - Price: text-xl font-bold text-primary
       - Stock: with colored dot indicator (green/yellow/red)
     • Footer: p-4 pt-0
       - "View Details" button: w-full secondary button style

5. Empty state:
   - th:if products.isEmpty()
   - text-center py-16
   - Lucide "search" icon (w-16 h-16 text-muted-foreground mx-auto)
   - "No products found" heading
   - "Clear filters" link

6. Pagination:
   - flex justify-center gap-2 mt-8
   - Rounded buttons for page numbers

Keep all existing Thymeleaf bindings.
Add <script>lucide.createIcons();</script> at the end.
```

**COMMIT:**
```bash
git add src/main/resources/templates/products/list.html
git commit -m "style(products): redesign list page with Tailwind and shadcn/ui cards"
```

---

### STEP 2.4 — Redesign Product Detail Page

**File to MODIFY:** `src/main/resources/templates/products/detail.html`

**EXACT PROMPT TO EXECUTE:**

```
Redesign src/main/resources/templates/products/detail.html with Tailwind CSS shadcn/ui style.

Layout:

1. Breadcrumb:
   - flex items-center gap-2 text-sm text-muted-foreground py-4
   - Links: Products > ${product.category} > current (font-medium text-foreground)

2. Two-column layout:
   - grid grid-cols-1 lg:grid-cols-2 gap-8 py-8

   Left column:
   - rounded-xl border bg-card overflow-hidden
   - Image placeholder: aspect-square bg-gradient-to-br from-slate-100 to-slate-200
     flex items-center justify-center
     Large Lucide icon by category (w-32 h-32 text-muted-foreground)
   - Category badge below: inline-flex rounded-full bg-secondary px-3 py-1 text-sm mt-4

   Right column:
   - space-y-6
   - Product name: text-3xl font-bold
   - Seller: flex items-center gap-2 text-muted-foreground
     Lucide "store" icon + "Sold by ${product.sellerUsername}"
   - Price: text-4xl font-bold text-primary
   - Availability badge:
     • Available: bg-green-100 text-green-800 rounded-full px-3 py-1
     • Unavailable: bg-red-100 text-red-800 rounded-full px-3 py-1
   - Stock with progress bar:
     • Label: "Stock: X units"
     • Progress: h-2 rounded-full bg-secondary overflow-hidden
       Inner div: width based on %, bg-green-500 / bg-yellow-500 / bg-red-500
   - Description card:
     rounded-xl border bg-card p-6
     text-muted-foreground
   - Buy Now form (only for BUYER):
     rounded-xl border bg-card p-6
     • "Quick Purchase" heading
     • Quantity input with - / + buttons styled
     • "Add to Cart" primary button with Lucide "shopping-cart" icon
     • Include CSRF token

3. Back link:
   - flex items-center gap-2 text-sm text-muted-foreground mt-8 hover:text-foreground
   - Lucide "arrow-left" icon + "Back to Products"

Keep form bindings and security checks.
Add lucide.createIcons() script.
```

**COMMIT:**
```bash
git add src/main/resources/templates/products/detail.html
git commit -m "style(products): redesign detail page with Tailwind shadcn/ui layout"
```

---

### STEP 2.5 — Redesign Login and Register Pages

**Files to MODIFY:**
- `src/main/resources/templates/login.html`
- `src/main/resources/templates/register.html`

**EXACT PROMPT TO EXECUTE:**

```
Redesign login.html and register.html with Tailwind CSS shadcn/ui authentication style.

login.html:
- min-h-screen with two-column layout: grid grid-cols-1 lg:grid-cols-2

  Left column (hidden lg:flex):
  - bg-gradient-to-br from-slate-900 via-purple-900 to-slate-900
  - flex flex-col items-center justify-center p-12
  - Lucide "shopping-bag" icon (w-16 h-16 text-white)
  - "Welcome to ShopEase" (text-3xl font-bold text-white mt-6)
  - Tagline (text-slate-300 text-center)
  - 3 feature items with icons:
    • Lucide "shield-check" + "Secure Shopping"
    • Lucide "package" + "Quality Products"
    • Lucide "truck" + "Fast Delivery"

  Right column:
  - flex items-center justify-center p-8
  - max-w-md w-full mx-auto
  - Card: rounded-xl border bg-card shadow-lg p-8
    • "Sign In" heading (text-2xl font-bold)
    • "Enter your credentials" (text-muted-foreground text-sm)
    • Alert messages:
      - Logged out: success alert (bg-green-50 border-green-200 text-green-800)
      - Registered: success alert
      - Error: error alert (bg-red-50 border-red-200 text-red-800)
    • Form POST /login:
      - Username input with Lucide "user" icon
        Label + shadcn input style
      - Password input with Lucide "lock" icon
      - Remember me checkbox: flex items-center gap-2
      - Submit: primary button w-full "Sign In"
    • Register link: text-center text-sm text-muted-foreground
      "Don't have an account?" + link to /register

register.html:
- Same two-column layout
- Left: "Join ShopEase Today" with benefits list
- Right form:
  • "Create Account" heading
  • Username, Email (Lucide "mail"), Password inputs
  • Role select dropdown styled as shadcn select
  • Submit button: "Create Account"
  • Sign In link

Keep all form actions, th:object bindings, validation errors.
Add lucide.createIcons() script.
```

**COMMIT:**
```bash
git add src/main/resources/templates/login.html
git add src/main/resources/templates/register.html
git commit -m "style(auth): redesign login/register with Tailwind shadcn/ui style"
```

---

### STEP 2.6 — Redesign Error Pages

**Files to MODIFY:** `src/main/resources/templates/error/*.html`

**EXACT PROMPT TO EXECUTE:**

```
Redesign error pages (400, 403, 404, 500) with Tailwind CSS shadcn/ui style.

Each error page:

1. Use layout fragments (head, navbar, footer, scripts)

2. Main content:
   - min-h-[60vh] flex items-center justify-center
   - max-w-md mx-auto text-center px-4

3. Error icon (Lucide, w-24 h-24 mx-auto):
   - 400: "frown" (text-blue-500)
   - 403: "shield-x" (text-red-500)
   - 404: "search" (text-yellow-500)
   - 500: "alert-triangle" (text-red-500)

4. Error code watermark:
   - text-[10rem] font-bold text-muted/10 absolute

5. Error heading (text-2xl font-bold mt-6):
   - 400: "Bad Request"
   - 403: "Access Denied"
   - 404: "Page Not Found"
   - 500: "Server Error"

6. Error message (text-muted-foreground mt-2)

7. Action buttons (flex gap-4 justify-center mt-8):
   - All: "Back to Home" primary button with Lucide "home" icon
   - 403 only: "Sign In" secondary button with Lucide "log-in" icon

Add lucide.createIcons() script.
```

**COMMIT:**
```bash
git add src/main/resources/templates/error/
git commit -m "style(error): redesign error pages with Tailwind shadcn/ui"
```

---

### PHASE 2 COMPLETION

```bash
git push -u origin feature/jony/enhance-templates
```

**Create PR-E2: `feature/jony/enhance-templates` → `develop`**
- Reviewer: skt

---

### STEP 2.7 — Unit & Integration Tests for Phase 2

**Files to CREATE:**
- `src/test/java/com/mini_markerplace/shopease/controller/TemplateRenderingTest.java`
- `src/test/java/com/mini_markerplace/shopease/controller/AuthControllerTemplateTest.java`
- `src/test/java/com/mini_markerplace/shopease/controller/ErrorPageTest.java`

**EXACT PROMPT TO EXECUTE:**

```
Create integration tests to verify that all refactored templates render correctly
after the Tailwind CSS migration.

1. TemplateRenderingTest.java (@WebMvcTest — multi-controller):
   @WebMvcTest({ProductController.class, HomeController.class})
   @Import(SecurityConfig.class)
   @MockBean all required services and repositories
   
   Test cases (8 tests):
   - index_rendersWithLayoutFragments — GET / → 200, contains "ShopEase" branding
   - index_containsTailwindCDN — response body contains "cdn.tailwindcss.com"
   - index_containsLucideIcons — response body contains "lucide" script
   - productList_rendersWithTailwindClasses — GET /products (authenticated) → 200, 
     contains Tailwind classes like "max-w-7xl", "rounded-xl"
   - productList_containsSearchForm — response contains search input with proper name
   - productList_containsCategoryPills — response contains category filter elements
   - productDetail_rendersWithTailwindLayout — GET /products/1 (authenticated) → 200
   - productDetail_containsBreadcrumb — response contains breadcrumb navigation

2. AuthControllerTemplateTest.java (@WebMvcTest(AuthController.class)):
   @Import(SecurityConfig.class)
   @MockBean UserService, CustomUserDetailsService
   
   Test cases (6 tests):
   - loginPage_rendersWithTailwindDesign — GET /login → 200, contains "Sign In"
   - loginPage_containsTwoColumnLayout — response contains "lg:grid-cols-2"
   - loginPage_showsLogoutMessage — GET /login?logout → contains success alert
   - loginPage_showsErrorMessage — GET /login?error → contains error alert
   - registerPage_rendersWithTailwindDesign — GET /register → 200, contains "Create Account"
   - registerPage_containsRoleSelector — response contains role select dropdown

3. ErrorPageTest.java (@WebMvcTest):
   Test cases (4 tests):
   - error404_rendersWithTailwindLayout — verify 404 page uses layout fragments
   - error403_showsAccessDenied — verify "Access Denied" text rendered
   - error400_showsBadRequest — verify "Bad Request" text rendered
   - error500_showsServerError — verify "Server Error" text rendered

All tests use MockMvc.
Verify that Thymeleaf fragment resolution works (no TemplateInputException).
Verify presence of Tailwind CDN in rendered output.
```

**COMMIT:**
```bash
git add src/test/java/com/mini_markerplace/shopease/controller/TemplateRenderingTest.java
git add src/test/java/com/mini_markerplace/shopease/controller/AuthControllerTemplateTest.java
git add src/test/java/com/mini_markerplace/shopease/controller/ErrorPageTest.java
git commit -m "test: add template rendering tests for Tailwind CSS migration"
```

**Run all tests to verify:**
```bash
mvn clean test
# Expected: all existing + Phase 1 + 18 new Phase 2 tests pass (0 failures)
```

---

### STEP 2.8 — Docker & CI/CD Updates for Phase 2

**Files to MODIFY:**
- `.github/workflows/ci.yml`

**EXACT PROMPT TO EXECUTE:**

```
Update CI pipeline to add template validation step after Phase 2.

Add a new step after the test steps in .github/workflows/ci.yml:

    - name: Validate Thymeleaf templates
      run: mvn spring-boot:run &
           sleep 30 &&
           curl -f http://localhost:8080/ &&
           curl -f http://localhost:8080/login &&
           curl -f http://localhost:8080/register &&
           kill %1
      env:
        DB_URL:  jdbc:postgresql://localhost:5432/shopease_test
        DB_USER: postgres
        DB_PASS: postgres
      continue-on-error: true

This smoke-tests that the Thymeleaf templates render without errors.
```

**COMMIT:**
```bash
git add .github/workflows/ci.yml
git commit -m "ci: add template smoke-test step for Thymeleaf validation"
```

---

## PHASE 3 — skt: Admin & Seller Backend <a name="phase-3"></a>

### Prerequisites
- PR-E2 must be **merged to develop**

### Branch: `feature/skt/enhance-admin`

```bash
git checkout develop
git pull origin develop
git checkout -b feature/skt/enhance-admin
```

---

### STEP 3.1 — Create AdminService

**File to CREATE:** `src/main/java/com/mini_markerplace/shopease/service/AdminService.java`

**EXACT PROMPT TO EXECUTE:**

```
Create the AdminService and supporting repository queries for ShopEase.

1. Create AuditLogRepository.java if not exists:
   src/main/java/com/mini_markerplace/shopease/repository/AuditLogRepository.java
   Add: List<AuditLog> findTop10ByOrderByCreatedAtDesc();

2. Add to OrderRepository.java:
   @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o")
   BigDecimal sumTotalAmount();
   
   List<Order> findTop5ByOrderByCreatedAtDesc();
   long countByStatus(Order.OrderStatus status);
   List<Order> findAllByOrderByCreatedAtDesc();

3. Add to ProductRepository.java:
   long countByStockLessThan(int threshold);

4. Create AdminService.java with:
   - listAllUsers(): List<UserResponse>
   - toggleUserStatus(Long userId): void
   - listAllOrders(): List<Order>
   - updateOrderStatus(Long orderId, Order.OrderStatus status): void
   - getDashboardStats(): Map<String, Object> with:
     totalUsers, totalProducts, totalOrders, totalRevenue, pendingOrders,
     lowStockProducts, recentOrders, recentAuditLogs
```

**COMMIT:**
```bash
git add src/main/java/com/mini_markerplace/shopease/service/AdminService.java
git add src/main/java/com/mini_markerplace/shopease/repository/
git commit -m "feat(admin): add AdminService with dashboard stats"
```

---

### STEP 3.2 — Create AdminController

**File to CREATE:** `src/main/java/com/mini_markerplace/shopease/controller/AdminController.java`

**EXACT PROMPT TO EXECUTE:**

```
Create AdminController with these endpoints:

@Controller @RequestMapping("/admin") @RequiredArgsConstructor
- GET /admin → "admin/dashboard" with getDashboardStats()
- GET /admin/users → "admin/users" with listAllUsers()
- POST /admin/users/{id}/toggle → redirect /admin/users
- GET /admin/orders → "admin/orders" with listAllOrders()
- POST /admin/orders/{id}/status → redirect /admin/orders
```

**COMMIT:**
```bash
git add src/main/java/com/mini_markerplace/shopease/controller/AdminController.java
git commit -m "feat(admin): add AdminController with CRUD endpoints"
```

---

### STEP 3.3 — Create SellerStatsResponse and Enhance Seller Features

**EXACT PROMPT TO EXECUTE:**

```
Create SellerStatsResponse DTO and enhance seller features:

1. Create dto/SellerStatsResponse.java:
   totalProducts, totalUnitsSold, totalRevenue, ordersReceived, lowStockCount

2. Create/update OrderItemRepository with:
   List<OrderItem> findByProductSellerId(Long sellerId);

3. Add to OrderRepository:
   @Query for findOrdersBySellerId

4. Add to ProductService:
   SellerStatsResponse getSellerStats(String sellerUsername)

5. Add to ProductRepository:
   List<Product> findBySellerId(Long sellerId);

6. Modify SellerController:
   - Add stats to sellerProducts()
   - Add /seller/orders GET endpoint
   - Add /seller/orders/{id}/status POST endpoint
```

**COMMIT:**
```bash
git add src/main/java/com/mini_markerplace/shopease/dto/SellerStatsResponse.java
git add src/main/java/com/mini_markerplace/shopease/repository/
git add src/main/java/com/mini_markerplace/shopease/service/ProductService.java
git add src/main/java/com/mini_markerplace/shopease/controller/SellerController.java
git commit -m "feat(seller): add SellerStatsResponse and order management"
```

---

### STEP 3.4 — Create ProfileController

**File to CREATE:** `src/main/java/com/mini_markerplace/shopease/controller/ProfileController.java`

**EXACT PROMPT TO EXECUTE:**

```
Create ProfileController:

@Controller @RequiredArgsConstructor
@GetMapping("/profile")
- Load user from principal
- Add role-specific stats (orderCount for buyer, productCount for seller)
- Return "profile"

Add to OrderRepository: List<Order> findByBuyerId(Long buyerId);
```

**COMMIT:**
```bash
git add src/main/java/com/mini_markerplace/shopease/controller/ProfileController.java
git commit -m "feat(profile): add ProfileController with role-specific stats"
```

---

### STEP 3.5 — Update SecurityConfig

**EXACT PROMPT TO EXECUTE:**

```
Update SecurityConfig.java to add:
.requestMatchers("/admin/**").hasRole("ADMIN")
.requestMatchers("/seller/**").hasAnyRole("ADMIN", "SELLER")
.requestMatchers("/profile").authenticated()

Place BEFORE .anyRequest().authenticated()
```

**COMMIT:**
```bash
git add src/main/java/com/mini_markerplace/shopease/config/SecurityConfig.java
git commit -m "feat(security): add role-based URL protection"
```

---

### PHASE 3 COMPLETION

```bash
git push -u origin feature/skt/enhance-admin
```

---

### STEP 3.6 — Unit & Integration Tests for Phase 3

**Files to CREATE:**
- `src/test/java/com/mini_markerplace/shopease/service/AdminServiceEnhancementTest.java`
- `src/test/java/com/mini_markerplace/shopease/controller/AdminControllerTest.java`
- `src/test/java/com/mini_markerplace/shopease/controller/SellerControllerEnhancementTest.java`
- `src/test/java/com/mini_markerplace/shopease/controller/ProfileControllerTest.java`
- `src/test/java/com/mini_markerplace/shopease/service/ProductServiceSellerStatsTest.java`

**EXACT PROMPT TO EXECUTE:**

```
Create comprehensive unit and integration tests for Phase 3 enhancements.

1. AdminServiceEnhancementTest.java (Unit Test — @ExtendWith(MockitoExtension.class)):
   @Mock UserRepository, OrderRepository, ProductRepository, AuditLogRepository
   @InjectMocks AdminService
   
   Test cases (10 tests):
   - listAllUsers_returnsAllUsersAsDTOs — verify toResponse mapping
   - toggleUserStatus_activatesInactiveUser — active=false → true
   - toggleUserStatus_deactivatesActiveUser — active=true → false
   - toggleUserStatus_nonExistentUser_throwsException — ResourceNotFoundException
   - listAllOrders_returnsSortedOrders — verify findAllByOrderByCreatedAtDesc
   - updateOrderStatus_pendingToConfirmed — PENDING → CONFIRMED
   - updateOrderStatus_confirmedToShipped — CONFIRMED → SHIPPED
   - updateOrderStatus_nonExistentOrder_throwsException — ResourceNotFoundException
   - getDashboardStats_returnsAllMetrics — verify map contains: totalUsers, 
     totalProducts, totalOrders, totalRevenue, pendingOrders, lowStockProducts,
     recentOrders, recentAuditLogs
   - getDashboardStats_withEmptyData_returnsZeroes — all counts 0, revenue BigDecimal.ZERO

2. AdminControllerTest.java (Integration Test — @WebMvcTest(AdminController.class)):
   @Import(SecurityConfig.class)
   @MockBean AdminService, CustomUserDetailsService
   
   Test cases (8 tests):
   - dashboard_asAdmin_returnsOkWithStats — @WithMockUser(roles="ADMIN") GET /admin → 200
   - dashboard_asSeller_returnsForbidden — @WithMockUser(roles="SELLER") GET /admin → 403
   - dashboard_asBuyer_returnsForbidden — @WithMockUser(roles="BUYER") GET /admin → 403
   - dashboard_unauthenticated_redirectsToLogin — GET /admin → 302 /login
   - listUsers_asAdmin_returnsOkWithUsers — GET /admin/users → 200, has "users" attr
   - toggleUser_asAdmin_redirectsToUsers — POST /admin/users/1/toggle → 302 /admin/users
   - listOrders_asAdmin_returnsOkWithOrders — GET /admin/orders → 200
   - updateOrderStatus_asAdmin_redirectsToOrders — POST /admin/orders/1/status → 302

3. SellerControllerEnhancementTest.java (Integration Test — @WebMvcTest(SellerController.class)):
   @Import(SecurityConfig.class)
   @MockBean ProductService, CustomUserDetailsService
   
   Test cases (7 tests):
   - sellerProducts_asSeller_returnsOkWithStats — @WithMockUser(roles="SELLER") 
     GET /seller/products → 200, has "stats" attribute
   - sellerProducts_asBuyer_returnsForbidden — @WithMockUser(roles="BUYER") → 403
   - sellerOrders_asSeller_returnsOk — GET /seller/orders → 200
   - sellerOrders_asBuyer_returnsForbidden — → 403
   - updateSellerOrderStatus_asSeller_redirects — POST /seller/orders/1/status → 302
   - createProduct_asSeller_redirectsOnSuccess — POST /seller/products → 302
   - deleteProduct_asSeller_redirectsOnSuccess — POST /seller/products/1/delete → 302

4. ProfileControllerTest.java (Integration Test — @WebMvcTest(ProfileController.class)):
   @Import(SecurityConfig.class)
   @MockBean UserRepository, OrderRepository, ProductRepository, CustomUserDetailsService
   
   Test cases (5 tests):
   - profile_authenticated_returnsOk — @WithMockUser GET /profile → 200
   - profile_unauthenticated_redirectsToLogin — GET /profile → 302
   - profile_asBuyer_hasOrderCount — model has "orderCount" attribute
   - profile_asSeller_hasProductCount — model has "productCount" attribute
   - profile_containsUserInfo — model has "user" attribute with username

5. ProductServiceSellerStatsTest.java (Unit Test — @ExtendWith(MockitoExtension.class)):
   @Mock ProductRepository, UserRepository, OrderItemRepository
   @InjectMocks ProductService
   
   Test cases (5 tests):
   - getSellerStats_returnsCorrectTotals — verify totalProducts, totalUnitsSold, etc.
   - getSellerStats_withNoProducts_returnsZeroes — empty product list
   - getSellerStats_withNoOrders_returnsZeroSold — no order items
   - getSellerStats_lowStockCount_calculated — products with stock < 10
   - getSellerStats_nonExistentSeller_throwsException — ResourceNotFoundException

Use @WithMockUser annotation for role-specific tests.
Include @WithCsrf for POST requests in integration tests.
```

**COMMIT:**
```bash
git add src/test/java/com/mini_markerplace/shopease/service/AdminServiceEnhancementTest.java
git add src/test/java/com/mini_markerplace/shopease/controller/AdminControllerTest.java
git add src/test/java/com/mini_markerplace/shopease/controller/SellerControllerEnhancementTest.java
git add src/test/java/com/mini_markerplace/shopease/controller/ProfileControllerTest.java
git add src/test/java/com/mini_markerplace/shopease/service/ProductServiceSellerStatsTest.java
git commit -m "test: add unit and integration tests for Phase 3 admin/seller enhancements"
```

**Run all tests to verify:**
```bash
mvn clean test
# Expected: all existing + Phase 1 + Phase 2 + 35 new Phase 3 tests pass (0 failures)
```

---

### STEP 3.7 — Docker & CI/CD Updates for Phase 3

**Files to MODIFY:**
- `.github/workflows/ci.yml`
- `Dockerfile`
- `docker-compose.yml`

**EXACT PROMPT TO EXECUTE:**

```
Update Docker and CI/CD for Phase 3 (admin/seller features).

1. Dockerfile — Add curl for health checks:

   FROM eclipse-temurin:17-jre
   WORKDIR /app
   RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*
   COPY --from=builder /app/target/*.jar app.jar
   ENTRYPOINT ["java", "-jar", "app.jar"]

2. docker-compose.yml — Add SPRING_PROFILES_ACTIVE and admin user env vars:

   app:
     build: .
     ports:
       - "8080:8080"
     environment:
       DB_URL: jdbc:postgresql://db:5432/shopease
       DB_USER: postgres
       DB_PASS: postgres
       SPRING_JPA_HIBERNATE_DDL_AUTO: update
       SPRING_PROFILES_ACTIVE: ${SPRING_PROFILES_ACTIVE:-default}
     depends_on:
       db:
         condition: service_healthy
     healthcheck:
       test: ["CMD", "curl", "-f", "http://localhost:8080/"]
       interval: 30s
       timeout: 10s
       retries: 3
       start_period: 40s

3. .github/workflows/ci.yml — Add role-based access validation:

   Add step after test steps:
   
     - name: Validate role-based access control
       run: |
         mvn spring-boot:run &
         APP_PID=$!
         sleep 30
         # Verify admin endpoint requires auth
         HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/admin/users)
         if [ "$HTTP_CODE" != "302" ]; then echo "FAIL: /admin/users should redirect"; exit 1; fi
         # Verify seller endpoint requires auth
         HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/seller/products)
         if [ "$HTTP_CODE" != "302" ]; then echo "FAIL: /seller/products should redirect"; exit 1; fi
         # Verify home is publicly accessible
         HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/)
         if [ "$HTTP_CODE" != "200" ]; then echo "FAIL: / should be 200"; exit 1; fi
         kill $APP_PID
       env:
         DB_URL:  jdbc:postgresql://localhost:5432/shopease_test
         DB_USER: postgres
         DB_PASS: postgres
       continue-on-error: true
```

**COMMIT:**
```bash
git add .github/workflows/ci.yml
git add Dockerfile
git add docker-compose.yml
git commit -m "ci: add role-based access validation and Docker health check improvements"
```

---

## PHASE 4 — jony: shadcn/ui Analytics Dashboards <a name="phase-4"></a>

### Prerequisites
- PR-E3 must be **merged to develop**

### Branch: `feature/jony/enhance-views`

```bash
git checkout develop
git pull origin develop
git checkout -b feature/jony/enhance-views
```

---

### STEP 4.1 — Create Admin Dashboard with shadcn/ui Analytics

**File to CREATE:** `src/main/resources/templates/admin/dashboard.html`

**EXACT PROMPT TO EXECUTE:**

```
Create src/main/resources/templates/admin/dashboard.html with modern shadcn/ui analytics design.

Use Tailwind CSS layout fragments.

1. Page Header:
   - flex items-center justify-between py-8
   - "Admin Dashboard" (text-3xl font-bold) with Lucide "layout-dashboard" icon
   - Breadcrumb: Home / Admin / Dashboard

2. KPI Stats Cards Row:
   - grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8
   - Each card (shadcn stat card pattern):
     • rounded-xl border bg-card p-6 shadow-sm
     • Header row: flex items-center justify-between
       - Label: text-sm font-medium text-muted-foreground
       - Icon: Lucide icon (text-muted-foreground)
     • Value: text-3xl font-bold mt-2
     • Trend line: text-xs text-muted-foreground with arrow
   
   Cards:
   - Total Users: Lucide "users", ${stats.totalUsers}, "Active accounts"
   - Total Products: Lucide "package", ${stats.totalProducts}, "${stats.lowStockProducts} low stock"
   - Total Orders: Lucide "shopping-cart", ${stats.totalOrders}, "${stats.pendingOrders} pending"
   - Total Revenue: Lucide "dollar-sign", formatted ${stats.totalRevenue}, "All time"

3. Warning Alerts (if stats.pendingOrders > 0 or stats.lowStockProducts > 0):
   - grid grid-cols-1 md:grid-cols-2 gap-4 mb-8
   - Pending orders alert: rounded-lg border-l-4 border-yellow-500 bg-yellow-50 p-4
     Lucide "alert-triangle" icon + "${stats.pendingOrders} orders awaiting confirmation"
   - Low stock alert: rounded-lg border-l-4 border-red-500 bg-red-50 p-4
     Lucide "alert-circle" icon + "${stats.lowStockProducts} products running low"

4. Two-Column Analytics Section:
   - grid grid-cols-1 lg:grid-cols-7 gap-6

   Left (lg:col-span-4) — Recent Orders:
   - rounded-xl border bg-card shadow-sm
   - Header: p-6 border-b flex justify-between
     "Recent Orders" (font-semibold) + "View All →" link
   - Table: w-full
     - Headers: Order, Customer, Status, Amount, Date
     - th:each on ${stats.recentOrders}
     - Status badges: shadcn badge style by status
     - Hover effect: hover:bg-muted/50

   Right (lg:col-span-3) — Activity Feed:
   - rounded-xl border bg-card shadow-sm
   - Header: "Activity Feed" (font-semibold)
   - List of audit logs:
     - Each: flex gap-3 p-4 border-b last:border-0
     - Timeline dot: w-2 h-2 rounded-full bg-primary
     - Action text + timestamp

5. Quick Actions Bar:
   - flex gap-4 mt-8
   - "Manage Users" button with Lucide "users" icon → /admin/users
   - "Manage Orders" button with Lucide "package" icon → /admin/orders

Add lucide.createIcons() script at end.
```

**COMMIT:**
```bash
git add src/main/resources/templates/admin/dashboard.html
git commit -m "feat(admin): add shadcn/ui analytics dashboard"
```

---

### STEP 4.2 — Create Admin Users Table

**File to CREATE:** `src/main/resources/templates/admin/users.html`

**EXACT PROMPT TO EXECUTE:**

```
Create src/main/resources/templates/admin/users.html with shadcn/ui data table design.

1. Page header with back link to /admin

2. Card wrapper: rounded-xl border bg-card shadow-sm overflow-hidden

3. Table header with title + user count badge

4. shadcn/ui Data Table:
   - Full width, clean design
   - Headers: bg-muted/50 text-muted-foreground text-xs uppercase tracking-wider
   - Columns: ID, User, Email, Roles, Status, Joined, Actions
   - User column: flex items-center gap-3
     • Avatar circle with initial
     • Username (font-medium)
   - Roles: badges (Admin=red, Seller=blue, Buyer=green)
   - Status: badge-success/badge-secondary
   - Actions: toggle form with button
     • Deactivate (yellow) / Activate (green)
     • Disable for current admin

5. Empty state if needed

Include CSRF tokens, lucide icons.
```

**COMMIT:**
```bash
git add src/main/resources/templates/admin/users.html
git commit -m "feat(admin): add shadcn/ui user management table"
```

---

### STEP 4.3 — Create Admin Orders Table

**File to CREATE:** `src/main/resources/templates/admin/orders.html`

**EXACT PROMPT TO EXECUTE:**

```
Create src/main/resources/templates/admin/orders.html with shadcn/ui data table.

1. Page header with back link, order count badge

2. shadcn/ui Data Table in card:
   - Headers: Order ID, Customer, Items, Total, Status, Date, Actions
   - Status badges by order status:
     • PENDING: bg-yellow-100 text-yellow-800
     • CONFIRMED: bg-blue-100 text-blue-800
     • SHIPPED: bg-green-100 text-green-800
   - Actions: status update buttons
     • PENDING: "Confirm" button (blue)
     • CONFIRMED: "Ship" button (green)
     • SHIPPED: checkmark icon

3. Include CSRF tokens for forms

4. Empty state with Lucide "inbox" icon

Add lucide.createIcons() script.
```

**COMMIT:**
```bash
git add src/main/resources/templates/admin/orders.html
git commit -m "feat(admin): add shadcn/ui order management table"
```

---

### STEP 4.4 — Create Seller Dashboard with Analytics

**File to MODIFY:** `src/main/resources/templates/seller/products.html`

**EXACT PROMPT TO EXECUTE:**

```
Redesign seller/products.html with shadcn/ui analytics dashboard design.

1. Page header: "Seller Dashboard" with Lucide "store" icon

2. KPI Stats Row (4 cards, shadcn style):
   - Total Products: Lucide "package", ${stats.totalProducts}
   - Units Sold: Lucide "trending-up", ${stats.totalUnitsSold}
   - Revenue: Lucide "dollar-sign", formatted ${stats.totalRevenue}
   - Orders: Lucide "shopping-bag", ${stats.ordersReceived}

3. Low Stock Alert (if stats.lowStockCount > 0):
   - rounded-lg border-l-4 border-orange-500 bg-orange-50 p-4
   - Lucide "alert-triangle" + warning message

4. Add Product Section:
   - Collapsible card with Lucide "plus" trigger
   - Form inside with Tailwind inputs
   - Category dropdown styled as shadcn select

5. Products Table (shadcn data table):
   - Headers: Product, Category, Price, Stock, Status, Actions
   - Stock column: color-coded (red < 10, yellow < 30, green >= 30)
   - Actions: View + Delete buttons

6. Link to seller orders: /seller/orders

Add lucide.createIcons() script.
```

**COMMIT:**
```bash
git add src/main/resources/templates/seller/products.html
git commit -m "style(seller): redesign dashboard with shadcn/ui analytics"
```

---

### STEP 4.5 — Create Seller Orders Template

**File to CREATE:** `src/main/resources/templates/seller/orders.html`

**EXACT PROMPT TO EXECUTE:**

```
Create seller/orders.html with shadcn/ui design.

1. Page header with back link to /seller/products

2. Info card explaining seller orders

3. Data table with orders containing seller's products

4. Status update actions (same as admin)

5. Empty state if no orders

Include lucide icons and CSRF tokens.
```

**COMMIT:**
```bash
git add src/main/resources/templates/seller/orders.html
git commit -m "feat(seller): add seller orders template"
```

---

### STEP 4.6 — Create Profile Page

**File to CREATE:** `src/main/resources/templates/profile.html`

**EXACT PROMPT TO EXECUTE:**

```
Create profile.html with shadcn/ui card design.

1. max-w-2xl mx-auto py-8

2. Profile Card:
   - rounded-xl border bg-card shadow-sm p-8
   - Avatar: w-24 h-24 rounded-full bg-gradient-to-br from-primary to-primary/60
     centered initial letter (text-4xl text-white)
   - Username: text-2xl font-bold mt-4
   - Email: text-muted-foreground with Lucide "mail" icon
   - Role badges
   - Member since with Lucide "calendar" icon

3. Activity Card:
   - Stats based on role
   - Buyer: order count with link to /my-orders
   - Seller: product count with link to /seller/products

4. Account Status card with badge

Add lucide.createIcons() script.
```

**COMMIT:**
```bash
git add src/main/resources/templates/profile.html
git commit -m "feat(profile): add shadcn/ui profile page"
```

---

### STEP 4.7 — Enhance Order Templates

**Files to MODIFY:**
- `orders/detail.html` — Add status timeline with Lucide icons
- `orders/confirm.html` — Add celebration design with Lucide "check-circle"
- `orders/my-orders.html` — Add summary stats and filter tabs

**EXACT PROMPT TO EXECUTE:**

```
Enhance order templates with Tailwind and shadcn/ui design:

1. orders/detail.html:
   - Status timeline: flex justify-between with circles and connecting line
     • Lucide icons: clock (pending), check (confirmed), truck (shipped)
     • Active/completed/future states with color changes

2. orders/confirm.html:
   - Celebration: large Lucide "check-circle" with animation
   - Order summary card
   - "What's next" section with steps

3. orders/my-orders.html:
   - Summary stats at top: total orders, total spent
   - Filter tabs: All, Pending, Confirmed, Shipped
   - Order cards with shadcn badge styling

Add lucide.createIcons() script to all.
```

**COMMIT:**
```bash
git add src/main/resources/templates/orders/
git commit -m "style(orders): enhance templates with Tailwind shadcn/ui"
```

---

### PHASE 4 COMPLETION

```bash
git push -u origin feature/jony/enhance-views
```

---

### STEP 4.8 — Unit & Integration Tests for Phase 4

**Files to CREATE:**
- `src/test/java/com/mini_markerplace/shopease/controller/AdminDashboardViewTest.java`
- `src/test/java/com/mini_markerplace/shopease/controller/SellerDashboardViewTest.java`
- `src/test/java/com/mini_markerplace/shopease/controller/ProfileViewTest.java`
- `src/test/java/com/mini_markerplace/shopease/controller/OrderTemplateTest.java`

**EXACT PROMPT TO EXECUTE:**

```
Create integration tests to verify Phase 4 dashboard templates render correctly.

1. AdminDashboardViewTest.java (@WebMvcTest(AdminController.class)):
   @Import(SecurityConfig.class)
   @MockBean AdminService, CustomUserDetailsService
   
   Test cases (7 tests):
   - dashboard_containsKPICards — response contains stat card elements for 
     totalUsers, totalProducts, totalOrders, totalRevenue
   - dashboard_containsRecentOrdersTable — response has "Recent Orders" section
   - dashboard_containsActivityFeed — response has "Activity Feed" section
   - dashboard_containsWarningAlerts_whenPendingOrders — model with pendingOrders > 0, 
     verify alert rendered
   - dashboard_containsLowStockAlert_whenLowStock — lowStockProducts > 0
   - usersTable_rendersWithShadcnStyling — GET /admin/users → contains avatar, badges
   - ordersTable_rendersStatusBadges — GET /admin/orders → contains status badges

2. SellerDashboardViewTest.java (@WebMvcTest(SellerController.class)):
   @Import(SecurityConfig.class)
   @MockBean ProductService, CustomUserDetailsService
   
   Test cases (6 tests):
   - sellerDashboard_containsKPIStats — response has stats cards for 
     totalProducts, totalUnitsSold, totalRevenue, ordersReceived
   - sellerDashboard_containsProductsTable — response has products data table
   - sellerDashboard_containsAddProductForm — response has product creation form
   - sellerDashboard_stockColorCoding — products with low stock show red/yellow badges
   - sellerOrders_containsDataTable — GET /seller/orders → has orders table
   - sellerOrders_emptyState_showsMessage — no orders → "No orders" message

3. ProfileViewTest.java (@WebMvcTest(ProfileController.class)):
   @Import(SecurityConfig.class)
   @MockBean UserRepository, OrderRepository, ProductRepository, CustomUserDetailsService
   
   Test cases (4 tests):
   - profile_containsAvatarCircle — response has avatar with user initial
   - profile_containsRoleBadges — role displayed as badge
   - profile_buyerShowsOrderCount — role=BUYER → "orders" stat visible
   - profile_sellerShowsProductCount — role=SELLER → "products" stat visible

4. OrderTemplateTest.java (@WebMvcTest(OrderController.class)):
   @Import(SecurityConfig.class)
   @MockBean OrderService, CustomUserDetailsService
   
   Test cases (5 tests):
   - orderDetail_containsStatusTimeline — response has timeline with status circles
   - orderConfirm_containsCelebrationIcon — response has check-circle icon
   - orderConfirm_containsOrderSummary — order details rendered
   - myOrders_containsSummaryStats — total orders + total spent at top
   - myOrders_containsFilterTabs — All, Pending, Confirmed, Shipped tabs

All tests verify:
- Thymeleaf fragments resolve without errors
- Tailwind CDN script present in rendered HTML
- Lucide icons script present
- shadcn/ui classes present (rounded-xl, border, bg-card, etc.)
```

**COMMIT:**
```bash
git add src/test/java/com/mini_markerplace/shopease/controller/AdminDashboardViewTest.java
git add src/test/java/com/mini_markerplace/shopease/controller/SellerDashboardViewTest.java
git add src/test/java/com/mini_markerplace/shopease/controller/ProfileViewTest.java
git add src/test/java/com/mini_markerplace/shopease/controller/OrderTemplateTest.java
git commit -m "test: add dashboard and template rendering tests for Phase 4"
```

**Run all tests to verify:**
```bash
mvn clean test
# Expected: all tests from Phase 1-3 + 22 new Phase 4 tests pass (0 failures)
```

---

### STEP 4.9 — Docker & CI/CD Updates for Phase 4

**Files to MODIFY:**
- `.github/workflows/ci.yml`
- `docker-compose.yml`

**EXACT PROMPT TO EXECUTE:**

```
Update Docker and CI/CD for Phase 4 (dashboard views).

1. docker-compose.yml — Add Docker Compose profiles for dev/prod:

   services:
     db:
       image: postgres:15-alpine
       profiles: ["dev", "prod"]
       environment:
         POSTGRES_DB: shopease
         POSTGRES_USER: postgres
         POSTGRES_PASSWORD: postgres
       ports:
         - "5432:5432"
       volumes:
         - pgdata:/var/lib/postgresql/data
       healthcheck:
         test: ["CMD-SHELL", "pg_isready -U postgres"]
         interval: 10s
         timeout: 5s
         retries: 5
   
     app:
       build: .
       profiles: ["dev", "prod"]
       ports:
         - "8080:8080"
       environment:
         DB_URL: jdbc:postgresql://db:5432/shopease
         DB_USER: postgres
         DB_PASS: postgres
         SPRING_JPA_HIBERNATE_DDL_AUTO: update
         SPRING_PROFILES_ACTIVE: ${SPRING_PROFILES_ACTIVE:-default}
       depends_on:
         db:
           condition: service_healthy
       healthcheck:
         test: ["CMD", "curl", "-f", "http://localhost:8080/"]
         interval: 30s
         timeout: 10s
         retries: 3
         start_period: 40s
   
   volumes:
     pgdata:

2. .github/workflows/ci.yml — Add Docker build verification job:

   docker-build:
     name: Docker Build Verification
     runs-on: ubuntu-latest
     needs: build-and-test
     
     steps:
       - name: Checkout code
         uses: actions/checkout@v4
       
       - name: Set up Docker Buildx
         uses: docker/setup-buildx-action@v3
       
       - name: Build Docker image
         run: docker build -t shopease:test .
       
       - name: Start services with Docker Compose
         run: |
           docker compose up -d
           sleep 40
       
       - name: Verify app health
         run: |
           HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/)
           echo "Home page status: $HTTP_CODE"
           if [ "$HTTP_CODE" != "200" ]; then
             echo "FAIL: App not responding"
             docker compose logs app
             exit 1
           fi
       
       - name: Verify admin page requires auth
         run: |
           HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/admin/users)
           echo "Admin page status: $HTTP_CODE"
           if [ "$HTTP_CODE" != "302" ]; then
             echo "FAIL: Admin should redirect to login"
             exit 1
           fi
       
       - name: Cleanup
         if: always()
         run: docker compose down -v
```

**COMMIT:**
```bash
git add .github/workflows/ci.yml
git add docker-compose.yml
git commit -m "ci: add Docker build verification job and Compose profiles"
```

---

## PHASE 5 — Final Polish & Integration <a name="phase-5"></a>

### Both Developers Together

**Run locally:**
```bash
git checkout develop
git pull origin develop
mvn clean verify
docker compose up --build
```

### Testing Checklist

| Test Case | Expected Result | ✓ |
|-----------|----------------|---|
| Landing page | Hero, stats, featured products with Tailwind styling | |
| Product catalogue | Search, filters, category icons work | |
| Admin dashboard | shadcn/ui analytics cards visible | |
| Seller dashboard | Stats and data tables render correctly | |
| All Lucide icons | Load via createIcons() | |
| Mobile responsive | Tailwind breakpoints work | |
| Unit tests | All pass (mvn test) — 70+ tests | |
| Integration tests | All pass — role-based access verified | |
| Docker Compose | `docker compose up` starts healthy | |
| CI Pipeline | All GitHub Actions jobs green | |

### Final PR to main

```bash
git tag -a v3.0.0 -m "ShopEase Enhanced - Tailwind CSS + shadcn/ui"
git push origin v3.0.0
```

---

## Section 9 — Testing Strategy — Unit & Integration Tests <a name="section-testing"></a>

### 9.1 Testing Philosophy

Every phase adds **both backend logic and corresponding test coverage**. Tests are additive — no existing test files are modified. New test files follow the `*Test` suffix convention to ensure Maven Surefire picks them up automatically.

### 9.2 Test Types Used

| Type | Framework | Annotation | Purpose |
|------|-----------|------------|---------|
| Unit Test | JUnit 5 + Mockito | `@ExtendWith(MockitoExtension.class)` | Service/business logic in isolation |
| Integration Test (Controller) | Spring MockMvc | `@WebMvcTest(Controller.class)` | HTTP layer + security + view resolution |
| Template Rendering Test | Spring MockMvc | `@WebMvcTest` + full Thymeleaf | Fragment resolution, CDN presence |
| Docker Smoke Test | CI Pipeline | GitHub Actions | App startup + endpoint reachability |

### 9.3 Test Database Configuration

Tests use H2 in-memory database — no PostgreSQL required:

```yaml
# src/test/resources/application.yml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    username: sa
    password:
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: false
    open-in-view: false
  thymeleaf:
    cache: false
server:
  port: 0
```

### 9.4 Test Naming Convention

> **Maven Surefire only picks up `*Test` and `*Tests` suffixes by default.**  
> Do NOT use `*IT` suffix unless Failsafe plugin is configured.

| File Pattern | Picked Up? | Plugin |
|-------------|------------|--------|
| `*Test.java` | ✅ Yes | Surefire |
| `*Tests.java` | ✅ Yes | Surefire |
| `*IT.java` | ❌ No | Requires Failsafe |

### 9.5 Integration Test Pattern for @WebMvcTest

All `@WebMvcTest` tests must:
1. Import `SecurityConfig.class` — `@Import(SecurityConfig.class)`
2. Mock `CustomUserDetailsService` — `@MockBean CustomUserDetailsService`
3. Use `@WithMockUser(roles="ROLE")` for authenticated endpoints
4. Include CSRF token for POST requests — `.with(csrf())`

```java
// Standard integration test pattern:
@WebMvcTest(SomeController.class)
@Import(SecurityConfig.class)
class SomeControllerTest {
    @Autowired MockMvc mockMvc;
    @MockBean SomeService someService;
    @MockBean CustomUserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void endpoint_asAdmin_returnsOk() throws Exception {
        when(someService.getData()).thenReturn(testData);
        mockMvc.perform(get("/endpoint"))
               .andExpect(status().isOk())
               .andExpect(model().attributeExists("data"));
    }
}
```

### 9.6 Test Coverage by Phase

| Phase | New Test Files | Tests Added | Cumulative Total |
|-------|---------------|-------------|-----------------|
| Baseline | 7 files | ~16 tests | ~16 |
| Phase 1 | 3 files | 23 tests | ~39 |
| Phase 2 | 3 files | 18 tests | ~57 |
| Phase 3 | 5 files | 35 tests | ~92 |
| Phase 4 | 4 files | 22 tests | ~114 |
| **Total** | **15 files** | **~98 new** | **~114 tests** |

### 9.7 Running Tests

```bash
# Run all unit + integration tests (Surefire)
mvn clean test

# Run with verbose output
mvn clean test -X

# Run a specific test class
mvn test -Dtest="ProductServiceEnhancementTest"

# Run tests matching a pattern
mvn test -Dtest="*Controller*"

# Skip tests during build (not recommended)
mvn clean package -DskipTests
```

---

## Section 10 — Docker & CI/CD Pipeline Changes <a name="section-docker-ci"></a>

### 10.1 CI Pipeline Evolution

The CI pipeline (`.github/workflows/ci.yml`) evolves across phases:

| Phase | CI Changes |
|-------|-----------|
| Phase 1 | Split unit/integration test stages, test result summary in PR |
| Phase 2 | Add Thymeleaf template smoke tests |
| Phase 3 | Add role-based access validation |
| Phase 4 | Add Docker build + compose verification job |
| Phase 5 | Final full pipeline with all stages |

### 10.2 Final CI Pipeline Structure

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

      - name: Run unit tests
        run: mvn test -Dtest="*Test,*Tests" -DfailIfNoTests=false
        env:
          DB_URL:  jdbc:postgresql://localhost:5432/shopease_test
          DB_USER: postgres
          DB_PASS: postgres

      - name: Run integration tests (verify)
        run: mvn verify -DskipUnitTests=true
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

      - name: Upload test results summary
        if: always()
        run: |
          echo "## Test Results" >> $GITHUB_STEP_SUMMARY
          echo "| Metric | Value |" >> $GITHUB_STEP_SUMMARY
          echo "|--------|-------|" >> $GITHUB_STEP_SUMMARY
          TESTS=$(grep -oP 'Tests run: \K[0-9]+' target/surefire-reports/*.txt | paste -sd+ | bc 2>/dev/null || echo "N/A")
          FAILURES=$(grep -oP 'Failures: \K[0-9]+' target/surefire-reports/*.txt | paste -sd+ | bc 2>/dev/null || echo "N/A")
          echo "| Tests Run | $TESTS |" >> $GITHUB_STEP_SUMMARY
          echo "| Failures | $FAILURES |" >> $GITHUB_STEP_SUMMARY

  docker-build:
    name: Docker Build & Smoke Test
    runs-on: ubuntu-latest
    needs: build-and-test

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3

      - name: Build Docker image
        run: docker build -t shopease:test .

      - name: Start services with Docker Compose
        run: |
          docker compose up -d
          sleep 40

      - name: Verify app health
        run: |
          HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/)
          echo "Home page status: $HTTP_CODE"
          if [ "$HTTP_CODE" != "200" ]; then
            echo "FAIL: App not responding"
            docker compose logs app
            exit 1
          fi

      - name: Verify role-based access control
        run: |
          # Admin endpoint requires auth
          HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/admin/users)
          echo "Admin page: $HTTP_CODE (expected 302)"
          # Seller endpoint requires auth
          HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/seller/products)
          echo "Seller page: $HTTP_CODE (expected 302)"
          # Login is public
          HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/login)
          echo "Login page: $HTTP_CODE (expected 200)"

      - name: Cleanup
        if: always()
        run: docker compose down -v
```

### 10.3 Docker Configuration Evolution

| Phase | Dockerfile Changes | docker-compose.yml Changes |
|-------|-------------------|---------------------------|
| Phase 1 | No change | Add app health check + environment labels |
| Phase 2 | No change | No change |
| Phase 3 | Add curl for health checks | Add SPRING_PROFILES_ACTIVE env var |
| Phase 4 | No change | Add Compose profiles (dev/prod) |
| Phase 5 | Final: multi-stage + curl + health | Full production-ready config |

### 10.4 Final Dockerfile

```dockerfile
# Stage 1: Build
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

# Stage 2: Run (JRE only)
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*
COPY --from=builder /app/target/*.jar app.jar
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:8080/ || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 10.5 Final docker-compose.yml

```yaml
services:
  db:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: shopease
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data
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
      SPRING_JPA_HIBERNATE_DDL_AUTO: update
      SPRING_PROFILES_ACTIVE: ${SPRING_PROFILES_ACTIVE:-default}
    depends_on:
      db:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 40s

volumes:
  pgdata:
```

---

## Section 11 — What NOT to Change <a name="section-9"></a>

### Files That MUST Remain Unchanged

| File/Directory | Reason |
|----------------|--------|
| `service/pricing/*.java` | Strategy Pattern — tested |
| `event/*.java` | Observer Pattern — tested |
| Existing test files | Original tests must still pass — only ADD new test files |
| `pom.xml` | No new dependencies (Tailwind/Lucide via CDN) |

### Files That CAN Be Modified (Per Phase)

| File/Directory | Phase | Change Scope |
|----------------|-------|-------------|
| `Dockerfile` | Phase 3 | Add curl for health checks |
| `docker-compose.yml` | Phase 1, 3, 4 | Health checks, env vars, profiles |
| `.github/workflows/ci.yml` | Phase 1, 2, 3, 4 | Test stages, smoke tests, Docker job |

---

## Section 12 — Post-Enhancement Demo Script <a name="section-10"></a>

### Talking Points

- "We use **Tailwind CSS** — the industry-standard utility-first framework"
- "The design follows **shadcn/ui patterns** — modern, accessible components"
- "**Lucide icons** provide consistent, beautiful iconography"
- "Analytics dashboards show **real-time KPIs** for admin and seller"
- "All styling via CDN — **zero new Maven dependencies**"
- "**114+ tests pass** across unit and integration layers — zero breaking changes"
- "**CI/CD pipeline** validates tests, template rendering, role-based access, and Docker builds"
- "**Docker health checks** ensure app readiness before routing traffic"

### Key Visual Highlights

1. Landing page gradient hero
2. Product cards with hover effects
3. Admin dashboard analytics cards
4. Data tables with filters
5. Status timeline on orders
6. Avatar and badge components

---

## Tailwind Class Quick Reference

### Layout
```
Container: max-w-7xl mx-auto px-4
Grid: grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6
Flex: flex items-center justify-between gap-4
```

### Card (shadcn style)
```
rounded-xl border bg-card text-card-foreground shadow
```

### Button (primary)
```
inline-flex items-center justify-center rounded-md bg-primary px-4 py-2 
text-sm font-medium text-primary-foreground shadow hover:bg-primary/90
```

### Input (shadcn style)
```
flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 
text-sm ring-offset-background focus-visible:outline-none focus-visible:ring-2
```

### Badge
```
inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold
```

---

*Enhancement Blueprint v3.0 | Tailwind CSS + shadcn/ui Edition | CSE 3220 | Team: skt & jony*
