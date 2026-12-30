# Fraud Rule Engine

A Java 18 REST service that evaluates categorized transaction events, persists events and matching fraud alerts, and exposes a filterable alert API. It uses Spring Boot, PostgreSQL, Flyway migrations, Bean Validation, and HTTP Basic authentication.

## Requirements

- Docker Engine with Docker Compose
- Java 18 and Maven 3.9+ only when running outside Docker

Java 18 is required for this submission, but it is a non-LTS release and is no longer supported upstream. For operational production use, move to a supported LTS release once the assignment's version constraint permits it.

## Run

Start the API and PostgreSQL:

```bash
docker compose up --build
```

The API listens on `http://localhost:8080`. Local Compose credentials are `fraud-api` / `local-api-password`. Set `API_USERNAME`, `API_PASSWORD`, and `DB_PASSWORD` before starting to override them. Do not use the local defaults outside development. Deploy behind TLS and source credentials from a secret manager.

To run outside Docker, configure a PostgreSQL datasource through `SPRING_DATASOURCE_*`, set `API_USERNAME` and `API_PASSWORD`, then run:

```bash
mvn spring-boot:run
```

## API

Swagger UI is available at `http://localhost:8080/swagger-ui/index.html`, with the OpenAPI
document at `/v3/api-docs`. The documentation is public; use **Authorize** with the API
credentials to try protected endpoints. Restrict documentation access in deployments if needed.

All API routes require HTTP Basic authentication. `GET /actuator/health` is public.

Submit an event with `POST /api/v1/transactions/analyze`:

```bash
curl -u fraud-api:local-api-password http://localhost:8080/api/v1/transactions/analyze \
  -H 'Content-Type: application/json' \
  -d '{
    "externalTransactionId": "txn-10001",
    "customerId": "customer-42",
    "accountId": "account-9",
    "amount": 12500.00,
    "currency": "ZAR",
    "category": "TRANSFER",
    "occurredAt": "2026-12-14T12:00:00Z"
  }'
```

The response is `201 Created` with the stored transaction ID, a `flagged` result, and any alerts created. Reusing an external transaction ID returns `409 Conflict`. Invalid event fields return `400 Bad Request` with field-level details.

Retrieve alerts with `GET /api/v1/alerts`. Optional filters are `customerId`, `severity` (`MEDIUM` or `HIGH`), and `ruleCode`. Pagination uses `page`, `size`, and `sort`. Retrieve one alert with `GET /api/v1/alerts/{alertId}`; missing IDs return `404`.

## Rules

- `HIGH_AMOUNT`: high severity when an event in `FRAUD_HIGH_AMOUNT_CURRENCY` (default `ZAR`) exceeds `FRAUD_HIGH_AMOUNT_THRESHOLD` (default `10000.00`). Events in other currencies are not compared to this threshold.
- `ACCOUNT_VELOCITY`: medium severity when the account has at least `FRAUD_VELOCITY_MAX_TRANSACTIONS` prior transactions in the trailing `FRAUD_VELOCITY_WINDOW` before this event (defaults: 5 and `PT10M`).

Thresholds are configurable through environment variables. Transaction persistence and alert creation share one database transaction. A database unique constraint protects external transaction IDs and prevents duplicate rule alerts for one transaction.

## Test

Run the unit tests with Java 18 and Maven:

```bash
mvn test
```

The rule tests cover independent matches and threshold boundaries. The application defaults to in-memory H2 if no datasource is configured; Flyway initializes the schema.

## Delivery estimate

Estimated delivery for a polished, reviewed submission: **28 December 2026** (two weeks from the proposed start date). The implementation, Docker setup, tests, and documentation are assembled in this workspace. Publishing to GitHub requires repository access that is not available in this environment.