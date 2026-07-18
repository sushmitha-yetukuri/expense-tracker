# Smart Expense Tracker API

A Spring Boot 3 / Java 21 REST API for tracking personal income and expenses, with category-based budgets, budget alerts, monthly reports, dashboard statistics, and CSV export.

## Tech Stack

- Java 21, Spring Boot 3.3
- Spring Security + JWT (jjwt)
- Spring Data JPA (Hibernate) + MySQL
- Maven
- springdoc-openapi (Swagger UI)
- Apache Commons CSV (export)
- Lombok

## Folder Structure

```
src/main/java/com/expensetracker/
├── controller/   # AuthController, ExpenseController, IncomeController, CategoryController,
│                 # BudgetController, DashboardController, ReportController, ExportController
├── service/      # Business logic, one service per domain area
├── repository/   # Spring Data JPA repositories
├── entity/       # User, Category, Expense, Income, Budget, Role, CategoryType
├── dto/          # Request/response DTOs
├── security/     # JwtUtil, JwtAuthenticationFilter, UserDetailsServiceImpl
├── config/       # SecurityConfig, OpenApiConfig, DefaultCategorySeeder
├── exception/    # ResourceNotFoundException, DuplicateResourceException, GlobalExceptionHandler
└── util/         # CurrentUserProvider, CsvExportUtil
```

## Database Schema (auto-created by Hibernate `ddl-auto: update`)

| Table        | Key columns                                                                        |
|--------------|--------------------------------------------------------------------------------------|
| `users`      | id, full_name, email (unique), password (bcrypt), role, created_at                  |
| `categories` | id, name, type (`INCOME`/`EXPENSE`), owner_id (FK→users, **nullable** = global default) |
| `expenses`   | id, user_id (FK), category_id (FK), amount, description, date, created_at           |
| `income`     | id, user_id (FK), category_id (FK), amount, description, date, created_at           |
| `budgets`    | id, user_id (FK), category_id (FK), monthly_limit, budget_month ("yyyy-MM"), created_at |

**Relationships**
- `User` 1—* `Expense`, `User` 1—* `Income`, `User` 1—* `Budget`
- `Category` 1—* `Expense`, `Category` 1—* `Income`, `Category` 1—* `Budget`
- A `Category` with `owner_id = NULL` is a global default (Food, Transport, Salary, ...) seeded on first startup; a category with an owner is a custom one visible only to its creator.
- Unique constraint on `budgets (user_id, category_id, budget_month)` — one budget per category per month.

## Setup

1. **Create the database** (optional — `createDatabaseIfNotExist=true` handles it):
   ```sql
   CREATE DATABASE expense_tracker;
   ```
2. **Configure credentials** in `src/main/resources/application.yml` or via env vars:
   ```yaml
   spring.datasource.username: root
   spring.datasource.password: root
   app.jwt.secret: <base64-encoded 256-bit secret>   # override with JWT_SECRET in prod
   ```
3. **Run**:
   ```bash
   mvn spring-boot:run
   ```
   On first startup, `DefaultCategorySeeder` inserts default global categories (Food, Transport, Housing, Utilities, Entertainment, Health, Shopping, Other / Salary, Freelance, Investment, Gift, Other) if the `categories` table is empty.
4. **Swagger UI**: `http://localhost:8080/swagger-ui.html`
5. **Postman**: import the OpenAPI spec from `http://localhost:8080/api-docs`.

## Authentication Flow

1. `POST /api/auth/register` → creates a `USER`, returns a JWT.
2. `POST /api/auth/login` → returns a JWT for an existing user.
3. Send the token on every other request:
   ```
   Authorization: Bearer <token>
   ```

## REST API Reference

> The original spec listed bare paths (`POST /register`, `GET /expense`, etc). This implementation namespaces everything under `/api` — update `SecurityConfig.PUBLIC_ENDPOINTS` and the controller `@RequestMapping`s if you need the bare paths instead.

### Auth
| Method | Endpoint             | Auth | Body |
|--------|-----------------------|------|------|
| POST   | `/api/auth/register` | none | `{ "fullName", "email", "password" }` |
| POST   | `/api/auth/login`    | none | `{ "email", "password" }` |

### Categories
| Method | Endpoint          | Auth | Notes |
|--------|--------------------|------|-------|
| POST   | `/api/categories` | JWT  | `{ "name", "type": "EXPENSE" \| "INCOME" }` — creates a custom category owned by you |
| GET    | `/api/categories` | JWT  | Returns global defaults + your custom categories |

### Expenses
| Method | Endpoint                                                                                     | Auth | Notes |
|--------|-------------------------------------------------------------------------------------------------|------|-------|
| POST   | `/api/expense`                                                                                 | JWT  | `{ "categoryId", "amount", "description", "date"? }` |
| GET    | `/api/expense/{id}`                                                                             | JWT  | |
| PUT    | `/api/expense/{id}`                                                                             | JWT  | |
| DELETE | `/api/expense/{id}`                                                                             | JWT  | |
| GET    | `/api/expense?categoryId=&startDate=&endDate=&page=&size=&sortBy=&direction=`                  | JWT  | Search by date range + category, paginated/sorted (default: `date desc`) |

