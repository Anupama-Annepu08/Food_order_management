# 🍽 Saveur — Online Food Order Management System
**Spring Boot · Thymeleaf · JPA/H2 · Glassmorphism UI**

---

## Tech Stack
| Layer       | Technology                              |
|-------------|-----------------------------------------|
| Backend     | Spring Boot 3.2, Spring MVC, Spring Security, Spring Data JPA |
| Templating  | Thymeleaf 3                             |
| Database    | H2 (dev) → MySQL/PostgreSQL (prod)      |
| Frontend    | Vanilla HTML/CSS/JS — Glassmorphism UI  |
| Auth        | BCrypt + HttpSession                    |
| Fonts       | Cormorant Garamond + DM Sans            |

---

## Quick Start
```bash
cd foodorder
mvn spring-boot:run
```
Open → **http://localhost:8080**

---

## Logins

### Customer Login
URL: `http://localhost:8080/login`
| Email | Password | Role |
|-------|----------|------|
| Register a new account | — | USER |

### Admin Login (Separate Portal)
URL: `http://localhost:8080/admin/login`
| Email | Password |
|-------|----------|
| admin@saveur.com | admin123 |

Admin dashboard → `http://localhost:8080/admin/dashboard`

---

## Pages

### Customer Side
| Route            | Description                        |
|------------------|------------------------------------|
| `/`              | Landing page                       |
| `/login`         | Customer login                     |
| `/register`      | Customer registration              |
| `/menu`          | Menu with search + category filter |
| `/cart`          | Cart review + order summary        |
| `/orders`        | Order history + status tracker + cancel |
| `/logout`        | Clears session                     |

### Admin Side
| Route                        | Description                              |
|------------------------------|------------------------------------------|
| `/admin/login`               | Separate admin login portal              |
| `/admin/dashboard`           | Stats, order queue, most sold items      |
| `/admin/orders`              | All orders with search, filter, pagination |
| `/admin/menu`                | Add / Edit / Delete / Toggle menu items  |
| `/admin/logout`              | Admin logout                             |

---

## Modules Implemented

| Module               | Status | Details |
|----------------------|--------|---------|
| Core Management      | ✅     | Order ID, items, quantity, status tracked |
| Search & Filter      | ✅     | Filter orders by status, search by customer; menu search |
| Analytics            | ✅     | Order counts, revenue, most sold items |
| Pagination & Sorting | ✅     | 10 orders per page on admin orders page |
| Frontend             | ✅     | Glassmorphism UI, category filters, responsive |
| Exception Handling   | ✅     | GlobalExceptionHandler + cancel validation |

---

## Order Status Flow
```
PENDING → PREPARING → OUT_FOR_DELIVERY → DELIVERED
                                       ↘ CANCELLED
```
- Admin updates status via dashboard or orders page
- Customer can cancel PENDING orders from their orders page

---

## Switching to MySQL (Production)
1. Uncomment MySQL dependency in `pom.xml`
2. Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/saveurdb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update
```

---

## Promo Codes (demo)
| Code       | Discount |
|------------|----------|
| `SAVEUR10` | 10% off  |
| `WELCOME`  | 15% off  |
