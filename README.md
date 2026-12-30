# Capitec Backend Projects

This workspace contains three independent Java 18 backend applications. Each application has its own Maven build, Dockerfile, Compose configuration, tests, and run instructions.

Open [Capitec.code-workspace](Capitec.code-workspace) to load all three Maven projects as separate VS Code roots.

- [Fraud Rule Engine](fraud-rule-engine/README.md)
- [Transaction Aggregation API](transaction-aggregation-api/README.md)
- [Secure Statement Delivery](secure-statement-delivery/README.md)

Run an application from its directory with `docker compose up --build`. Each Compose project uses a separate service name and database volume. See that application's README for its API, credentials, configuration, and tests.