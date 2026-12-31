# ADR-002: Configuration and environments

| | |
|---|---|
| Status | Accepted |
| Date | 2026-12-31 |
| Scope | Configuration of the application and the infrastructure |

## Context

The application runs in three environments: dev, test, and prod.
Each environment needs different addresses and credentials.
Quarkus profiles select the configuration: `%dev`, `%test`, and `%prod`.

Two facts constrain the choices:

- Some properties are build time properties. Quarkus bakes them into the package.
  Examples: `quarkus.datasource.db-kind`, and all `quarkus.s3.*` properties.
- Other properties are runtime properties. The application reads them at start.
  Examples: the datasource URL, username, and password.

## Decision

The profile map is:

| Profile | Source of services | Configuration source |
|---|---|---|
| `%dev` | `infra/docker-compose.yml` on localhost | `%dev` section of `application.yml` |
| `%test` | Dev Services and Testcontainers, ephemeral | `%test` section of `application.yml`, and test resources |
| `%prod` | External services | Environment variables only |

### Rules

1. Commit no production secrets. Local development credentials live in `application.yml` and `infra/docker-compose.yml`. They are valid on localhost only.
2. Prod receives addresses and credentials through environment variables. See the table below.
3. For local overrides, use the file `config/application.properties`. This file is gitignored. Do not commit it.
4. Keep build time properties in the default section of `application.yml`. A packaged build then contains the correct values.
5. Pin every infrastructure image version. See ADR-003.

### Prod environment variables

| Variable | Purpose |
|---|---|
| `QUARKUS_DATASOURCE_JDBC_URL`, `QUARKUS_DATASOURCE_USERNAME`, `QUARKUS_DATASOURCE_PASSWORD` | Database |
| `QUARKUS_REDIS_HOSTS` | Redis |
| `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`, `AWS_REGION` | File storage. The S3 credential chain reads these |
| `QUARKUS_OIDC_AUTH_SERVER_URL`, `QUARKUS_OIDC_CLIENT_ID` | Sign-in |
| `APP_RABBITMQ_HOST`, `APP_RABBITMQ_PORT` | RabbitMQ readiness check |
| `APP_STORAGE_BUCKET` | Storage bucket name |

Note: messaging channels do not exist yet. Features add their channel configuration later, through environment variables.

## Consequences

- A developer starts the stack with one command and starts the application with one command.
- Tests run without the compose stack. Ephemeral services start and stop automatically.
- Build time properties need the target environment visible at build time. Build a prod package with the prod configuration present.
- Local overrides never reach git.

## Status note

Accepted. The `config/` directory exists with an example file.
