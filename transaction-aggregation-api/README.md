# Transaction Aggregation API

Standalone Java 18 service that syncs categorized transactions from two deterministic mock sources and serves searchable transactions and per-currency aggregates. It uses Spring Boot, PostgreSQL, Flyway, Bean Validation, and stateless HTTP Basic authentication.

## Run

From this directory, start the API and PostgreSQL:

```bash
docker compose up --build
```

Docker builds and runs the service with Java 21; compilation still targets Java 18.

The API is at `http://localhost:8081`. Local credentials are `aggregation-api` / `local-api-password`. Override `API_USERNAME`, `API_PASSWORD`, and `DB_PASSWORD` for non-local use. Terminate TLS at the deployment edge and load secrets from a secret manager.

## API

Swagger UI is available at `http://localhost:8081/swagger-ui/index.html`, with the OpenAPI
document at `/v3/api-docs`. The documentation is public; use **Authorize** with the API
credentials to try protected endpoints. Restrict documentation access in deployments if needed.

- `POST /api/v1/sync` fetches both mock sources; source IDs make repeat syncs idempotent.
- `GET /api/v1/transactions?customerId=customer-100&category=FOOD&page=0&size=20` returns paginated records.
- `GET /api/v1/aggregations?customerId=customer-100&from=2026-01-01T00:00:00Z&to=2027-01-01T00:00:00Z` groups amounts and counts by category and currency. Different currencies are never summed together.
- `GET /actuator/health` is public; application endpoints require Basic authentication.

The included source adapters are deterministic local mocks, not live bank connections. Add adapters implementing `TransactionSource` to connect real providers. Categories are assigned by the `TransactionCategorizer` and default to `OTHER` when no description rule matches.

## Test

With Java 18 and Maven 3.9+ installed, run:

```bash
mvn test
```

Tests cover mock-source synchronization, repeat-import idempotency, category/currency aggregation, authentication, and invalid date ranges. H2 plus Flyway is used for tests; production Compose uses PostgreSQL.