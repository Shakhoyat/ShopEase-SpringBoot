# ShopEase Mini Marketplace — Professional UI/UX Improvement Blueprint
### CSE 3220 — Software Engineering & Project Management Laboratory
**Team:** skt & jony | **Stack:** Spring Boot 3 · Thymeleaf · Bootstrap 5 · PostgreSQL  
**Version:** 1.0 | Industry-Grade UI/UX Overhaul Guide

---

## Table of Contents
1. [Current State Assessment](#section-1)
2. [Design System & Brand Identity](#section-2)
3. [Global Layout & Navigation Overhaul](#section-3)
4. [Authentication Pages (Login & Register)](#section-4)
5. [Product Catalogue & Detail Pages](#section-5)
6. [Order Flow & Confirmation Pages](#section-6)
7. [Seller Dashboard](#section-7)
8. [Admin Panel](#section-8)
9. [Error Pages (400, 403, 404, 500)](#section-9)
10. [Responsive Design & Mobile Optimization](#section-10)
11. [Micro-Interactions & Animations](#section-11)
12. [Accessibility (WCAG 2.1 AA Compliance)](#section-12)
13. [Performance Optimization](#section-13)
14. [Implementation Roadmap & Priority Matrix](#section-14)
15. [File-by-File Change Reference](#section-15)

---

## Section 1 — Current State Assessment <a name="section-1"></a>

### 1.1 What Works Well
| Aspect | Current State | Verdict |
|--------|--------------|---------|
| Bootstrap 5 CDN | All pages load Bootstrap 5.3.3 correctly | ✅ Good foundation |
| Responsive grid | Product cards use `row-cols-md-3 row-cols-lg-4` | ✅ Functional |
| Form validation | Server-side errors displayed with `th:errors` | ✅ Correct implementation |
| Role-aware navbar | `sec:authorize` hides links per role | ✅ Proper security UX |
| Flash messages | Success/error alerts via `RedirectAttributes` | ✅ Functional feedback |

### 1.2 Critical UX Gaps Identified

| # | Issue | Severity | Affected Pages | Impact |
|---|-------|----------|----------------|--------|
| 1 | **No shared layout template** — navbar is duplicated across all 14 HTML files | High | All pages | Inconsistency risk; maintenance nightmare; any navbar change requires 14 file edits |
| 2 | **No custom CSS** — 100% Bootstrap defaults | High | All pages | Generic appearance; no brand identity; looks like every other Bootstrap site |
| 3 | **No favicon or brand assets** | Medium | All pages | Unprofessional browser tab appearance |
| 4 | **No loading indicators** | Medium | Order placement, product creation | Users don't know if action is processing |
| 5 | **No toast/snackbar notifications** — only static alerts | Medium | Seller products, admin users | Alerts don't auto-dismiss; poor micro-interaction |
| 6 | **No empty-state illustrations** | Low | My orders, seller products, product list | Plain text "no items" feels lifeless |
| 7 | **No dark mode support** | Low | All pages | Missing modern UX expectation |
| 8 | **Product cards lack images** | High | Product list, product detail | Critical e-commerce UX gap — no visual product browsing |
| 9 | **No search or filter functionality** on product list | High | Product list | Users cannot find products in a growing catalog |
| 10 | **No breadcrumb navigation** on most pages | Medium | Orders, admin pages | Users lose context on where they are |
| 11 | **Navbar doesn't highlight current page** dynamically | Medium | All authenticated pages | Active state is hardcoded, not evaluated per-request |
| 12 | **No footer** across any page | Low | All pages | Missing standard web convention |
| 13 | **Forms lack client-side validation** | Medium | Register, seller product creation | Users must submit to see errors; poor UX |
| 14 | **No confirmation modal for destructive actions** | Medium | Delete product, toggle user status | `onsubmit="confirm()"` is browser-native and ugly |

### 1.3 UX Heuristic Evaluation (Nielsen's 10 Heuristics)

| Heuristic | Current Score (1-5) | Target Score | Key Gap |
|-----------|-------------------|--------------|---------|
| Visibility of system status | 2 | 5 | No loading spinners; no real-time feedback |
| Match between system and real world | 3 | 4 | Good naming, but product cards need images |
| User control and freedom | 2 | 4 | No undo; no "back" affordances; no cancel on forms |
| Consistency and standards | 2 | 5 | No shared layout; navbar duplicated with variations |
| Error prevention | 2 | 4 | No client-side validation; no confirmation modals |
| Recognition rather than recall | 3 | 4 | Breadcrumbs only on product detail; missing elsewhere |
| Flexibility and efficiency | 2 | 4 | No search, no sort, no keyboard shortcuts |
| Aesthetic and minimalist design | 2 | 5 | Pure Bootstrap defaults; no visual hierarchy; no whitespace strategy |
| Help users recognize and recover from errors | 3 | 4 | Error pages exist but are plain; no actionable guidance |
| Help and documentation | 1 | 3 | No tooltips, no help text, no onboarding |

---

## Section 2 — Design System & Brand Identity <a name="section-2"></a>

### 2.1 Color Palette

Define a custom color palette instead of relying on Bootstrap defaults. Override Bootstrap's CSS variables for a cohesive brand.

```css
/* static/css/shopease.css — Custom Design System */

:root {
    /* Primary palette */
    --se-primary: #4F46E5;        /* Indigo — primary actions, links, CTAs */
    --se-primary-hover: #4338CA;  /* Darker indigo on hover */
    --se-primary-light: #EEF2FF;  /* Light indigo for backgrounds */

    /* Secondary palette */
    --se-secondary: #0F172A;      /* Slate 900 — navbar, headings */
    --se-secondary-light: #334155;/* Slate 700 — subheadings */

    /* Accent colors */
    --se-success: #059669;        /* Emerald — available, active, confirmed */
    --se-warning: #D97706;        /* Amber — pending, caution */
    --se-danger: #DC2626;         /* Red — errors, delete, deactivate */
    --se-info: #0284C7;           /* Sky — informational badges */

    /* Neutral palette */
    --se-bg: #F8FAFC;             /* Slate 50 — page background */
    --se-surface: #FFFFFF;        /* White — cards, modals */
    --se-border: #E2E8F0;         /* Slate 200 — borders, dividers */
    --se-text: #1E293B;           /* Slate 800 — body text */
    --se-text-muted: #64748B;     /* Slate 500 — secondary text */

    /* Shadows */
    --se-shadow-sm: 0 1px 2px rgba(0, 0, 0, 0.05);
    --se-shadow-md: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -2px rgba(0, 0, 0, 0.1);
    --se-shadow-lg: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -4px rgba(0, 0, 0, 0.1);
    --se-shadow-xl: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 8px 10px -6px rgba(0, 0, 0, 0.1);

    /* Typography */
    --se-font-sans: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
    --se-font-mono: 'JetBrains Mono', 'Fira Code', monospace;

    /* Border radius */
    --se-radius-sm: 0.375rem;
    --se-radius-md: 0.5rem;
    --se-radius-lg: 0.75rem;
    --se-radius-xl: 1rem;

    /* Transitions */
    --se-transition: all 0.2s ease-in-out;
}

/* Override Bootstrap primary */
.btn-primary {
    background-color: var(--se-primary);
    border-color: var(--se-primary);
}
.btn-primary:hover {
    background-color: var(--se-primary-hover);
    border-color: var(--se-primary-hover);
}

body {
    font-family: var(--se-font-sans);
    background-color: var(--se-bg);
    color: var(--se-text);
}
```

### 2.2 Typography System

Add Google Fonts for professional typography instead of system defaults.

```html
<!-- Add to <head> of layout template, BEFORE Bootstrap CSS -->
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
```

| Element | Font | Weight | Size | Color |
|---------|------|--------|------|-------|
| Page heading (h1-h2) | Inter | 700 (Bold) | 1.75-2rem | `--se-secondary` |
| Section heading (h3-h4) | Inter | 600 (Semibold) | 1.25-1.5rem | `--se-secondary` |
| Body text | Inter | 400 (Regular) | 1rem | `--se-text` |
| Muted text | Inter | 400 (Regular) | 0.875rem | `--se-text-muted` |
| Badges / labels | Inter | 500 (Medium) | 0.75rem | White on colored bg |
| Price display | Inter | 700 (Bold) | 1.5rem | `--se-primary` |

### 2.3 Icon Library

Add Bootstrap Icons CDN for consistent iconography across the app.

```html
<!-- Add to <head> after Bootstrap CSS -->
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
```

**Icon mapping for key UI elements:**

| Element | Icon | Bootstrap Icon Class |
|---------|------|---------------------|
| Products nav link | Shopping bag | `bi-bag` |
| My Orders nav link | Receipt | `bi-receipt` |
| My Products (Seller) | Box | `bi-box-seam` |
| Admin nav link | Shield | `bi-shield-lock` |
| User profile | Person circle | `bi-person-circle` |
| Logout | Door open | `bi-box-arrow-right` |
| Add product | Plus circle | `bi-plus-circle` |
| Delete | Trash | `bi-trash` |
| Edit | Pencil | `bi-pencil` |
| Search | Search | `bi-search` |
| Price | Currency dollar | `bi-currency-dollar` |
| Stock | Archive | `bi-archive` |
| Cart/Buy | Cart plus | `bi-cart-plus` |
| Success check | Check circle | `bi-check-circle-fill` |
| Warning | Exclamation triangle | `bi-exclamation-triangle-fill` |
| Error | X circle | `bi-x-circle-fill` |

### 2.4 Favicon & Brand Assets

Create a simple favicon for browser tab identity:

```html
<!-- Add to <head> -->
<link rel="icon" type="image/svg+xml" href="/images/favicon.svg">
```

Create `src/main/resources/static/images/favicon.svg`:
```svg
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32">
  <rect width="32" height="32" rx="6" fill="#4F46E5"/>
  <text x="16" y="22" font-family="Inter, sans-serif" font-size="18"
        font-weight="700" fill="white" text-anchor="middle">S</text>
</svg>
```

---

## Section 3 — Global Layout & Navigation Overhaul <a name="section-3"></a>

### 3.1 Create a Thymeleaf Layout Template (Eliminate Duplication)

**This is the single highest-impact improvement.** Currently, every page duplicates the navbar (14 copies). A shared layout template eliminates this, ensures consistency, and reduces maintenance to one file.

**Implementation approach:** Use Thymeleaf Layout Dialect or Thymeleaf fragment includes.

#### Option A: Fragment-based approach (simpler, no extra dependency)

Create `src/main/resources/templates/fragments/layout.html`:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org"
      xmlns:sec="http://www.thymeleaf.org/extras/spring-security">

<!-- ═══════ HEAD FRAGMENT ═══════ -->
<head th:fragment="head(title)">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title th:text="'ShopEase — ' + ${title}">ShopEase</title>

    <!-- Fonts -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap"
          rel="stylesheet">

    <!-- Bootstrap 5 -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">

    <!-- Custom ShopEase CSS -->
    <link th:href="@{/css/shopease.css}" rel="stylesheet">

    <!-- Favicon -->
    <link rel="icon" type="image/svg+xml" th:href="@{/images/favicon.svg}">
</head>

<!-- ═══════ NAVBAR FRAGMENT ═══════ -->
<nav th:fragment="navbar" class="navbar navbar-expand-lg sticky-top se-navbar">
    <div class="container">
        <!-- Brand -->
        <a class="navbar-brand d-flex align-items-center gap-2" th:href="@{/products}">
            <div class="se-brand-icon">
                <i class="bi bi-shop"></i>
            </div>
            <span class="fw-bold">ShopEase</span>
        </a>

        <!-- Mobile toggle -->
        <button class="navbar-toggler border-0" type="button"
                data-bs-toggle="collapse" data-bs-target="#navbarMain">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="navbarMain">
            <!-- Left nav links -->
            <ul class="navbar-nav me-auto">
                <li class="nav-item">
                    <a class="nav-link" th:href="@{/products}">
                        <i class="bi bi-bag me-1"></i> Products
                    </a>
                </li>
                <li class="nav-item" sec:authorize="hasRole('SELLER')">
                    <a class="nav-link" th:href="@{/seller/products}">
                        <i class="bi bi-box-seam me-1"></i> My Products
                    </a>
                </li>
                <li class="nav-item" sec:authorize="hasRole('BUYER')">
                    <a class="nav-link" th:href="@{/my-orders}">
                        <i class="bi bi-receipt me-1"></i> My Orders
                    </a>
                </li>
                <li class="nav-item" sec:authorize="hasRole('ADMIN')">
                    <a class="nav-link" th:href="@{/admin/users}">
                        <i class="bi bi-people me-1"></i> Users
                    </a>
                </li>
                <li class="nav-item" sec:authorize="hasRole('ADMIN')">
                    <a class="nav-link" th:href="@{/admin/orders}">
                        <i class="bi bi-clipboard-data me-1"></i> All Orders
                    </a>
                </li>
            </ul>

            <!-- Right nav — user menu -->
            <ul class="navbar-nav">
                <li class="nav-item" sec:authorize="!isAuthenticated()">
                    <a class="nav-link" th:href="@{/login}">
                        <i class="bi bi-box-arrow-in-right me-1"></i> Login
                    </a>
                </li>
                <li class="nav-item" sec:authorize="!isAuthenticated()">
                    <a class="nav-link" th:href="@{/register}">
                        <i class="bi bi-person-plus me-1"></i> Register
                    </a>
                </li>

                <!-- Authenticated user dropdown -->
                <li class="nav-item dropdown" sec:authorize="isAuthenticated()">
                    <a class="nav-link dropdown-toggle d-flex align-items-center gap-2"
                       href="#" role="button" data-bs-toggle="dropdown">
                        <div class="se-avatar">
                            <i class="bi bi-person-circle"></i>
                        </div>
                        <span sec:authentication="name">User</span>
                    </a>
                    <ul class="dropdown-menu dropdown-menu-end se-dropdown">
                        <li>
                            <span class="dropdown-item-text text-muted small">
                                Signed in as <strong sec:authentication="name">User</strong>
                            </span>
                        </li>
                        <li><hr class="dropdown-divider"></li>
                        <li>
                            <form th:action="@{/logout}" method="post">
                                <button type="submit" class="dropdown-item text-danger">
                                    <i class="bi bi-box-arrow-right me-2"></i> Logout
                                </button>
                            </form>
                        </li>
                    </ul>
                </li>
            </ul>
        </div>
    </div>
</nav>

<!-- ═══════ FOOTER FRAGMENT ═══════ -->
<footer th:fragment="footer" class="se-footer mt-auto py-4">
    <div class="container">
        <div class="row align-items-center">
            <div class="col-md-6">
                <p class="mb-0 text-muted small">
                    &copy; 2026 ShopEase Mini Marketplace. Built with Spring Boot &amp; Thymeleaf.
                </p>
            </div>
            <div class="col-md-6 text-md-end">
                <span class="text-muted small">
                    CSE 3220 — Software Engineering Lab | Team: skt &amp; jony
                </span>
            </div>
        </div>
    </div>
</footer>

<!-- ═══════ SCRIPTS FRAGMENT ═══════ -->
<div th:fragment="scripts">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script th:src="@{/js/shopease.js}"></script>
</div>

</html>
```

#### How pages use the fragments:

```html
<!-- Example: products/list.html using fragments -->
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org"
      xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head th:replace="~{fragments/layout :: head('Products')}">
    <title>ShopEase — Products</title>
</head>
<body class="d-flex flex-column min-vh-100">
    <nav th:replace="~{fragments/layout :: navbar}"></nav>

    <!-- PAGE CONTENT -->
    <main class="flex-grow-1">
        <div class="container py-4">
            <!-- ... page-specific content ... -->
        </div>
    </main>

    <footer th:replace="~{fragments/layout :: footer}"></footer>
    <div th:replace="~{fragments/layout :: scripts}"></div>
</body>
</html>
```

### 3.2 Navbar Styling (CSS)

```css
/* Navbar — in shopease.css */
.se-navbar {
    background: var(--se-secondary);
    box-shadow: var(--se-shadow-md);
    padding: 0.75rem 0;
    z-index: 1030;
}

.se-navbar .navbar-brand {
    color: white;
    font-size: 1.25rem;
    letter-spacing: -0.025em;
}

.se-brand-icon {
    width: 36px;
    height: 36px;
    background: var(--se-primary);
    border-radius: var(--se-radius-md);
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 1.1rem;
}

.se-navbar .nav-link {
    color: rgba(255, 255, 255, 0.75);
    font-weight: 500;
    font-size: 0.9rem;
    padding: 0.5rem 0.85rem;
    border-radius: var(--se-radius-sm);
    transition: var(--se-transition);
}

.se-navbar .nav-link:hover,
.se-navbar .nav-link.active {
    color: white;
    background: rgba(255, 255, 255, 0.1);
}

.se-avatar {
    font-size: 1.4rem;
    color: rgba(255, 255, 255, 0.8);
}

.se-dropdown {
    border: 1px solid var(--se-border);
    border-radius: var(--se-radius-md);
    box-shadow: var(--se-shadow-lg);
    min-width: 200px;
}
```

### 3.3 Footer Styling

```css
.se-footer {
    background: var(--se-secondary);
    color: rgba(255, 255, 255, 0.6);
    border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.se-footer .text-muted {
    color: rgba(255, 255, 255, 0.5) !important;
}
```

---

## Section 4 — Authentication Pages (Login & Register) <a name="section-4"></a>

### 4.1 Login Page Redesign

**Current problems:**
- Plain card with no visual appeal
- No brand presence on the login page
- No password visibility toggle
- No "remember me" option

**Proposed design:**

```
┌──────────────────────────────────────────────────────────────┐
│                     Full-height 2-column                      │
│  ┌────────────────────┬─────────────────────────────────┐    │
│  │                    │                                   │    │
│  │    Brand Panel     │        Login Card                 │    │
│  │  (Indigo gradient) │                                   │    │
│  │                    │   Welcome back 👋                  │    │
│  │   ShopEase Logo    │                                   │    │
│  │                    │   [Username          ]            │    │
│  │   "Your one-stop   │   [Password      👁 ]            │    │
│  │    marketplace"    │                                   │    │
│  │                    │   ☐ Remember me                   │    │
│  │   ✓ 500+ Products  │                                   │    │
│  │   ✓ Secure         │   [ Login ████████████ ]          │    │
│  │   ✓ Easy Payments  │                                   │    │
│  │                    │   Don't have an account?           │    │
│  │                    │   Register here →                  │    │
│  └────────────────────┴─────────────────────────────────┘    │
└──────────────────────────────────────────────────────────────┘
```

**Key improvements:**
1. **Split-screen layout** — brand panel on the left, form on the right
2. **Gradient brand panel** with value propositions
3. **Password visibility toggle** (eye icon)
4. **Client-side validation** with instant feedback
5. **Smooth transitions** on focus states
6. **Animated success/error alerts** that auto-dismiss

**CSS for split-screen auth layout:**

```css
.se-auth-container {
    min-height: 100vh;
    display: flex;
}

.se-auth-brand {
    flex: 0 0 45%;
    background: linear-gradient(135deg, var(--se-primary) 0%, #7C3AED 100%);
    display: flex;
    flex-direction: column;
    justify-content: center;
    padding: 3rem;
    color: white;
}

.se-auth-brand h1 {
    font-size: 2.5rem;
    font-weight: 700;
    letter-spacing: -0.05em;
}

.se-auth-brand .feature-list {
    margin-top: 2rem;
    list-style: none;
    padding: 0;
}

.se-auth-brand .feature-list li {
    font-size: 1.05rem;
    margin-bottom: 0.75rem;
    display: flex;
    align-items: center;
    gap: 0.75rem;
}

.se-auth-form {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 2rem;
    background: var(--se-bg);
}

.se-auth-card {
    width: 100%;
    max-width: 420px;
}

/* On mobile, stack vertically */
@media (max-width: 768px) {
    .se-auth-container {
        flex-direction: column;
    }
    .se-auth-brand {
        flex: 0 0 auto;
        padding: 2rem;
        text-align: center;
    }
    .se-auth-brand .feature-list {
        display: none; /* Hide on mobile for brevity */
    }
}
```

### 4.2 Register Page Redesign

**Additional improvements over login:**
1. **Password strength indicator** (real-time bar: weak/medium/strong)
2. **Role selection as visual cards** instead of dropdown
3. **Inline field validation** as user types

**Role selection card design:**

```html
<!-- Replace <select> dropdown with visual role cards -->
<div class="row g-3 mb-3">
    <div class="col-6">
        <input type="radio" class="btn-check" name="role" id="roleBuyer"
               value="BUYER" autocomplete="off" checked>
        <label class="btn se-role-card w-100 py-3" for="roleBuyer">
            <i class="bi bi-cart3 fs-2 d-block mb-2"></i>
            <strong>Buyer</strong>
            <small class="d-block text-muted">Browse & purchase products</small>
        </label>
    </div>
    <div class="col-6">
        <input type="radio" class="btn-check" name="role" id="roleSeller"
               value="SELLER" autocomplete="off">
        <label class="btn se-role-card w-100 py-3" for="roleSeller">
            <i class="bi bi-shop-window fs-2 d-block mb-2"></i>
            <strong>Seller</strong>
            <small class="d-block text-muted">List & manage products</small>
        </label>
    </div>
</div>
```

```css
.se-role-card {
    border: 2px solid var(--se-border);
    background: var(--se-surface);
    border-radius: var(--se-radius-lg);
    transition: var(--se-transition);
    text-align: center;
    color: var(--se-text);
}

.btn-check:checked + .se-role-card {
    border-color: var(--se-primary);
    background: var(--se-primary-light);
    color: var(--se-primary);
    box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.15);
}

.se-role-card:hover {
    border-color: var(--se-primary);
    transform: translateY(-1px);
}
```

### 4.3 Password Strength Indicator

```javascript
// In shopease.js — Password strength meter
function checkPasswordStrength(password) {
    let strength = 0;
    if (password.length >= 6) strength++;
    if (password.length >= 10) strength++;
    if (/[A-Z]/.test(password)) strength++;
    if (/[0-9]/.test(password)) strength++;
    if (/[^A-Za-z0-9]/.test(password)) strength++;
    return strength; // 0-5
}

document.addEventListener('DOMContentLoaded', () => {
    const passwordInput = document.getElementById('password');
    const strengthBar = document.getElementById('passwordStrength');

    if (passwordInput && strengthBar) {
        passwordInput.addEventListener('input', () => {
            const strength = checkPasswordStrength(passwordInput.value);
            const percent = (strength / 5) * 100;
            strengthBar.style.width = percent + '%';
            strengthBar.className = 'progress-bar';
            if (strength <= 1) strengthBar.classList.add('bg-danger');
            else if (strength <= 3) strengthBar.classList.add('bg-warning');
            else strengthBar.classList.add('bg-success');
        });
    }
});
```

---

## Section 5 — Product Catalogue & Detail Pages <a name="section-5"></a>

### 5.1 Product List Page — Major Overhaul

**Current problems:**
- No search functionality
- No category or price filters
- No sort options (price low/high, newest)
- Product cards lack visual hierarchy
- No product image placeholder

**Proposed layout:**

```
┌──────────────────────────────────────────────────────────────────┐
│  NAVBAR (sticky)                                                  │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│  Product Catalogue                                                │
│  ──────────────                                                   │
│                                                                   │
│  ┌─ Search & Filter Bar ──────────────────────────────────────┐  │
│  │  🔍 [Search products...                            ] [Sort ▼] │
│  │  Results: 24 products                                         │
│  └────────────────────────────────────────────────────────────┘  │
│                                                                   │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐        │
│  │ 🖼 Image │  │ 🖼 Image │  │ 🖼 Image │  │ 🖼 Image │        │
│  │          │  │          │  │          │  │          │          │
│  │ Widget A │  │ Gadget B │  │ Tool C   │  │ Device D │          │
│  │ $49.99   │  │ $29.99   │  │ $99.99   │  │ $149.99  │          │
│  │ ★★★★☆    │  │ ★★★☆☆    │  │ ★★★★★    │  │ ★★★★☆    │          │
│  │ 50 left  │  │ 12 left  │  │ 3 left   │  │ OUT      │          │
│  │ [View →] │  │ [View →] │  │ [View →] │  │ [———]    │          │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘        │
│                                                                   │
│  ◄ 1  2  3  4  5  ►                                              │
│                                                                   │
├──────────────────────────────────────────────────────────────────┤
│  FOOTER                                                           │
└──────────────────────────────────────────────────────────────────┘
```

**Key improvements:**

#### 5.1.1 Search Bar

Add a search input above the product grid. This requires a new `@RequestParam` in `ProductController`:

```java
// ProductController.java — enhanced with search
@GetMapping("/products")
public String listProducts(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String search,
        @RequestParam(defaultValue = "createdAt") String sort,
        @RequestParam(defaultValue = "desc") String dir,
        Model model) {
    Sort sortObj = "asc".equals(dir)
        ? Sort.by(sort).ascending()
        : Sort.by(sort).descending();
    Page<ProductResponse> products;
    if (search != null && !search.isBlank()) {
        products = productService.searchProducts(search, PageRequest.of(page, size, sortObj));
    } else {
        products = productService.findAll(PageRequest.of(page, size, sortObj));
    }
    model.addAttribute("products", products);
    model.addAttribute("search", search);
    model.addAttribute("sort", sort);
    model.addAttribute("dir", dir);
    return "products/list";
}
```

Add to `ProductRepository`:
```java
@Query("SELECT p FROM Product p WHERE p.available = true AND " +
       "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
       "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')))")
Page<Product> searchByNameOrDescription(@Param("query") String query, Pageable pageable);
```

#### 5.1.2 Redesigned Product Cards

```html
<div class="col" th:each="product : ${products.content}">
    <div class="card se-product-card h-100">
        <!-- Product image placeholder -->
        <div class="se-product-image">
            <div class="se-placeholder-img">
                <i class="bi bi-box-seam"></i>
            </div>
            <!-- Stock badge overlay -->
            <span class="badge se-stock-badge"
                  th:classappend="${product.stock > 10} ? 'bg-success' :
                                 (${product.stock > 0} ? 'bg-warning text-dark' : 'bg-danger')"
                  th:text="${product.stock > 0} ? ${product.stock} + ' left' : 'Out of stock'">
            </span>
        </div>
        <div class="card-body d-flex flex-column">
            <p class="text-muted small mb-1">
                <i class="bi bi-person-circle me-1"></i>
                <span th:text="${product.sellerUsername}">seller</span>
            </p>
            <h6 class="card-title fw-semibold mb-2" th:text="${product.name}">Product</h6>
            <p class="card-text text-muted small flex-grow-1"
               th:text="${#strings.abbreviate(product.description, 60)}">Description</p>
            <div class="d-flex justify-content-between align-items-center mt-auto">
                <span class="se-price" th:text="'$' + ${#numbers.formatDecimal(product.price, 1, 2)}">
                    $0.00
                </span>
                <a th:href="@{'/products/' + ${product.id}}"
                   class="btn btn-sm btn-outline-primary">
                    View <i class="bi bi-arrow-right"></i>
                </a>
            </div>
        </div>
    </div>
</div>
```

**CSS for product cards:**

```css
.se-product-card {
    border: 1px solid var(--se-border);
    border-radius: var(--se-radius-lg);
    overflow: hidden;
    transition: var(--se-transition);
    box-shadow: var(--se-shadow-sm);
}

.se-product-card:hover {
    transform: translateY(-4px);
    box-shadow: var(--se-shadow-lg);
    border-color: var(--se-primary);
}

.se-product-image {
    position: relative;
    height: 180px;
    background: linear-gradient(135deg, #F1F5F9 0%, #E2E8F0 100%);
    display: flex;
    align-items: center;
    justify-content: center;
}

.se-placeholder-img {
    font-size: 3rem;
    color: var(--se-text-muted);
    opacity: 0.5;
}

.se-stock-badge {
    position: absolute;
    top: 0.75rem;
    right: 0.75rem;
    font-size: 0.7rem;
    font-weight: 600;
    padding: 0.3rem 0.6rem;
    border-radius: var(--se-radius-sm);
}

.se-price {
    font-size: 1.25rem;
    font-weight: 700;
    color: var(--se-primary);
}
```

### 5.2 Product Detail Page — Enhanced

**Current problems:**
- No product image area
- "Buy Now" form is tight and cramped
- No breadcrumb on mobile
- Quantity input is small

**Proposed improvements:**

1. **Full-width product image area** (even if placeholder)
2. **Quantity selector with +/- buttons** instead of raw `<input type="number">`
3. **"Add to Cart" button with icon** and loading state
4. **Related products section** at the bottom
5. **Seller info card** in the sidebar

**Enhanced quantity selector:**

```html
<div class="se-quantity-selector">
    <button type="button" class="btn btn-outline-secondary btn-sm"
            onclick="changeQty(-1)">
        <i class="bi bi-dash"></i>
    </button>
    <input type="number" class="form-control text-center" id="quantity"
           name="quantity" value="1" min="1" th:max="${product.stock}"
           style="width: 60px;">
    <button type="button" class="btn btn-outline-secondary btn-sm"
            onclick="changeQty(1)">
        <i class="bi bi-plus"></i>
    </button>
</div>
```

```javascript
function changeQty(delta) {
    const input = document.getElementById('quantity');
    const newVal = Math.max(1, Math.min(parseInt(input.max), parseInt(input.value) + delta));
    input.value = newVal;
}
```

```css
.se-quantity-selector {
    display: inline-flex;
    align-items: center;
    gap: 0.5rem;
    border: 1px solid var(--se-border);
    border-radius: var(--se-radius-md);
    padding: 0.25rem;
    background: var(--se-surface);
}

.se-quantity-selector .form-control {
    border: none;
    box-shadow: none;
    font-weight: 600;
}
```

---

## Section 6 — Order Flow & Confirmation Pages <a name="section-6"></a>

### 6.1 Order Confirmation — Celebration Design

**Current:** Basic card with a green check SVG.
**Target:** Full celebration experience.

**Improvements:**
1. **Confetti animation** on page load (lightweight CSS-only or tiny JS library)
2. **Order timeline/stepper** showing: Placed → Confirmed → Shipped
3. **"Continue Shopping" CTA button** prominently placed
4. **Summary card with better visual hierarchy**

```html
<!-- Order progress stepper -->
<div class="se-order-stepper mb-4">
    <div class="se-step active">
        <div class="se-step-icon"><i class="bi bi-check-lg"></i></div>
        <span>Placed</span>
    </div>
    <div class="se-step-line"></div>
    <div class="se-step" th:classappend="${order.status.name() != 'PENDING'} ? 'active'">
        <div class="se-step-icon"><i class="bi bi-clipboard-check"></i></div>
        <span>Confirmed</span>
    </div>
    <div class="se-step-line"></div>
    <div class="se-step" th:classappend="${order.status.name() == 'SHIPPED'} ? 'active'">
        <div class="se-step-icon"><i class="bi bi-truck"></i></div>
        <span>Shipped</span>
    </div>
</div>
```

```css
.se-order-stepper {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 0;
}

.se-step {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 0.5rem;
    min-width: 80px;
}

.se-step-icon {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: var(--se-border);
    color: var(--se-text-muted);
    font-size: 1.2rem;
    transition: var(--se-transition);
}

.se-step.active .se-step-icon {
    background: var(--se-success);
    color: white;
}

.se-step span {
    font-size: 0.8rem;
    font-weight: 500;
    color: var(--se-text-muted);
}

.se-step.active span {
    color: var(--se-success);
    font-weight: 600;
}

.se-step-line {
    flex: 1;
    height: 3px;
    background: var(--se-border);
    margin: 0 0.5rem;
    margin-bottom: 1.5rem;
    border-radius: 2px;
}
```

### 6.2 My Orders — Card Redesign

**Improvements:**
1. **Order status color-coded left border** instead of just a badge
2. **Collapsible order items** (accordion-style)
3. **Quick action buttons** (View, Reorder)
4. **Empty state illustration**

```css
.se-order-card {
    border-left: 4px solid var(--se-border);
    border-radius: var(--se-radius-lg);
    transition: var(--se-transition);
}

.se-order-card.status-PENDING {
    border-left-color: var(--se-warning);
}

.se-order-card.status-CONFIRMED {
    border-left-color: var(--se-info);
}

.se-order-card.status-SHIPPED {
    border-left-color: var(--se-success);
}

.se-order-card:hover {
    box-shadow: var(--se-shadow-md);
}
```

### 6.3 Empty State Design

Replace plain text with illustrated empty states:

```html
<!-- Empty state for My Orders -->
<div class="text-center py-5">
    <div class="se-empty-state-icon mb-3">
        <i class="bi bi-bag-x"></i>
    </div>
    <h4 class="fw-semibold mb-2">No orders yet</h4>
    <p class="text-muted mb-4">
        You haven't placed any orders. Browse our product catalogue to get started.
    </p>
    <a th:href="@{/products}" class="btn btn-primary">
        <i class="bi bi-bag me-2"></i> Browse Products
    </a>
</div>
```

```css
.se-empty-state-icon {
    width: 100px;
    height: 100px;
    margin: 0 auto;
    background: var(--se-primary-light);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 2.5rem;
    color: var(--se-primary);
}
```

---

## Section 7 — Seller Dashboard <a name="section-7"></a>

### 7.1 Dashboard Overview Statistics

Add a statistics summary row at the top of the seller page showing key metrics:

```html
<!-- Stats cards at top of seller/products.html -->
<div class="row g-3 mb-4">
    <div class="col-md-3">
        <div class="se-stat-card">
            <div class="se-stat-icon bg-primary-subtle text-primary">
                <i class="bi bi-box-seam"></i>
            </div>
            <div>
                <p class="se-stat-value" th:text="${products.size()}">0</p>
                <p class="se-stat-label">Total Products</p>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="se-stat-card">
            <div class="se-stat-icon bg-success-subtle text-success">
                <i class="bi bi-check-circle"></i>
            </div>
            <div>
                <p class="se-stat-value"
                   th:text="${products.stream().filter(p -> p.available).count()}">0</p>
                <p class="se-stat-label">Active Listings</p>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="se-stat-card">
            <div class="se-stat-icon bg-warning-subtle text-warning">
                <i class="bi bi-exclamation-triangle"></i>
            </div>
            <div>
                <p class="se-stat-value"
                   th:text="${products.stream().filter(p -> p.stock <= 5 && p.stock > 0).count()}">0</p>
                <p class="se-stat-label">Low Stock</p>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="se-stat-card">
            <div class="se-stat-icon bg-danger-subtle text-danger">
                <i class="bi bi-x-circle"></i>
            </div>
            <div>
                <p class="se-stat-value"
                   th:text="${products.stream().filter(p -> !p.available).count()}">0</p>
                <p class="se-stat-label">Out of Stock</p>
            </div>
        </div>
    </div>
</div>
```

```css
.se-stat-card {
    background: var(--se-surface);
    border: 1px solid var(--se-border);
    border-radius: var(--se-radius-lg);
    padding: 1.25rem;
    display: flex;
    align-items: center;
    gap: 1rem;
    transition: var(--se-transition);
}

.se-stat-card:hover {
    box-shadow: var(--se-shadow-md);
}

.se-stat-icon {
    width: 50px;
    height: 50px;
    border-radius: var(--se-radius-md);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 1.5rem;
    flex-shrink: 0;
}

.se-stat-value {
    font-size: 1.5rem;
    font-weight: 700;
    color: var(--se-text);
    margin: 0;
    line-height: 1;
}

.se-stat-label {
    font-size: 0.8rem;
    color: var(--se-text-muted);
    margin: 0;
    margin-top: 0.25rem;
}
```

### 7.2 Add Product Form — Modal-Based

Convert the inline "Add Product" form to a **modal dialog** for cleaner UX:

```html
<!-- Trigger button -->
<button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#addProductModal">
    <i class="bi bi-plus-circle me-2"></i> Add New Product
</button>

<!-- Modal -->
<div class="modal fade" id="addProductModal" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <div class="modal-content">
            <div class="modal-header border-0 pb-0">
                <h5 class="modal-title fw-bold">
                    <i class="bi bi-plus-circle me-2 text-primary"></i> Add New Product
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <form th:action="@{/seller/products}" th:object="${productCreateRequest}" method="post">
                    <!-- Form fields with enhanced styling -->
                    <div class="row g-3">
                        <div class="col-md-8">
                            <label class="form-label fw-medium">Product Name</label>
                            <input type="text" class="form-control form-control-lg"
                                   th:field="*{name}" placeholder="e.g. Wireless Bluetooth Speaker">
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-medium">Price ($)</label>
                            <div class="input-group">
                                <span class="input-group-text"><i class="bi bi-currency-dollar"></i></span>
                                <input type="number" step="0.01" class="form-control form-control-lg"
                                       th:field="*{price}" placeholder="0.00">
                            </div>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-medium">Stock Quantity</label>
                            <input type="number" class="form-control" th:field="*{stock}" placeholder="0">
                        </div>
                        <div class="col-md-8">
                            <label class="form-label fw-medium">Description</label>
                            <textarea class="form-control" th:field="*{description}" rows="3"
                                      placeholder="Describe your product..."></textarea>
                        </div>
                    </div>
                    <div class="mt-4 d-flex justify-content-end gap-2">
                        <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-primary px-4">
                            <i class="bi bi-plus-circle me-2"></i> Add Product
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>
```

### 7.3 Product Table — Enhanced With Actions

Replace plain delete buttons with a dropdown actions menu:

```html
<td>
    <div class="dropdown">
        <button class="btn btn-light btn-sm dropdown-toggle" data-bs-toggle="dropdown">
            <i class="bi bi-three-dots-vertical"></i>
        </button>
        <ul class="dropdown-menu dropdown-menu-end se-dropdown">
            <li>
                <a class="dropdown-item" th:href="@{'/products/' + ${product.id}}">
                    <i class="bi bi-eye me-2"></i> View
                </a>
            </li>
            <li><hr class="dropdown-divider"></li>
            <li>
                <form th:action="@{'/seller/products/' + ${product.id} + '/delete'}" method="post">
                    <button type="submit" class="dropdown-item text-danger se-confirm-delete">
                        <i class="bi bi-trash me-2"></i> Delete
                    </button>
                </form>
            </li>
        </ul>
    </div>
</td>
```

---

## Section 8 — Admin Panel <a name="section-8"></a>

### 8.1 Admin Dashboard Stats

Add summary statistics at the top of the admin users page. This requires adding counts to `AdminController`:

```java
// Enhancement to AdminController.listUsers()
@GetMapping("/users")
public String listUsers(Model model) {
    List<UserResponse> users = adminService.listUsers();
    model.addAttribute("users", users);
    model.addAttribute("totalUsers", users.size());
    model.addAttribute("activeUsers", users.stream().filter(UserResponse::isActive).count());
    model.addAttribute("sellerCount", users.stream()
        .filter(u -> u.getRoles().contains("SELLER")).count());
    model.addAttribute("buyerCount", users.stream()
        .filter(u -> u.getRoles().contains("BUYER")).count());
    return "admin/users";
}
```

### 8.2 User Management Table — Enhanced

**Improvements:**
1. **User avatar initials** instead of plain text username
2. **Role badges with distinct colors** (already implemented but enhance)
3. **Confirmation modal** for status toggle (replace `confirm()`)
4. **Search/filter users** by name or role
5. **Batch action support** (optional advanced feature)

**Avatar initials component:**

```html
<td class="d-flex align-items-center gap-2">
    <div class="se-avatar-sm"
         th:text="${#strings.substring(user.username, 0, 1).toUpperCase()}">U</div>
    <div>
        <p class="mb-0 fw-medium" th:text="${user.username}">username</p>
        <p class="mb-0 text-muted small" th:text="${user.email}">email</p>
    </div>
</td>
```

```css
.se-avatar-sm {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    background: var(--se-primary);
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 600;
    font-size: 0.85rem;
    flex-shrink: 0;
}
```

### 8.3 Confirmation Modal (Replace `confirm()`)

Replace the browser-native `confirm()` dialog with a Bootstrap modal:

```html
<!-- Reusable confirmation modal -->
<div class="modal fade" id="confirmModal" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered modal-sm">
        <div class="modal-content">
            <div class="modal-body text-center py-4">
                <div class="mb-3">
                    <i class="bi bi-exclamation-triangle-fill text-warning fs-1"></i>
                </div>
                <h5 class="fw-bold mb-2">Are you sure?</h5>
                <p class="text-muted mb-4" id="confirmMessage">This action cannot be undone.</p>
                <div class="d-flex justify-content-center gap-2">
                    <button type="button" class="btn btn-light px-4" data-bs-dismiss="modal">Cancel</button>
                    <button type="button" class="btn btn-danger px-4" id="confirmAction">Confirm</button>
                </div>
            </div>
        </div>
    </div>
</div>
```

```javascript
// Generic confirmation modal handler
document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.se-confirm-delete, .se-confirm-toggle').forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.preventDefault();
            const form = btn.closest('form');
            const message = btn.dataset.confirmMessage || 'This action cannot be undone.';

            document.getElementById('confirmMessage').textContent = message;
            const modal = new bootstrap.Modal(document.getElementById('confirmModal'));

            document.getElementById('confirmAction').onclick = () => {
                form.submit();
                modal.hide();
            };

            modal.show();
        });
    });
});
```

### 8.4 Admin Orders Table — Enhanced

Add quick status update buttons directly in the orders table:

```html
<td>
    <div class="btn-group btn-group-sm" th:if="${order.status.name() == 'PENDING'}">
        <form th:action="@{'/admin/orders/' + ${order.id} + '/confirm'}" method="post" class="d-inline">
            <button type="submit" class="btn btn-sm btn-outline-info">
                <i class="bi bi-check me-1"></i> Confirm
            </button>
        </form>
    </div>
    <div class="btn-group btn-group-sm" th:if="${order.status.name() == 'CONFIRMED'}">
        <form th:action="@{'/admin/orders/' + ${order.id} + '/ship'}" method="post" class="d-inline">
            <button type="submit" class="btn btn-sm btn-outline-success">
                <i class="bi bi-truck me-1"></i> Ship
            </button>
        </form>
    </div>
    <span th:if="${order.status.name() == 'SHIPPED'}" class="text-muted small">
        <i class="bi bi-check-all text-success"></i> Complete
    </span>
</td>
```

> **Note:** This requires adding two new endpoints in `AdminController`:
> ```java
> @PostMapping("/orders/{id}/confirm")
> public String confirmOrder(@PathVariable Long id, RedirectAttributes ra) { ... }
>
> @PostMapping("/orders/{id}/ship")
> public String shipOrder(@PathVariable Long id, RedirectAttributes ra) { ... }
> ```

---

## Section 9 — Error Pages (400, 403, 404, 500) <a name="section-9"></a>

### 9.1 Error Page Redesign

**Current:** Plain centered text with a number.
**Target:** Illustrated, branded error pages with helpful guidance.

**Design pattern for all error pages:**

```
┌──────────────────────────────────────────────────┐
│  NAVBAR (minimal — brand + login only)            │
├──────────────────────────────────────────────────┤
│                                                   │
│           ┌────────────────────┐                  │
│           │   SVG Illustration │                  │
│           │   (e.g. broken box │                  │
│           │    for 404)        │                  │
│           └────────────────────┘                  │
│                                                   │
│           404                                     │
│     Page Not Found                                │
│                                                   │
│  The page you're looking for doesn't exist        │
│  or has been moved.                               │
│                                                   │
│  [ ← Back to Products ]   [ Go Home ]            │
│                                                   │
└──────────────────────────────────────────────────┘
```

**Enhanced 404 page:**

```html
<div class="container">
    <div class="row justify-content-center mt-5">
        <div class="col-md-6 text-center">
            <!-- Animated illustration -->
            <div class="se-error-illustration mb-4">
                <div class="se-error-number">404</div>
                <div class="se-error-icon">
                    <i class="bi bi-search"></i>
                </div>
            </div>

            <h2 class="fw-bold mb-2">Page Not Found</h2>
            <p class="text-muted mb-4" th:text="${error} ?: 'The page you are looking for does not exist or has been moved.'">
                The page you are looking for does not exist.
            </p>

            <div class="d-flex justify-content-center gap-3">
                <a th:href="@{/products}" class="btn btn-primary">
                    <i class="bi bi-bag me-2"></i> Browse Products
                </a>
                <button onclick="history.back()" class="btn btn-outline-secondary">
                    <i class="bi bi-arrow-left me-2"></i> Go Back
                </button>
            </div>
        </div>
    </div>
</div>
```

```css
.se-error-illustration {
    position: relative;
    margin-bottom: 2rem;
}

.se-error-number {
    font-size: 8rem;
    font-weight: 800;
    line-height: 1;
    background: linear-gradient(135deg, var(--se-primary) 0%, #7C3AED 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    opacity: 0.2;
}

.se-error-icon {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    font-size: 3rem;
    color: var(--se-primary);
    animation: se-float 3s ease-in-out infinite;
}

@keyframes se-float {
    0%, 100% { transform: translate(-50%, -50%); }
    50% { transform: translate(-50%, calc(-50% - 10px)); }
}
```

---

## Section 10 — Responsive Design & Mobile Optimization <a name="section-10"></a>

### 10.1 Breakpoint Strategy

| Breakpoint | Width | Product Grid | Table Behavior | Navbar |
|-----------|-------|-------------|---------------|--------|
| Mobile S | < 576px | 1 column | Stacked cards | Collapsed hamburger |
| Mobile L | 576-767px | 2 columns | Horizontal scroll | Collapsed hamburger |
| Tablet | 768-991px | 2-3 columns | Full table | Collapsed hamburger |
| Desktop | 992-1199px | 3 columns | Full table | Full horizontal |
| Desktop L | ≥ 1200px | 4 columns | Full table | Full horizontal |

### 10.2 Mobile-Specific Improvements

```css
/* Mobile-specific overrides */
@media (max-width: 575.98px) {
    /* Larger touch targets */
    .btn {
        min-height: 44px;
        min-width: 44px;
    }

    /* Stack price and button on product cards */
    .se-product-card .card-body .d-flex {
        flex-direction: column;
        gap: 0.75rem;
    }

    /* Full-width buttons on mobile */
    .se-product-card .btn {
        width: 100%;
    }

    /* Larger form inputs on mobile */
    .form-control,
    .form-select {
        font-size: 16px; /* Prevents iOS zoom on focus */
        padding: 0.75rem;
    }

    /* Compact table layout — stack on mobile */
    .table-responsive-stack thead {
        display: none;
    }

    .table-responsive-stack tbody tr {
        display: block;
        margin-bottom: 1rem;
        border: 1px solid var(--se-border);
        border-radius: var(--se-radius-md);
        padding: 0.75rem;
    }

    .table-responsive-stack tbody td {
        display: flex;
        justify-content: space-between;
        padding: 0.35rem 0;
        border: none;
    }

    .table-responsive-stack tbody td::before {
        content: attr(data-label);
        font-weight: 600;
        color: var(--se-text-muted);
    }
}
```

### 10.3 Touch-Friendly Improvements

1. **Increase button sizes** to meet 44px × 44px minimum (WCAG)
2. **Add swipe gestures** for order cards (optional, needs Hammer.js)
3. **Bottom navigation bar** on mobile for key actions
4. **Pull-to-refresh** visual indicator (CSS-only)

**Mobile bottom navigation:**

```html
<!-- Mobile-only bottom nav — visible < 768px -->
<nav class="se-bottom-nav d-md-none" sec:authorize="isAuthenticated()">
    <a th:href="@{/products}" class="se-bottom-nav-item">
        <i class="bi bi-bag"></i>
        <span>Products</span>
    </a>
    <a th:href="@{/my-orders}" class="se-bottom-nav-item" sec:authorize="hasRole('BUYER')">
        <i class="bi bi-receipt"></i>
        <span>Orders</span>
    </a>
    <a th:href="@{/seller/products}" class="se-bottom-nav-item" sec:authorize="hasRole('SELLER')">
        <i class="bi bi-box-seam"></i>
        <span>My Shop</span>
    </a>
    <a th:href="@{/admin/users}" class="se-bottom-nav-item" sec:authorize="hasRole('ADMIN')">
        <i class="bi bi-shield-lock"></i>
        <span>Admin</span>
    </a>
</nav>
```

```css
.se-bottom-nav {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    background: var(--se-surface);
    border-top: 1px solid var(--se-border);
    display: flex;
    justify-content: space-around;
    padding: 0.5rem 0;
    z-index: 1040;
    box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
}

.se-bottom-nav-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    font-size: 0.7rem;
    color: var(--se-text-muted);
    text-decoration: none;
    padding: 0.25rem 0.75rem;
    transition: var(--se-transition);
}

.se-bottom-nav-item i {
    font-size: 1.25rem;
}

.se-bottom-nav-item.active,
.se-bottom-nav-item:hover {
    color: var(--se-primary);
}

/* Add bottom padding to body when bottom nav is visible */
@media (max-width: 767.98px) {
    body {
        padding-bottom: 70px;
    }
}
```

---

## Section 11 — Micro-Interactions & Animations <a name="section-11"></a>

### 11.1 CSS Transitions & Animations

```css
/* ═══ Card hover effects ═══ */
.card {
    transition: transform 0.2s ease, box-shadow 0.2s ease;
}

/* ═══ Button loading state ═══ */
.btn-loading {
    position: relative;
    pointer-events: none;
    opacity: 0.8;
}

.btn-loading::after {
    content: '';
    position: absolute;
    right: 0.75rem;
    top: 50%;
    transform: translateY(-50%);
    width: 16px;
    height: 16px;
    border: 2px solid transparent;
    border-top-color: currentColor;
    border-radius: 50%;
    animation: se-spin 0.6s linear infinite;
}

@keyframes se-spin {
    to { transform: translateY(-50%) rotate(360deg); }
}

/* ═══ Page fade-in ═══ */
main {
    animation: se-fadeIn 0.3s ease;
}

@keyframes se-fadeIn {
    from { opacity: 0; transform: translateY(8px); }
    to { opacity: 1; transform: translateY(0); }
}

/* ═══ Alert slide-in ═══ */
.alert {
    animation: se-slideDown 0.3s ease;
}

@keyframes se-slideDown {
    from { opacity: 0; transform: translateY(-10px); }
    to { opacity: 1; transform: translateY(0); }
}

/* ═══ Badge pulse for low stock ═══ */
.se-stock-low {
    animation: se-pulse 2s ease-in-out infinite;
}

@keyframes se-pulse {
    0%, 100% { opacity: 1; }
    50% { opacity: 0.6; }
}

/* ═══ Form input focus glow ═══ */
.form-control:focus,
.form-select:focus {
    border-color: var(--se-primary);
    box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.15);
}
```

### 11.2 Toast Notifications (Replace Static Alerts)

```javascript
// shopease.js — Toast notification system
function showToast(message, type = 'success') {
    const toastContainer = document.getElementById('toastContainer');
    if (!toastContainer) return;

    const icons = {
        success: 'bi-check-circle-fill',
        danger: 'bi-x-circle-fill',
        warning: 'bi-exclamation-triangle-fill',
        info: 'bi-info-circle-fill'
    };

    const toastEl = document.createElement('div');
    toastEl.className = `toast align-items-center border-0 bg-${type} text-white`;
    toastEl.setAttribute('role', 'alert');
    toastEl.innerHTML = `
        <div class="d-flex">
            <div class="toast-body d-flex align-items-center gap-2">
                <i class="bi ${icons[type]}"></i>
                ${message}
            </div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto"
                    data-bs-dismiss="toast"></button>
        </div>
    `;

    toastContainer.appendChild(toastEl);
    const toast = new bootstrap.Toast(toastEl, { delay: 4000 });
    toast.show();

    toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
}

// Auto-convert flash alerts to toasts on page load
document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.alert[data-auto-toast]').forEach(alert => {
        const type = alert.classList.contains('alert-success') ? 'success' :
                     alert.classList.contains('alert-danger') ? 'danger' :
                     alert.classList.contains('alert-warning') ? 'warning' : 'info';
        showToast(alert.textContent.trim(), type);
        alert.remove();
    });
});
```

```html
<!-- Add toast container to layout fragment, before </body> -->
<div id="toastContainer"
     class="toast-container position-fixed top-0 end-0 p-3"
     style="z-index: 1090;">
</div>
```

### 11.3 Button Loading States

```javascript
// Auto-add loading state on form submission
document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('form').forEach(form => {
        form.addEventListener('submit', () => {
            const submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn && !submitBtn.classList.contains('no-loading')) {
                submitBtn.classList.add('btn-loading');
                submitBtn.disabled = true;
                const originalText = submitBtn.innerHTML;
                submitBtn.innerHTML = `<span class="me-2">Processing...</span>`;
                // Re-enable after 5s as fallback
                setTimeout(() => {
                    submitBtn.classList.remove('btn-loading');
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = originalText;
                }, 5000);
            }
        });
    });
});
```

---

## Section 12 — Accessibility (WCAG 2.1 AA Compliance) <a name="section-12"></a>

### 12.1 Accessibility Checklist

| # | Requirement | Current State | Fix |
|---|------------|---------------|-----|
| 1 | All images have `alt` text | N/A (no images yet) | Add `alt` on product images when implemented |
| 2 | Color contrast ≥ 4.5:1 for text | ⚠️ Bootstrap defaults are sometimes low | Use custom palette (Section 2) — all colors verified |
| 3 | Focus indicators visible | ✅ Bootstrap provides default focus | Enhance with custom `box-shadow` on focus |
| 4 | Keyboard navigable | ⚠️ Custom dropdowns need `aria` attrs | Add `aria-label`, `role`, `aria-expanded` |
| 5 | Form labels associated to inputs | ✅ `<label for>` is used correctly | No change needed |
| 6 | Screen reader only text | ❌ Missing skip-to-content link | Add skip link |
| 7 | Semantic HTML | ⚠️ `<div>` used where `<main>`, `<section>` needed | Replace with semantic elements |
| 8 | ARIA landmarks | ❌ Missing `role="navigation"`, `role="main"` | Add to layout fragments |
| 9 | Error messages linked to inputs | ⚠️ `th:errors` not linked via `aria-describedby` | Add `aria-describedby` |
| 10 | Reduced motion support | ❌ Not implemented | Add `prefers-reduced-motion` media query |

### 12.2 Key Fixes

**Skip-to-content link:**
```html
<!-- First element in <body> -->
<a href="#mainContent" class="se-skip-link">Skip to main content</a>
```

```css
.se-skip-link {
    position: absolute;
    top: -100%;
    left: 0;
    background: var(--se-primary);
    color: white;
    padding: 0.5rem 1rem;
    z-index: 9999;
    border-radius: 0 0 var(--se-radius-sm) 0;
    font-weight: 600;
}

.se-skip-link:focus {
    top: 0;
}
```

**Reduced motion support:**
```css
@media (prefers-reduced-motion: reduce) {
    *,
    *::before,
    *::after {
        animation-duration: 0.01ms !important;
        animation-iteration-count: 1 !important;
        transition-duration: 0.01ms !important;
    }
}
```

**ARIA-enhanced form errors:**
```html
<input type="text" class="form-control" id="username" th:field="*{username}"
       th:aria-describedby="${#fields.hasErrors('username')} ? 'usernameError' : null"
       th:classappend="${#fields.hasErrors('username')} ? 'is-invalid'">
<div class="invalid-feedback" id="usernameError"
     th:if="${#fields.hasErrors('username')}"
     th:errors="*{username}"></div>
```

---

## Section 13 — Performance Optimization <a name="section-13"></a>

### 13.1 Asset Loading Optimization

| Optimization | Implementation | Impact |
|-------------|---------------|--------|
| CSS in `<head>`, JS before `</body>` | Already done with Bootstrap | ✅ Prevents FOUC |
| Preconnect to CDN origins | Add `<link rel="preconnect">` for fonts.googleapis.com, cdn.jsdelivr.net | ⚡ 100-300ms faster first paint |
| Defer non-critical JS | Add `defer` attribute to `shopease.js` | ⚡ Faster page interactive time |
| Minify custom CSS/JS | Use Maven frontend plugin or manual minification for production | 📉 30-50% smaller files |
| Cache busting | Use `th:href="@{/css/shopease.css?v=__${@buildVersion}__}"` | 🔄 Prevents stale cache |
| Lazy load images | Add `loading="lazy"` to product images (when implemented) | ⚡ Faster initial load |

### 13.2 Server-Side Optimization for UX

| Optimization | Implementation | UX Benefit |
|-------------|---------------|-----------|
| JPA fetch join for orders | `@EntityGraph` or `JOIN FETCH` in OrderRepository | Prevents N+1 queries; faster My Orders page |
| Product image CDN | Store images on Cloudinary or AWS S3; serve via CDN | Fast global image delivery |
| Response compression | `server.compression.enabled: true` in `application.yml` | 60-80% smaller HTML responses |
| Database indexes | Add indexes on `products.seller_id`, `orders.buyer_id`, `products.name` | Faster queries as data grows |

**Add to application.yml:**
```yaml
server:
  compression:
    enabled: true
    mime-types: text/html,text/css,application/javascript,application/json
    min-response-size: 1024
```

**Add EntityGraph for orders:**
```java
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"buyer", "items", "items.product"})
    List<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    @EntityGraph(attributePaths = {"buyer", "items", "items.product"})
    List<Order> findAll();
}
```

---

## Section 14 — Implementation Roadmap & Priority Matrix <a name="section-14"></a>

### 14.1 Priority Matrix (Impact vs Effort)

```
              HIGH IMPACT
                  │
    ┌─────────────┼─────────────┐
    │             │             │
    │  QUICK WINS │   BIG BETS  │
    │  ──────────  │  ─────────  │
    │  • Shared    │  • Product  │
    │    layout    │    search   │
    │    template  │  • Mobile   │
    │  • Custom    │    bottom   │
    │    CSS       │    nav      │
    │  • Icons     │  • Toast    │
    │  • Favicon   │    system   │
    │  • Footer    │  • Product  │
    │             │    images   │
    │             │             │
