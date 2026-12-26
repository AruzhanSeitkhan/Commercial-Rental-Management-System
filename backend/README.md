# Backend - Commercial Rental Management System

Backend part of our diploma project. It is built with Java 21, Spring Boot, PostgreSQL, and Liquibase.

## What is needed to run

- Java 21
- PostgreSQL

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
