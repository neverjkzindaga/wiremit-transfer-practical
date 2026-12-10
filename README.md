# Wiremit Transfer API

A small backend service for creating and tracking USD transfers to a customer's saved recipients. This repository is the implementation of the Wiremit Graduate Trainee Engineering take-home practical.

## Technology

- Java 21 and Spring Boot 4.2.0
- Spring MVC and Spring Data JPA
- PostgreSQL
- Springdoc OpenAPI for interactive API documentation

The implementation focuses on the backend and database because the core of this practical is validating a transfer, calculating its fee, and persisting the resulting transaction clearly.

## Current status

The initial database foundation is implemented:

- JPA entities map customers, recipients, and transfers.
- `schema.sql` defines the PostgreSQL tables, relationships, and constraints.
- `data.sql` provides repeatable sample records: 3 customers, 4 recipients, and 10 transfers.
- `queries.sql` contains the three reporting queries requested in the brief.
- Hibernate validates the entity mappings against the SQL schema at startup.

The fee calculation and transfer endpoints are the next implementation phase. Swagger UI is configured and will list the endpoints as their controllers are added.

## Database

The database contains:

- `customers`: transfer senders, with unique email addresses.
- `recipients`: saved destinations belonging to a customer.
- `transfers`: customer, recipient, amount, fee, total, status, and timestamps.

The schema restricts transfer amounts to USD 10–1,000, checks that `total` equals `amount + fee`, and limits statuses to `PENDING`, `PAID`, `FAILED`, or `CANCELLED`. Sample rows use fixed IDs, so the initialization script can run again without duplicating them.

The monthly report includes every transfer created during the current month because the brief does not specify a status filter.

## Configuration

The application reads `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` from the environment. For local development, Spring Boot also imports a repository-root `.env` file when present. `.env` is ignored by Git; `.env.example` is the credential-free configuration template required for the practical.

Example values:

```properties
DB_URL=jdbc:postgresql://localhost:5432/wiremit_transfers
DB_USERNAME=wiremit_app
DB_PASSWORD=replace-with-a-local-password
```

The PostgreSQL server and `wiremit_transfers` database must exist before the application starts. At startup, Spring executes `schema.sql` and `data.sql`; Hibernate then checks that the Java mappings match the resulting tables. The scripts are idempotent for repeated local starts.

## Running locally

Requirements: JDK 21 and PostgreSQL.

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Swagger UI is available at `http://localhost:8080/swagger-ui/index.html`. The OpenAPI document is at `http://localhost:8080/v3/api-docs`.

`queries.sql` can be run from a SQL client connected to `wiremit_transfers` to inspect the sample reports.

## Assumptions

- Transfers and fees are denominated in USD, as specified in the brief.
- The monthly amount and fee report includes all statuses because no status filter is specified.
- Sample records are synthetic and must not be replaced with real customer data.

## Remaining practical work

Implement and test the fee calculation, add the requested transfer and health endpoints, then add the Docker and CI setup. The service should be started from a clean environment and the reporting queries demonstrated during the final presentation.