LOW ─┼─────────────┼─────────────┤── HIGH
EFFORT│             │             │   EFFORT
    │  FILL-INS   │  STRETCH    │
    │  ──────────  │  ─────────  │
    │  • Button    │  • Dark     │
    │    loading   │    mode     │
    │    states    │  • Confetti │
    │  • Error     │    animation│
    │    page      │  • PWA      │
    │    redesign  │    support  │
    │  • a11y      │  • Advanced │
    │    fixes     │    filters  │
    │             │             │
    └─────────────┼─────────────┘
              LOW IMPACT
```

### 14.2 Implementation Phases

#### Phase 1 — Foundation (Day 1-2) — Must Do

| # | Task | Files to Create/Modify | Time Estimate |
|---|------|----------------------|---------------|
| 1 | Create `shopease.css` custom design system | `static/css/shopease.css` | 2 hours |
| 2 | Create shared layout fragment | `templates/fragments/layout.html` | 1 hour |
| 3 | Refactor ALL 14 pages to use layout fragments | All 14 HTML files | 3 hours |
| 4 | Add Google Fonts (Inter) + Bootstrap Icons CDN | Layout fragment `<head>` | 15 min |
| 5 | Create favicon SVG | `static/images/favicon.svg` | 15 min |
| 6 | Add footer to layout | Layout fragment | 15 min |

#### Phase 2 — Core Pages (Day 3-4) — High Value

| # | Task | Files to Create/Modify | Time Estimate |
|---|------|----------------------|---------------|
| 7 | Redesign login page (split-screen) | `templates/login.html`, `shopease.css` | 2 hours |
| 8 | Redesign register page (role cards, password strength) | `templates/register.html`, `shopease.js` | 2 hours |
| 9 | Enhance product cards (hover effects, stock badges) | `templates/products/list.html`, `shopease.css` | 1.5 hours |
| 10 | Add search bar to product list | `ProductController.java`, `ProductRepository.java`, `list.html` | 2 hours |
| 11 | Enhance product detail (quantity selector, layout) | `templates/products/detail.html` | 1 hour |
| 12 | Add order progress stepper | `templates/orders/confirm.html`, `shopease.css` | 1 hour |

#### Phase 3 — Dashboards & Admin (Day 5) — Professional Polish

| # | Task | Files to Create/Modify | Time Estimate |
|---|------|----------------------|---------------|
| 13 | Seller dashboard stats row | `templates/seller/products.html` | 1 hour |
| 14 | Add Product modal (replace inline form) | `templates/seller/products.html` | 1 hour |
| 15 | Admin user management enhancements | `templates/admin/users.html`, `AdminController.java` | 1.5 hours |
| 16 | Admin order status update buttons | `AdminController.java`, `admin/orders.html` | 1 hour |
| 17 | Confirmation modal (replace `confirm()`) | Layout fragment, `shopease.js` | 1 hour |

#### Phase 4 — Polish & Delight (Day 6) — Competitive Edge

| # | Task | Files to Create/Modify | Time Estimate |
|---|------|----------------------|---------------|
| 18 | Toast notification system | `shopease.js`, layout fragment | 1 hour |
| 19 | Button loading states | `shopease.js`, `shopease.css` | 30 min |
| 20 | Page fade-in animations | `shopease.css` | 15 min |
| 21 | Error pages redesign (animated numbers) | All error HTML files | 1 hour |
| 22 | Empty state components | Affected pages | 1 hour |
| 23 | Responsive mobile bottom nav | Layout fragment, `shopease.css` | 1 hour |
| 24 | Accessibility fixes (skip link, ARIA, reduced motion) | Layout fragment, forms | 1 hour |

### 14.3 Total Estimated Effort

| Phase | Time | Cumulative |
|-------|------|-----------|
| Phase 1 — Foundation | ~7 hours | 7 hours |
| Phase 2 — Core Pages | ~9.5 hours | 16.5 hours |
| Phase 3 — Dashboards | ~5.5 hours | 22 hours |
| Phase 4 — Polish | ~5.75 hours | ~28 hours |

**Recommended split:** skt handles CSS design system + templates; jony handles JavaScript interactions + backend search endpoint.

---

## Section 15 — File-by-File Change Reference <a name="section-15"></a>

### 15.1 New Files to Create

| File Path | Purpose |
|-----------|---------|
| `src/main/resources/static/css/shopease.css` | Custom design system — colors, typography, components, animations |
| `src/main/resources/static/js/shopease.js` | Toast notifications, confirmation modals, password strength, loading states |
| `src/main/resources/static/images/favicon.svg` | Browser tab icon |
| `src/main/resources/templates/fragments/layout.html` | Shared navbar, head, footer, scripts fragments |

### 15.2 Files to Modify

| File | Summary of Changes |
|------|-------------------|
| `templates/login.html` | Split-screen layout; brand panel; password toggle; remove duplicate navbar |
| `templates/register.html` | Split-screen layout; role selection cards; password strength bar; remove duplicate navbar |
| `templates/products/list.html` | Use layout fragments; add search bar; enhanced product cards; empty state |
| `templates/products/detail.html` | Use layout fragments; quantity +/- selector; product image placeholder; related products |
| `templates/orders/confirm.html` | Use layout fragments; order stepper; celebration design |
| `templates/orders/detail.html` | Use layout fragments; order timeline; better visual hierarchy |
| `templates/orders/my-orders.html` | Use layout fragments; color-coded order cards; empty state |
| `templates/seller/products.html` | Use layout fragments; stats row; modal add form; action dropdown |
| `templates/admin/users.html` | Use layout fragments; stats row; avatar initials; confirmation modal |
| `templates/admin/orders.html` | Use layout fragments; status update buttons; better table |
| `templates/error/400.html` | Animated error number; helpful guidance; dual CTAs |
| `templates/error/403.html` | Animated error number; lock icon; helpful guidance |
| `templates/error/404.html` | Animated error number; search icon; helpful guidance |
| `templates/error/500.html` | Animated error number; gear icon; helpful guidance |
| `ProductController.java` | Add search and sort parameters |
| `ProductRepository.java` | Add `searchByNameOrDescription` JPQL query |
| `AdminController.java` | Add user stats; add order confirm/ship endpoints |
| `OrderRepository.java` | Add `@EntityGraph` for eager loading |
| `application.yml` | Add response compression configuration |

### 15.3 Recommended Directory Structure After Changes

```
src/main/resources/
├── application.yml          (add compression config)
├── static/
│   ├── css/
│   │   └── shopease.css     (NEW — custom design system)
│   ├── js/
│   │   └── shopease.js      (NEW — interactions & utilities)
│   └── images/
│       └── favicon.svg      (NEW — browser tab icon)
└── templates/
    ├── fragments/
    │   └── layout.html      (NEW — shared navbar/footer/head/scripts)
    ├── login.html            (REFACTORED — split-screen)
    ├── register.html         (REFACTORED — role cards)
    ├── products/
    │   ├── list.html         (REFACTORED — search + enhanced cards)
    │   └── detail.html       (REFACTORED — quantity selector)
    ├── orders/
    │   ├── confirm.html      (REFACTORED — stepper + celebration)
    │   ├── detail.html       (REFACTORED — timeline)
    │   └── my-orders.html    (REFACTORED — color-coded cards)
    ├── seller/
    │   └── products.html     (REFACTORED — stats + modal form)
    ├── admin/
    │   ├── users.html        (REFACTORED — stats + avatars)
    │   └── orders.html       (REFACTORED — action buttons)
    └── error/
        ├── 400.html          (REFACTORED — illustrated)
        ├── 403.html          (REFACTORED — illustrated)
        ├── 404.html          (REFACTORED — illustrated)
        └── 500.html          (REFACTORED — illustrated)