### Income
| Method | Endpoint                                                                                    | Auth | Notes |
|--------|-------------------------------------------------------------------------------------------------|------|-------|
| POST   | `/api/income`                                                                                   | JWT  | `{ "categoryId", "amount", "description", "date"? }` |
| GET    | `/api/income/{id}`                                                                              | JWT  | |
| PUT    | `/api/income/{id}`                                                                              | JWT  | |
| DELETE | `/api/income/{id}`                                                                              | JWT  | |
| GET    | `/api/income?categoryId=&startDate=&endDate=&page=&size=&sortBy=&direction=`                    | JWT  | Same filtering pattern as expenses |

### Budgets
| Method | Endpoint                        | Auth | Body / Params |
|--------|----------------------------------|------|----------------|
| POST   | `/api/budget`                   | JWT  | `{ "categoryId", "monthlyLimit", "month"? }` — `month` defaults to the current month, format `yyyy-MM` |
| GET    | `/api/budget?month=`             | JWT  | Lists budgets for the given (or current) month with `spentSoFar`, `remaining`, `percentUsed`, `exceeded` |

### Dashboard & Reports
| Method | Endpoint                      | Auth | Notes |
|--------|--------------------------------|------|-------|
| GET    | `/api/dashboard`              | JWT  | Current-month totals, net balance, expense-by-category breakdown, and budget alerts (`WARNING` at ≥80%, `EXCEEDED` at ≥100%) |
| GET    | `/api/reports/monthly?month=` | JWT  | Full month income/expense totals + category breakdowns; `month` defaults to current, format `yyyy-MM` |

### Export
| Method | Endpoint                                            | Auth | Notes |
|--------|-------------------------------------------------------|------|-------|
| GET    | `/api/export/expenses?startDate=&endDate=`           | JWT  | Downloads a CSV of expenses in the given range |
| GET    | `/api/export/income?startDate=&endDate=`             | JWT  | Downloads a CSV of income in the given range |

## Error Handling

`GlobalExceptionHandler` returns a consistent JSON shape for all errors:

```json
{
  "timestamp": "2026-07-18T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Expense not found with id: 42",
  "path": "/api/expense/42"
}
```

Covered cases: 404 (`ResourceNotFoundException`), 409 (`DuplicateResourceException`, e.g. a duplicate budget for a category/month; DB integrity violations), 400 (bean validation failures, with a `validationErrors` field/message map), 401 (bad credentials), 403 (access denied), 500 (fallback).

## Validation

All request DTOs use `jakarta.validation` annotations (`@NotBlank`, `@Email`, `@Size`, `@NotNull`, `@DecimalMin`, `@Pattern`), enforced via `@Valid` on controller methods — e.g. expense/income amounts must be `> 0`, budget `month` must match `yyyy-MM`.

## Budget Alerts

Every expense category can have one budget per month. The dashboard computes `spent / monthlyLimit` per budgeted category for the current month and surfaces an alert once usage crosses **80%** (`WARNING`) or **100%** (`EXCEEDED`). The same calculation is available per-budget via `GET /api/budget`.

## Data Isolation

All expense/income/budget records are scoped to the authenticated user — lookups by id first check ownership, otherwise a 404 is returned (never leaking the existence of another user's record). Categories are either global (shared) or private to their creator.

## Sample Flow

1. `POST /api/auth/register` → copy `token`.
2. Set `Authorization: Bearer <token>` for everything below.
3. `GET /api/categories` → note a `categoryId` for "Food" (EXPENSE) and "Salary" (INCOME).
4. `POST /api/income` with `{ "categoryId": <salaryId>, "amount": 5000, "date": "2026-07-01" }`.
5. `POST /api/expense` with `{ "categoryId": <foodId>, "amount": 120.50, "date": "2026-07-05" }`.
6. `POST /api/budget` with `{ "categoryId": <foodId>, "monthlyLimit": 400 }`.
7. `GET /api/dashboard` → see totals and any budget alerts.
8. `GET /api/reports/monthly?month=2026-07` → full monthly breakdown.
9. `GET /api/export/expenses?startDate=2026-07-01&endDate=2026-07-31` → downloads CSV.

## Possible Extensions

- Add `@PreAuthorize("hasRole('ADMIN')")` on top of the existing `ROLE_USER`/`ROLE_ADMIN` authorities for admin-only endpoints (e.g. managing global categories) — `@EnableMethodSecurity` is already enabled.
- Add recurring transactions (subscriptions) and email/push notifications for budget alerts (a scheduled job could run `DashboardService`-style checks daily).
- Normalize amounts to a fixed currency or add multi-currency support.
