# Backend - Commercial Rental Management System

Backend part of our diploma project. It is built with Java 21, Spring Boot, PostgreSQL, and Liquibase.

## What is needed to run

- Java 21
- PostgreSQL

## How to run

1. Create an empty database in PostgreSQL called `rental_db`.
2. Check database settings in `src/main/resources/application.yml`.
   By default it uses user `postgres` and password `postgres`.
   If your password is different, copy `application-local.yml.example` to `application-local.yml`, write your password there, and run with profile `local`.
3. Open the `backend` folder in IntelliJ IDEA and run `DiplomaBackendApplication` (or run `.\mvnw.cmd spring-boot:run` in terminal).

When the app starts, Liquibase creates all database tables automatically and loads demo users and sample data.

The server runs on `http://localhost:8080`.
Swagger UI for testing requests: `http://localhost:8080/swagger-ui.html`.

## Demo accounts

Password for all demo accounts is `Password123!`.

- Property Owner: `owner@rental.kz`
- Rental Manager: `manager@rental.kz`
- Accountant: `accountant@rental.kz`

## API endpoints (done so far)

- Auth: `/api/auth/login`, `/api/auth/logout`, `/api/auth/me`
- Users (Owner only): `/api/users`
- Properties: `/api/properties`
- Premises and unavailable periods: `/api/premises`, `/api/premises/{id}/unavailable-periods`
- Tenants: `/api/tenants`

For protected endpoints, send the JWT token in the header: `Authorization: Bearer <token>`.
CORS is enabled for `http://localhost:3000` and `http://localhost:5173`.

## Tests

To run tests (uses H2 in-memory database):

```bash
.\mvnw.cmd test
```
