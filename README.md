# Document-workflow-management-system

Backend system for managing document ingestion, metadata tagging, approval pipelines, and lifecycle workflows - built with Java and Spring Boot. Features versioned REST APIs, a pluggable validation engine, role-based approval chains, and full audit logging.

## Tech Stack
- Java 17
- Spring Boot 3
- Spring Data JPA
- PostgreSQL
- Spring Validation
- OpenAPI (Swagger)

## Run Locally
1. Start PostgreSQL (or use Docker compose)
2. Configure profile in `src/main/resources/application-*.yml`
3. Run app:
   - `mvn spring-boot:run`

## Docker
- Build and run with compose:
  - `docker compose up --build`

## API Docs
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

## Implemented Endpoints
- `POST /api/v1/documents` (multipart upload + optional tags)
- `GET /api/v1/documents/{id}`
- `PATCH /api/v1/documents/{id}/metadata`
- `GET /api/v1/documents?status=&page=&size=`
- `DELETE /api/v1/documents/{id}` (soft delete)
- `POST /api/v1/documents/{id}/submit`
- `POST /api/v1/documents/{id}/approve`
- `POST /api/v1/documents/{id}/reject`

## Profiles
- `dev` (localhost Postgres)
- `staging` (compose service DNS)
- `prod` (env vars)

## Health and Monitoring
- `GET /actuator/health`
- `GET /actuator/metrics`

## Next Execution Steps
- Add JWT auth (`REVIEWER`, `APPROVER`, `ADMIN`)
- Add retention policy and PII scanning hooks
- Add Testcontainers-backed repository and API tests
- Add Kafka implementation of workflow events (optional scale path)
