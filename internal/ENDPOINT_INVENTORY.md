# ShopEase — Endpoint Inventory

Generated: 2026-04-02 | Full endpoint catalogue with controller → service mapping

---

## REST API Endpoints (`/api/**`)

### ProductApiController — `/api/products`

| Method | Path | Controller Method | Service Method | Auth | Status Codes | Notes |
|--------|------|-------------------|----------------|------|--------------|-------|
| GET | `/api/products` | `listProducts` | `ProductService.search()` | Authenticated | 200 | Paginated (page, size, search, category) |
| GET | `/api/products/{id}` | `getProduct` | `ProductService.findById()` | Authenticated | 200, 404 | ResourceNotFoundException → 404 |
| POST | `/api/products` | `createProduct` | `ProductService.createProduct()` | Authenticated | 201, 400, 403 | @Valid; SELLER check in service |
| PUT | `/api/products/{id}` | `updateProduct` | `ProductService.updateProduct()` | Authenticated | 200, 400, 403, 404 | Ownership check in service |
| DELETE | `/api/products/{id}` | `deleteProduct` | `ProductService.deleteById()` | Authenticated | 204, 403, 404 | Ownership check in service |

### OrderApiController — `/api/orders`

| Method | Path | Controller Method | Service Method | Auth | Status Codes | Notes |
|--------|------|-------------------|----------------|------|--------------|-------|
| POST | `/api/orders` | `placeOrder` | `OrderService.placeOrder()` | Authenticated | 201, 400 | @Valid; InsufficientStockException → 400 |
| GET | `/api/orders` | `getMyOrders` | `OrderService.getMyOrders()` | Authenticated | 200 | **No pagination** — returns List |
| GET | `/api/orders/{id}` | `getOrder` | `OrderService.getOrderById()` | Authenticated | 200, 404 | **No IDOR protection** |
| PATCH | `/api/orders/{id}/status` | `updateOrderStatus` | `OrderService.updateStatus()` | Authenticated | 200, 404 | **No role guard** — any user can call |

### AdminApiController — `/api/admin`

| Method | Path | Controller Method | Service Method | Auth | Status Codes | Notes |
|--------|------|-------------------|----------------|------|--------------|-------|
| GET | `/api/admin/users` | `listUsers` | `AdminService.listUsers()` | ADMIN | 200 | **No pagination** — returns List |
| PATCH | `/api/admin/users/{id}/toggle` | `toggleUserStatus` | `AdminService.toggleUserStatus()` | ADMIN | 200, 404 | "toggle" is a verb in the path |
| GET | `/api/admin/stats` | `getDashboardStats` | `AdminService.getDashboardStats()` | ADMIN | 200 | Returns Map<String, Object> |

---

## MVC View Endpoints (Thymeleaf — return HTML templates)

### AuthController

| Method | Path | Controller Method | Service Method | Auth | Template |
|--------|------|-------------------|----------------|------|----------|
| GET | `/login` | `loginPage` | — | Public | `login` |
| GET | `/register` | `registerPage` | — | Public | `register` |
| POST | `/register` | `register` | `UserService.register()` + auto-login | Public | redirect:/products or `register` |

### HomeController

| Method | Path | Controller Method | Service/Repo | Auth | Template |
|--------|------|-------------------|--------------|------|----------|
| GET | `/` | `home` | `ProductRepository` (direct), `UserRepository` (direct), `OrderRepository` (direct), `ProductService` | Public | `index` |

**Note**: HomeController bypasses service layer — calls repositories directly.

### ProductController

| Method | Path | Controller Method | Service Method | Auth | Template |
|--------|------|-------------------|----------------|------|----------|
| GET | `/products` | `listProducts` | `ProductService.search()`, `getAllCategories()` | Authenticated | `products/list` |
| GET | `/products/{id}` | `productDetail` | `ProductService.findById()` | Authenticated | `products/detail` |

### OrderController

