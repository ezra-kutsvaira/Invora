# Invora

Invora is a Spring Boot backend for managing organizations, customers, products, invoices, and payments.

## Technology

- Java 21
- Spring Boot 4.1
- Spring MVC, Spring Security, Spring Data JPA
- PostgreSQL and Liquibase
- Maven

## Implemented

- Organization-scoped customer, product, currency, company-profile, invoice, invoice-item, payment, membership, and audit-log APIs.
- Invoice totals and payment balance recalculation.
- JWT access tokens, refresh-token rotation, logout, password hashing, account registration, email verification, and password reset/change flows.
- Organization membership role checks for organization-scoped API routes. Organization creation creates an owner membership for the authenticated user.
- Central API exception handling and PostgreSQL schema migrations.
- Docker Compose configuration for PostgreSQL and the application.
- OpenAPI and Swagger UI dependency; endpoints are available at `/v3/api-docs` and `/swagger-ui/index.html`.

Audit writes are currently wired for invoice and payment actions. Expand this to the other business services before relying on the audit log as a complete activity history.

## Still planned

- Tax-rate management and receipts.
- Dashboard and reporting endpoints.
- Invoice PDF generation and invoice email delivery.
- ZIMRA fiscalisation.
- Automated authentication and tenant-authorization integration coverage.

## Local setup

Requirements: JDK 21, PostgreSQL 17, Maven Wrapper, and OpenSSL.

1. Generate local JWT keys as described in [`keys/README.md`](keys/README.md).
2. Copy `.env.example` to `.env` and set a strong `POSTGRES_PASSWORD`. Add SMTP settings if you want registration and password-recovery email delivery to work.
3. Start the app and database:

   ```sh
   docker compose up --build
   ```

The API listens on `http://localhost:8080`. Liquibase applies the database migrations at startup. The default mail host is `localhost`; configure `MAIL_HOST`, credentials, and STARTTLS for a real SMTP service.

To run outside Docker, configure the `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, JWT key locations, and mail settings from `src/main/resources/application.yaml`, then run:

```sh
./mvnw spring-boot:run
```

## Authentication endpoints

- `POST /api/auth/register`
- `POST /api/auth/verify-email`
- `POST /api/auth/resend-verification`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `POST /api/auth/forgot-password`
- `POST /api/auth/reset-password`
- `GET /api/auth/me`
- `POST /api/auth/change-password`

Organization creation requires an authenticated, verified account. Organization-scoped requests require an active membership and sufficient role permissions. Send access tokens using `Authorization: Bearer <token>`.

## Tests

Run the existing test suite with:

```sh
./mvnw test
```

Authentication lifecycle and organization authorization tests still need to be added.
