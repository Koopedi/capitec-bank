# Secure Statement Delivery

Standalone Java 18 API for storing customer statement PDFs and issuing signed, time-limited bearer download links. Metadata is stored in PostgreSQL; PDF bytes are stored under a mounted private volume using generated UUID filenames. Spring Boot, Flyway, Bean Validation, and stateless HTTP Basic protect management endpoints.

## Run

From this directory:

```bash
docker compose up --build
```

Docker builds and runs the service with Java 21; compilation still targets Java 18.

API base URL: `http://localhost:8082`. Local credentials are `statement-api` / `local-api-password`. Set `API_USERNAME`, `API_PASSWORD`, `DB_PASSWORD`, and `STATEMENT_SIGNING_SECRET` for deployment. The signing secret must contain at least 32 bytes. Keep files on private persistent storage, terminate TLS at the edge, and use a secret manager for credentials and signing keys.

## API

Swagger UI is available at `http://localhost:8082/swagger-ui/index.html`, with the OpenAPI
document at `/v3/api-docs`. The documentation is public; use **Authorize** with the API
credentials to try protected endpoints. Restrict documentation access in deployments if needed.

Upload a PDF with `POST /api/v1/statements` as `multipart/form-data` fields `customerId`, `accountId`, `period` (`YYYY-MM`), and `file`. Uploads are limited to 10 MiB and checked for the PDF header. Original filenames are sanitized; files are stored under generated names.

List metadata with `GET /api/v1/statements?customerId=customer-44`. Create a link with authenticated `POST /api/v1/statements/{id}/links` and JSON body `{"expiresInSeconds":300}`. Link lifetimes are capped at one hour. The resulting `downloadUrl` is a relative URL and can be fetched without Basic authentication; its HMAC-SHA256 token is the bearer credential. Invalid links return `403`, expired links `410`, and missing statements `404`.

The sample uses a shared API credential. A production customer-facing deployment should replace it with per-customer identity and authorization, while keeping the signed link scoped to the authorized statement. Do not log full download URLs or tokens.

## Test

With Java 18 and Maven 3.9+, run:

```bash
mvn test
```

Tests cover PDF upload/download, filename sanitization, authentication, rejection of non-PDF input, token integrity, and expiry. H2 and Flyway are used for tests; Compose uses PostgreSQL.