# Commercial Property Rental Management System — Backend

Backend REST API for the **Commercial Property Rental Management System** built with **Java 21**, **Spring Boot 3.4.5**, **PostgreSQL**, **Liquibase**, **Spring Security (JWT)**, and **Swagger/OpenAPI**.

> No external 1C or bank connection is required to run or test the application (`NFR05`).

---

## Tech Stack

- **Language & Framework:** Java 21, Spring Boot 3.4.5 (Spring Web, Spring Data JPA, Spring Security, Validation)
- **Database & Migrations:** PostgreSQL 15+, Liquibase (12 tables + PostgreSQL `EXCLUDE USING gist` overlap constraint)
- **Auth:** JWT (`jjwt`) + `BCrypt` password hashing + logout token revocation (`revoked_tokens`)
- **API Docs:** SpringDoc OpenAPI / Swagger UI
- **Testing:** JUnit 5, Spring MockMvc, H2 (in-memory PostgreSQL mode)

---

## Quick Start

### 1. Prerequisites
- **JDK 21**
- **PostgreSQL 15+** (running on `localhost:5432`)

### 2. Create Database
Create an empty PostgreSQL database named `rental_db`:

```sql
CREATE DATABASE rental_db;
```

### 3. Configure Local Credentials (if needed)
By default, `application.yml` connects with `username: postgres` and `password: postgres` (or environment variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`).

If your local PostgreSQL password is different:
1. Copy `src/main/resources/application-local.yml.example` → `src/main/resources/application-local.yml` *(git-ignored, never committed per `NFR01`)*.
2. Fill in your local PostgreSQL password.
3. Run the app with active profile `local`.

### 4. Run the Application

**Option A — Terminal (Maven Wrapper):**
```powershell
# Default profile (password = postgres)
.\mvnw.cmd spring-boot:run

# Or with local profile
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

**Option B — IntelliJ IDEA:**
Open the `backend/` folder, set Active profile `local` (if using `application-local.yml`), and run `DiplomaBackendApplication`.

On startup:
- Liquibase automatically creates all **12 tables** and the PostgreSQL `daterange` overlap constraint.
- `DemoDataSeeder` loads demo accounts, 2 sample properties, 3 premises, and 2 tenants if the database is empty.

---

## Swagger UI & Frontend Integration

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs
- **CORS:** enabled by default for `http://localhost:3000` and `http://localhost:5173` (configurable via `CORS_ALLOWED_ORIGINS`).
- **Auth Header:** pass `Authorization: Bearer <token>` for all protected endpoints.

### Demo Accounts
Password for all demo accounts: **`Password123!`**

| Role | Email | Permissions |
|---|---|---|
| `PROPERTY_OWNER` | `owner@rental.kz` | Manage users & roles, manage properties & premises, view records |
| `RENTAL_MANAGER` | `manager@rental.kz` | Manage premises, unavailable periods & tenants, search available spaces |
| `ACCOUNTANT` | `accountant@rental.kz` | View properties/premises/tenants *(charges & verified payments in Sprint 2)* |

---

## Implemented Endpoints (Current ~30% Milestone)

- **Auth (`FR01`):** `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me`
- **Users (`FR01`, Owner only):** `GET /api/users`, `GET /api/users/{id}`, `POST /api/users`, `PATCH /api/users/{id}/role`, `PATCH /api/users/{id}/status`
- **Properties (`FR02`, `FR04`):** `GET /api/properties` (`search`, `location`, `propertyType`), `GET /api/properties/{id}`, `POST /api/properties`, `PUT /api/properties/{id}`
- **Premises & Unavailability (`FR02`, `FR04`):**
  - `GET /api/premises` (`propertyId`, `premiseType`, `code`, `availableFrom`, `availableTo`, `statusDate`)
  - `GET /api/premises/{id}`, `POST /api/premises`, `PUT /api/premises/{id}`
  - `GET / POST / DELETE /api/premises/{id}/unavailable-periods`
- **Tenants (`FR03`, `FR04`):** `GET /api/tenants` (`search`), `GET /api/tenants/{id}`, `POST /api/tenants`, `PUT /api/tenants/{id}`

---

## Running Tests

Tests run on an isolated in-memory H2 database (no PostgreSQL setup required):

```powershell
.\mvnw.cmd test
```
