## Features
- REST batch import endpoint with per-record validation and granular status reporting.
- Duplicate protection via database unique constraint and application-level checks.
- Per-deal transactional boundaries ensure previously stored rows remain even if later ones fail.
- Centralized error handling plus structured logging for observability.
- PostgreSQL runtime with Docker Compose, H2-backed tests, Jacoco coverage, and Makefile automation.

## Local Development
```bash
# build + run unit tests
./mvnw clean verify

# run the application against a local Postgres (defaults are in application.yml)
./mvnw spring-boot:run
```
Application listens on `http://localhost:8080` by default. Configure DB credentials through the `DB_*` environment variables defined in `src/main/resources/application.yml`.

```
```
## Docker & Makefile
A production-like stack is defined in `docker-compose.yml`:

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
