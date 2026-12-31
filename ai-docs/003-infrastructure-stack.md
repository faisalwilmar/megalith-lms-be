# ADR-003: Infrastructure stack and pinned versions

| | |
|---|---|
| Status | Accepted |
| Date | 2026-12-31 |
| Scope | Infrastructure services for local development and the target operation model |

## Context

The PRD gives the target technology stack (file 03, section 1).
The infrastructure phases wired each service into `infra/docker-compose.yml` and into the application.
Every image uses an exact pinned tag. A floating `latest` tag makes builds and data migrations not reproducible.

## Decision

| Component | Pinned version | Pin date | Purpose |
|---|---|---|---|
| Quarkus | 4.0.2.1 | 2026-12-16 | Application platform. CVE fix release |
| Java | 25 | 2026-01 | Quarkus 4 recommends Java 25 |
| Maven | 3.9.16 | - | Build tool. Wrapper included |
| PostgreSQL | 19.0 | 2026-11-19 | Database |
| Redis | 8.12.2 | 2026-12-08 | Cache and sessions. Security release |
| RustFS | 1.1.0 | 2026-12-18 | File storage. Replaces MinIO |
| Keycloak | 26.8.4 | 2026-12-21 | Sign-in. OIDC |
| RabbitMQ | 4.4.2-management | 2026-12-14 | Asynchronous work |

### Deviation from the PRD

MinIO stopped publishing its community images in 2025.
RustFS replaces MinIO as the file storage. RustFS speaks the same S3 API.
The applications do not change. The PRD (file 03) records this change in version 1.2.

### Storage

All service data lives in bind mounts under `infra/data/`. The folder is gitignored.
Bind mounts give simple filesystem backups (NFR-09) and a direct path to the bare metal server.

### Host ports

| Service | Host port | Container port |
|---|---|---|
| PostgreSQL | 5433 | 5432 |
| Redis | 6379 | 6379 |
| RustFS | 9000 (API), 9001 (console) | 9000, 9001 |
| Keycloak | 8180 | 8080 |
| RabbitMQ | 5672 (AMQP), 15672 (management) | 5672, 15672 |

## Rules

1. Bump a pinned version only after reading the release notes.
2. Note the new pin date in `infra/docker-compose.yml`.
3. Record the change in this ADR.

## Status note

Accepted. All versions verified healthy on 2026-12-31 (Phases 1 to 6 of the infrastructure plan).