| Method | Path | Controller Method | Service Method | Auth | Template |
|--------|------|-------------------|----------------|------|----------|
| POST | `/orders` | `placeOrder` | `OrderService.placeOrder()` | BUYER | redirect:/orders/{id}/confirm |
| GET | `/orders/{id}/confirm` | `orderConfirmation` | `OrderService.getOrderById()` | BUYER | `orders/confirm` — **No IDOR check** |
| GET | `/my-orders` | `myOrders` | `OrderService.getMyOrders()` | BUYER | `orders/my-orders` |
| GET | `/orders/{id}` | `orderDetail` | `OrderService.getOrderById()` | BUYER | `orders/detail` — **No IDOR check** |

### ProfileController

| Method | Path | Controller Method | Service/Repo | Auth | Template |
|--------|------|-------------------|--------------|------|----------|
| GET | `/profile` | `profile` | `UserRepository` (direct), `OrderRepository` (direct), `ProductRepository` (direct) | Authenticated | `profile` |

**Note**: ProfileController bypasses service layer entirely — three direct repository injections.

### SellerController — `/seller`

| Method | Path | Controller Method | Service Method | Auth | Template |
|--------|------|-------------------|----------------|------|----------|
| GET | `/seller/products` | `sellerProducts` | `ProductService.findBySellerUsername()`, `getSellerStats()` | SELLER/ADMIN | `seller/products` |
| POST | `/seller/products` | `createProduct` | `ProductService.createProduct()` | SELLER/ADMIN | redirect or `seller/products` |
| GET | `/seller/products/{id}/edit` | `editProductForm` | `ProductService.findById()` | SELLER/ADMIN | `seller/edit-product` |
| POST | `/seller/products/{id}/edit` | `updateProduct` | `ProductService.updateProduct()` | SELLER/ADMIN | redirect or `seller/edit-product` |
| POST | `/seller/products/{id}/delete` | `deleteProduct` | `ProductService.deleteById()` | SELLER/ADMIN | redirect:/seller/products |
| GET | `/seller/orders` | `sellerOrders` | `ProductService.getSellerOrders()` — **domain leak** | SELLER/ADMIN | `seller/orders` |
| POST | `/seller/orders/{id}/status` | `updateOrderStatus` | `ProductService.updateSellerOrderStatus()` — **domain leak** | SELLER/ADMIN | redirect:/seller/orders |

### AdminController — `/admin`

| Method | Path | Controller Method | Service Method | Auth | Template |
|--------|------|-------------------|----------------|------|----------|
| GET | `/admin` | `dashboard` | `AdminService.getDashboardStats()` | ADMIN | `admin/dashboard` |
| GET | `/admin/users` | `listUsers` | `AdminService.listUsers()` | ADMIN | `admin/users` |
| POST | `/admin/users/{id}/toggle` | `toggleUserStatus` | `AdminService.toggleUserStatus()` | ADMIN | redirect:/admin/users |
| GET | `/admin/orders` | `listAllOrders` | `AdminService.listAllOrders()` | ADMIN | `admin/orders` |
| POST | `/admin/orders/{id}/status` | `updateOrderStatus` | `AdminService.updateOrderStatus()` | ADMIN | redirect:/admin/orders |

---

## Endpoint Count Summary

| Category | Count |
|----------|-------|
| REST API endpoints (`/api/**`) | 12 |
| MVC view endpoints | 19 |
| **Total** | **31** |

---

## Violations Quick Reference

| Endpoint | Violation | Severity |
|----------|-----------|----------|
| `GET /api/orders/{id}` | No IDOR protection | P0 |
| `GET /orders/{id}` | No IDOR protection | P0 |
| `GET /orders/{id}/confirm` | No IDOR protection | P0 |
| `PATCH /api/orders/{id}/status` | No role restriction (any auth user) | P1 |
| `POST /register` | Role can be set to ADMIN by user | P0 |
| `GET /api/orders` | Missing pagination | P1 |
| `GET /api/admin/users` | Missing pagination | P1 |
| `PATCH /api/admin/users/{id}/toggle` | Verb in URI path | P2 |
| All `/api/**` | No versioning (/api/v1/) | P2 |
| All `/api/**` | No HATEOAS links | P3 |