```

---

## Summary — Before vs After

| Dimension | Before (Current) | After (Improved) |
|-----------|------------------|-----------------|
| Brand identity | None — pure Bootstrap defaults | Custom color palette, Inter font, favicon, branded navbar |
| Layout consistency | 14 files each with copy-pasted navbar | Single shared layout fragment |
| Navigation | Static navbar, no icons, no dropdown | Icon-enriched links, user dropdown menu, mobile bottom nav |
| Product discovery | No search, no sort, no filter | Full-text search, sort by price/date, visual stock indicators |
| Product presentation | Text-only cards, no hierarchy | Image placeholders, hover effects, stock badges, seller attribution |
| Order experience | Plain confirmation | Celebration design, order stepper, color-coded status |
| Seller tools | Inline form, plain table | Stats dashboard, modal add form, action dropdowns |
| Admin experience | Plain tables | Avatar initials, confirmation modals, order status management |
| Error handling | Static text pages | Animated illustrations, dual CTAs, contextual guidance |
| Mobile experience | Basic responsive grid | Bottom navigation, touch-friendly targets, stacked cards |
| Interactions | None | Toast notifications, loading states, smooth animations |
| Accessibility | Minimal | Skip link, ARIA labels, reduced motion, keyboard nav |
| Performance | Default | Compression, lazy loading, preconnect, EntityGraph for N+1 |

---

> **Every improvement in this guide follows a clear engineering rationale: reduce user cognitive load, increase task completion speed, and provide a polished, professional experience that differentiates ShopEase from default Bootstrap templates. The phased approach ensures incremental value delivery without breaking the existing working codebase.**

---
*Document Version 1.0 | CSE 3220 Software Engineering Lab | ShopEase UI/UX Improvement Blueprint | Team: skt & jony*
