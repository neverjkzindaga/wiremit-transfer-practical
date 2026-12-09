# Wiremit Transfer API

A small REST API for creating and tracking transfers to a customer's saved recipients. This is the Wiremit Graduate Trainee take-home practical.

## Project choices

- **Java 21** with **Spring Boot 4.2.0**.
- **Spring MVC** for HTTP endpoints.
- **Springdoc OpenAPI 3.2.1** for an interactive Swagger UI.
- **PostgreSQL** for customers, recipients, and transfers.
- **Focus:** backend API, database design, and the local run setup.

The app currently contains the project skeleton and a startup test. Database tables, transfer rules, and endpoints will be added in the next phases.

The intended request path is simple: an HTTP controller receives a request, a service applies the transfer rules, and a database layer reads or writes records. The fee calculation will be kept separate so it can be tested directly.

## Run the current project

You need JDK 21. The Maven wrapper downloads and runs the project's Maven version, so a separate Maven install is not required.

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Once endpoints are implemented, open Swagger UI at `http://localhost:8080/swagger-ui/index.html`. It provides a page for trying the API requests. The generated OpenAPI document is at `http://localhost:8080/v3/api-docs`.
