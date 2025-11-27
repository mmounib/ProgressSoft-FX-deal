# Clustered Data Warehouse

FX deal ingestion microservice built with Spring Boot. It exposes a single REST endpoint that accepts batches of deals, validates every record, stores valid ones in PostgreSQL, and reports duplicates or failures without rolling back successful inserts.

## Features
- REST batch import endpoint with per-record validation and granular status reporting.
- Duplicate protection via database unique constraint and application-level checks.
- Per-deal transactional boundaries ensure previously stored rows remain even if later ones fail.
- Centralized error handling plus structured logging for observability.
- PostgreSQL runtime with Docker Compose, H2-backed tests, Jacoco coverage, and Makefile automation.

## Prerequisites
- JDK 17+
- Docker & Docker Compose (only for containerized workflow)
- Maven Wrapper (`./mvnw`) handles builds without a global Maven installation

## Local Development
```bash
# build + run unit tests
./mvnw clean verify

# run the application against a local Postgres (defaults are in application.yml)
./mvnw spring-boot:run
```
Application listens on `http://localhost:8080` by default. Configure DB credentials through the `DB_*` environment variables defined in `src/main/resources/application.yml`.

### Sample Request
Use the provided `sample-data/deals.json` file:
```bash
curl -X POST http://localhost:8080/api/deals/import \
  -H 'Content-Type: application/json' \
  --data @sample-data/deals.json
```
Example response:
```json
{
  "total": 3,
  "accepted": 3,
  "duplicates": 0,
  "failed": 0,
  "results": [
    {"dealUniqueId":"FX-2024-0001","status":"ACCEPTED"},
    {"dealUniqueId":"FX-2024-0002","status":"ACCEPTED"},
    {"dealUniqueId":"FX-2024-0003","status":"ACCEPTED"}
  ]
}
```

## Docker & Makefile
A production-like stack is defined in `docker-compose.yml`:
```bash
# build the jar, build the container, and start Postgres + the app
make docker-up

# tail logs
docker compose logs -f app

# stop and remove containers + volumes
make docker-down
```
The Docker image is built via the multi-stage `Dockerfile` and uses environment variables (see `docker-compose.yml`).

## Testing & Coverage
```bash
make test        # runs ./mvnw test with Jacoco agent
make coverage    # generates target/site/jacoco/index.html
```
Tests cover service logic, the REST controller contract (MockMvc), and repository uniqueness guarantees.

## Project Layout
```
src/main/java/com/progressoft/fxdeal
├─ ClusteredDataWarehouseApplication.java
├─ common/…            # API error envelope + advice
└─ deal/…              # entity, repository, DTOs, service, controller
src/test/java/com/progressoft/fxdeal/deal
├─ DealImportServiceTest.java
├─ DealImportControllerTest.java
└─ DealRepositoryTest.java
```
See `docs/architecture.md` for a deeper dive into the design decisions and processing pipeline.
