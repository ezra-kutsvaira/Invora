<div align="center">

# 🧾 Invora

### Modern Open-Source Invoice Management System

Invora helps businesses manage customers, products, invoices, payments, currencies, and company information from one platform.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.9%2B-blue.svg)](https://maven.apache.org/)
[![Status](https://img.shields.io/badge/Status-Active-success.svg)](#-project-status)

</div>

---

## 📖 Overview

Invora is a Java and Spring Boot backend for freelancers, startups, and small to medium-sized businesses. It provides a structured way to create invoices, record payments, manage business records, and calculate outstanding balances.

The project focuses on clean code, reliable financial calculations, maintainable architecture, and support for Zimbabwean business requirements.

## ✨ Features

### Core Business Features

- 👥 Customer creation, updates, search, and duplicate validation
- 📦 Product catalogue, pricing, categories, and stock management
- 🧾 Invoice creation, issuing, cancellation, and status management
- 🧮 Automatic subtotal, discount, tax, total, and balance calculations
- 💳 Payment recording, updates, history, and invoice balance recalculation
- 💱 Multi-currency management with a configurable default currency
- 🏢 Company profile, tax, contact, and banking information
- 📝 Audit records for business activity
- 🛡️ Centralised validation and API exception handling

### Platform Features

- 🔐 JWT authentication and role-based access control
- 📚 Swagger/OpenAPI documentation
- 🐳 Docker-based application and database setup
- 🇿🇼 ZIMRA fiscalisation and tax integration
- 📄 Invoice PDF generation
- ✉️ Invoice delivery by email
- 📊 Business reports and analytics

## 🚦 Project Status

Invora is actively developed. Its core domain model and major business services are implemented, while the API and integration layers are being expanded.

| Area | Status |
| --- | --- |
| Entities, DTOs, repositories, and mappers | ✅ Implemented |
| Customer, product, currency, invoice, payment, and company services | ✅ Implemented |
| Invoice calculations and business rules | ✅ Implemented |
| Global exception handling | ✅ Implemented |
| REST controllers | 🚧 In development |
| JWT security | 🚧 In development |
| Swagger/OpenAPI | 🚧 In development |
| Docker | 🚧 In development |
| ZIMRA integration | 🚧 In development |
| PDF, email, and reports | 🚧 In development |

## 🧰 Technology Stack

| Area | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.1.0 |
| Web | Spring Web MVC |
| Persistence | Spring Data JPA and Hibernate |
| Database | PostgreSQL |
| Mapping | MapStruct 1.6.3 |
| Validation | Jakarta Bean Validation |
| Security | Spring Security and JWT |
| Documentation | Swagger/OpenAPI |
| Containerisation | Docker |
| Build | Maven |

## 🏗️ Architecture

Invora follows a layered architecture:

- **Controllers** handle HTTP requests and responses.
- **Services** contain workflows and business rules.
- **Repositories** manage database access.
- **DTOs** define validated requests and safe responses.
- **Mappers** convert between DTOs and entities.
- **Exceptions** provide consistent API errors.

## 📁 Project Structure

```text
src/main/java/
├── controller/        # REST controllers
├── dto/               # Request and response records
├── entity/            # JPA entities
├── enums/             # Domain status values
├── exception/         # Custom exceptions and error handling
├── mapper/            # MapStruct mappings
├── repository/        # Spring Data repositories
├── service/           # Service contracts
└── service/impl/      # Business logic
```

## 🚀 Getting Started

### Requirements

- JDK 21
- Maven 3.9+
- MySQL 8+
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/ezra-kutsvaira/Invora.git
cd Invora
```

### 2. Create the Database

```sql
CREATE DATABASE invora_db;
```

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
