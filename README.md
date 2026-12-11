# Wiremit Transfer API

A small backend service for creating and tracking USD transfers to a customer's saved recipients. This repository implements the Wiremit Graduate Trainee Engineering take-home practical.

## Technology and focus

- Java 21 and Spring Boot 4.2.0
- Spring MVC, Spring Data JPA, and Hibernate
- PostgreSQL
- Springdoc OpenAPI for interactive endpoint documentation

The implementation focuses on backend and database work: validating a transfer, calculating its fee, and persisting the transaction.

## Code layout

The Java code uses a small MVC-style structure with a service and repository layer:

- `controller`: receives HTTP requests and returns HTTP responses. Each controller has a base `@RequestMapping`; method annotations add the endpoint under that base path.
- `service`: applies transfer rules; `service/impl` connects those rules to repositories.
- `repository`: Spring Data interfaces that read and write PostgreSQL rows.
- `entity`: JPA classes that map to the database tables.
- `dto/request` and `dto/response`: the JSON shapes accepted and returned by the API.
- `enums`: the named transfer states stored in the database.
- `exception`: turns expected errors into consistent HTTP status codes and JSON messages.

This is a REST API, so its response DTOs are the API-facing view; it does not render HTML pages.

## API

| Method | Path | Behavior |
| --- | --- | --- |
| `GET` | `/health` | Checks that the database is reachable; returns `503` if it is unavailable. |
| `POST` | `/transfers` | Validates and creates a pending transfer. |
| `GET` | `/transfers/{transferId}` | Returns a transfer or `404`. |
| `PATCH` | `/transfers/{transferId}/cancel` | Cancels a pending transfer; returns `409` for other statuses. |
| `GET` | `/customers/{customerId}/transfers` | Lists transfers newest first, optionally filtered by `?status=PENDING`. |

Invalid transfer input returns `400` with a message describing the problem. A transfer can only be created for a recipient owned by the supplied customer.

Swagger UI is available at `http://localhost:8080/swagger-ui/index.html`; the OpenAPI document is at `http://localhost:8080/v3/api-docs`.

## Database

The database contains:

- `customers`: transfer senders, with unique email addresses.
- `recipients`: saved destinations belonging to a customer.
- `transfers`: customer, recipient, amount, fee, total, status, and timestamps.

`schema.sql` defines the tables, relationships, and constraints. Transfer amounts are USD 10.00 through USD 1,000.00; `total` must equal `amount + fee`; statuses are limited to `PENDING`, `PAID`, `FAILED`, or `CANCELLED`. `data.sql` provides repeatable synthetic sample data: 3 customers, 4 recipients, and 10 transfers. Fixed IDs and conflict handling prevent duplicate rows on repeated starts.

`queries.sql` contains the three reports requested by the brief. The monthly totals report includes every transfer created during the current month because the brief does not specify a status filter.

Spring executes `schema.sql` and `data.sql` at startup. Hibernate validates that the Java mappings match those tables rather than silently changing the schema.

## Configuration

The application reads `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` from the process environment. For local development, Spring Boot also imports a repository-root `.env` file when present. `.env` is ignored by Git; `.env.example` contains placeholder values for local setup and CI configuration.

Example settings:

```properties
DB_URL=jdbc:postgresql://localhost:5432/wiremit_transfers
DB_USERNAME=wiremit_app
DB_PASSWORD=replace-with-a-local-password
POSTGRES_DB=wiremit_transfers
DB_HOST_PORT=5434
```

For a direct local run, the PostgreSQL server and `wiremit_transfers` database must exist before the application starts.

## Running locally

Requirements: JDK 21 and PostgreSQL.

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

The fee and controller tests do not require PostgreSQL and can run independently:

```powershell
.\mvnw.cmd "-Dtest=TransferFeeCalculatorTest,TransferControllerTest" test
```

`queries.sql` can be run from a SQL client connected to `wiremit_transfers` to inspect the sample reports.

## Docker Compose

Docker Compose starts an isolated PostgreSQL container and the API. The database is exposed on host port `5434` by default, avoiding a conflict with a local PostgreSQL service on port `5432`.

```powershell
docker compose up --build
```

The API is available on port `8080`. Compose waits for PostgreSQL to pass its health check before starting the API. Spring then creates the tables and sample rows. The named database volume preserves records between starts.

## Debug logging

The controllers log request handling at `DEBUG`, successful transfer creation and cancellation at `INFO`, and rejected operations at `WARN`. No amount or recipient contact details are written to these logs. To enable the request-level debug entries in PowerShell, set the logger level before starting the app:

```powershell
$env:LOGGING_LEVEL_COM_WIREMIT_TRANSFER = 'DEBUG'
.\mvnw.cmd spring-boot:run
```

## Continuous integration

GitHub Actions runs the Maven tests and a Docker Compose smoke check on every push and pull request. The smoke check builds and starts the API with PostgreSQL, then checks the database-backed `/health` endpoint.

## Assumptions

- Transfers and fees are denominated in USD, as specified in the brief.
- The monthly amount and fee report includes all statuses because no status filter is specified.
- Sample records are synthetic and must not be replaced with real customer data.

## Further work

Given more time, add deeper persistence-level tests for transfer ownership and cancellation, then demonstrate the service from a clean environment with the three reporting queries.
