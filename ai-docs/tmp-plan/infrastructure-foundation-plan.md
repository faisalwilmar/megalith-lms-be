# Plan: Backend Infrastructure Foundation

| Item | Value |
|---|---|
| Status | Approved. Not started |
| Date | 2026-12-31 |
| Scope | Backend infrastructure only. No features |
| Source | PRD files in `ai-docs/PRD/`. Stack selection in file 03, section 1. Increments in file 05 |
| Removal | Delete this folder after Phase 8 passes |

## How to use this plan

1. Execute one phase at a time.
2. After each phase, run the tests and tick the acceptance criteria.
3. Write the result in the execution log at the end of this file.
4. Stop and wait for approval. Do not start the next phase before approval.
5. After Phase 8 passes, delete the `tmp-plan/` folder.

## Decisions

| Decision | Choice |
|---|---|
| Services | Full stack: Redis, RustFS, Keycloak, RabbitMQ. PostgreSQL 19.0 already exists |
| Wiring depth | For each service: compose container, Quarkus extension, config, connectivity test |
| CI | GitHub Actions. Build and test on each push and pull request |
| Codestart code | Keep for now. No cleanup phase |
| Config format | Keep `application.yml` with the `quarkus-config-yaml` extension |
| Image policy | Pin every image tag exactly. Do not use the `latest` tag. Note the pin date |
| Data storage | Bind mounts to dedicated paths under `infra/data/`. The folder is gitignored. Fallback to a named volume only for a service that fails on the Windows mount |
| Host ports | Redis 6379. MinIO API 9000, console 9001. Keycloak 8180. RabbitMQ 5672, management 15672 |
| Keycloak note | The Quarkus app owns port 8080. Keycloak uses host port 8180 |

## Execution order

`Phase 1 → Phase 2 → Phase 3 → Phase 4 → Phase 5 → Phase 6 → Phase 7 → Phase 8`

Reason: the compose stack must exist before any app wiring. The config conventions document the finished wiring. CI comes last, so the pipeline covers the full stack.

Phases 2 to 5 do not depend on each other. You can run them in any order after Phase 1.

---

### Phase 1: Full infrastructure stack in Docker Compose

- **Depends On:** None
- **Task:** Add Redis, MinIO, Keycloak, and RabbitMQ to `infra/docker-compose.yml`, beside PostgreSQL.
  Pin every image to an exact stable tag. Add a healthcheck to each service.
  Set `restart: unless-stopped`. Keycloak maps to host port 8180.
  Store the data of every service in a bind mount under `infra/data/`:

  | Service | Host path (gitignored) | Container path |
  |---|---|---|
  | PostgreSQL | `infra/data/postgres/` | `/var/lib/postgresql/data` (PGDATA subfolder `pgdata`) |
  | Redis | `infra/data/redis/` | `/data` |
  | RustFS | `infra/data/rustfs/` | `/data` |
  | Keycloak | `infra/data/keycloak/` | `/opt/keycloak/data` |
  | RabbitMQ | `infra/data/rabbitmq/` | `/var/lib/rabbitmq` |

  Known risk: PostgreSQL checks file permissions strictly. A bind mount on a Windows
  path can fail `initdb`. If that happens, keep the bind mounts for the other services
  and use a named volume for PostgreSQL only. The production server (Ubuntu) uses native
  file permissions. Bind mounts work there without restriction.
  The old named volume `megalith-postgres-data` is retired in this phase:
  `docker compose down -v` removes it. Flyway re-applies `V1__init.sql` to the fresh folder.
- **Acceptance Criteria:**
  - [x] `docker compose up -d` starts 5 containers. All reach status `healthy`
  - [x] Every image tag is a pinned version, with the pin date in a comment
  - [x] Each service writes its data into its folder under `infra/data/`
  - [x] Data persists across `docker compose down` and `up`
  - [x] `infra/data/` does not appear in `git status`
- **Test:** Reproducible commands: `docker compose ps` health check. One `down` and `up` persistence check. Class: `keep` (verify steps go into the README).

### Phase 2: Redis wiring

- **Depends On:** Phase 1. The compose service must exist for the `%dev` profile
- **Task:** Add the `quarkus-redis` extension.
  Config: `%dev` uses `localhost:6379` (compose). `%test` uses Dev Services with a pinned image.
  `%prod` uses environment variables.
- **Acceptance Criteria:**
  - [x] The app boots with the dev profile and the compose stack up. HTTP 200 on `/hello`
  - [x] A set and get round trip passes in the test profile. `RedisConnectionTest` green
  - [x] The test Redis image is pinned. `redis:8.12.2` in `%test` Dev Services
- **Test:** `keep` — `@QuarkusTest` that writes and reads a key through `RedisDataSource`.

### Phase 3: MinIO wiring

- **Depends On:** Phase 1
- **Task:** Add the Quarkiverse `quarkus-amazon-s3` extension. Override the endpoint to RustFS.
  RustFS speaks the S3 API. The client config is the same as for MinIO.
  `%dev` uses `localhost:9000` with the compose credentials. `%test` uses Testcontainers MinIO.
  `%prod` uses environment variables. The dev bucket is created automatically.
- **Acceptance Criteria:**
  - [x] An object put, get, and delete round trip succeeds. `RustfsS3ConnectionTest` green
  - [x] No production credentials in committed files. Dev credentials only; prod uses `AWS_*` environment variables (verified working in the dev boot)
- **Note:** The plan said "Testcontainers MinIO". MinIO images no longer exist, so the test uses a pinned RustFS container. Same S3 API.
- **Test:** `keep` — `@QuarkusTest` S3 round trip against Testcontainers MinIO.

### Phase 4: Keycloak wiring

- **Depends On:** Phase 1
- **Task:** Add the `quarkus-oidc` extension. Create `infra/keycloak/` with a realm import file.
  The realm holds one realm name (`lms`), one test client, and one test user.
  Roles and permissions are features. This plan does not include them.
  `%dev` points OIDC to `http://localhost:8180`. `%test` uses OIDC Dev Services with the same realm file.
  `%prod` uses environment variables.
- **Acceptance Criteria:**
  - [x] The realm imports automatically at container start. Compose log: `Realm 'lms' imported`
  - [x] The app starts cleanly with OIDC configured. HTTP 200, `oidc` + `security` features, no errors
  - [x] A token can be obtained from the realm. Compose realm: HTTP 200 Bearer token. Test realm: `KeycloakTokenTest` green
- **Notes:**
  - The Dev Services config root is `quarkus.keycloak.devservices`, not `quarkus.oidc.devservices` (properties `image-name`, `realm-path`).
  - Keycloak 26 quirk: a user without `firstName`/`lastName` triggers Verify Profile, and the password grant fails with "Account is not fully set up" (keycloak#36108). The realm user now carries both names.
  - No endpoints are secured yet. This is infrastructure proof only.
- **Test:** `keep` — `@QuarkusTest` obtains a token with the password grant from Dev Services Keycloak.

### Phase 5: RabbitMQ wiring

- **Depends On:** Phase 1
- **Task:** Add the `quarkus-smallrye-reactive-messaging-rabbitmq` extension.
  This is the RabbitMQ connector. The generic AMQP connector speaks AMQP 1.0 and does not work with RabbitMQ.
  `%dev` uses `localhost:5672`. `%test` uses Dev Services with a pinned image. `%prod` uses environment variables.
- **Acceptance Criteria:**
  - [x] A publish and consume round trip works on a test-only channel. `RabbitMqConnectionTest` green
  - [x] The management UI answers on port 15672. `GET /api/overview` returns HTTP 200 with version 4.4.2
- **Notes:**
  - Quarkus 4 renamed the connector: `quarkus-smallrye-reactive-messaging-rabbitmq` is now `quarkus-messaging-rabbitmq`.
  - Quarkus 4 has no Dev Services for RabbitMQ. The test uses a pinned `rabbitmq:4.4.2-management` Testcontainers resource.
  - The publisher needs `default-routing-key`, matching the queue binding key. Without it, the broker drops messages silently.
- **Test:** `keep` — `@QuarkusTest` publish and consume round trip.

### Phase 6: Health and observability baseline

- **Depends On:** Phase 1. Independent of Phases 2 to 5. Scheduled late for a clean review rhythm
- **Task:** Add the `quarkus-smallrye-health` extension. Expose `/q/health`, `/q/health/live`, and `/q/health/ready`.
  Include the datasource in readiness. Add a check for each service when its wiring phase lands.
- **Acceptance Criteria:**
  - [x] Live and ready return `UP` with the full compose stack running
  - [x] Ready returns `DOWN` when PostgreSQL is stopped. This proves the check is real
- **Notes:**
  - Built-in checks present: datasource (Agroal), Redis (PONG), SmallRye Reactive Messaging readiness.
  - Custom checks added: `redis` (probe key), `rustfs-s3` (headBucket), `rabbitmq` (TCP), `keycloak` (OIDC discovery document).
  - Verified in full: stop PostgreSQL gives HTTP 503 with `status: DOWN` and the datasource check `DOWN`. Live stays UP. Ready returns to `UP` after the restart.
- **Test:** `keep` — `HealthEndpointTest` (live UP, ready UP with at least 5 checks, hermetic through test resources).

### Phase 7: Configuration conventions and decision records

- **Depends On:** Phases 2 to 5. It documents their final config surface
- **Task:** Formalize the profile map: dev uses compose, test uses Dev Services, prod uses environment variables.
  Add a `config/` override directory and a `.gitignore` rule.
  Write ADR-002 (configuration and environments) and ADR-003 (infrastructure stack with all pinned versions) in `ai-docs/`.
  Write them in ASD-STE100. Update the README.
- **Acceptance Criteria:**
  - [x] No secrets in committed files
  - [x] Every pinned version is recorded in ADR-003
  - [x] The README quick start works from a clean compose state
- **Test:** Reproducible command: run the README quick start after `docker compose down -v` and `up -d`. Class: `keep`.
  Executed on 2026-12-31 with a full `infra/data` wipe: fresh initdb, realm import, bucket init, Flyway `V1`, `/hello` HTTP 200, ready `UP`.

### Phase 8: CI pipeline

- **Depends On:** Phases 2 to 6. The pipeline must cover the finished stack
- **Task:** Create a GitHub Actions workflow. Trigger: push and pull request.
  Steps: JDK 25 setup, Maven dependency cache, `mvn -B verify`.
  The runner has Docker. Docker-dependent tests run in CI.
- **Acceptance Criteria:**
  - [ ] The pipeline is green on the current repo state
  - [ ] The pipeline runs the complete test suite, including Docker-dependent tests
- **Test:** The first pipeline run is the proof. Class: n/a.

---

## Out of scope

These items are features or need missing prerequisites. They come with later phases:

- Keycloak roles, permissions, and secured endpoints
- USR and SET requirements
- Email and templates (NTF)
- Audit and history log
- Backup and restore (NFR-09). Needs the Ubuntu server
- Streaming database replica. Production concern

## Execution log

| Phase | Status | Date | Result |
|---|---|---|---|
| 1 | Done | 2026-12-31 | 5 services healthy (postgres 19.0, redis 8.12.2, rustfs 1.1.0, keycloak 26.8.4, rabbitmq 4.4.2). Bind mounts under `infra/data/` work. Persistence check passed. MinIO replaced by RustFS (user decision; PRD updated to 1.2). The PostgreSQL bind mount works on Windows. `mvn test` green after the change |
| 2 | Done | 2026-12-31 | Added `quarkus-redis-client` (the plan name `quarkus-redis` is not a Quarkus 4 artifact). `%dev` uses compose Redis, `%test` Dev Services pinned `redis:8.12.2`, `%prod` env vars. `RedisConnectionTest` set/get/getdel green. App boots with compose stack, HTTP 200 |
| 3 | Done | 2026-12-31 | Added `quarkus-amazon-s3` (platform BOM `quarkus-amazon-services-bom` import added — `quarkus-bom` alone does not manage it). Tests needed `org.testcontainers:testcontainers` as an explicit test dependency. `@TestDynamicPropertySource` does not exist in Quarkus 4.0.2.1; used `@QuarkusTestResource` lifecycle manager instead. Discovery: `quarkus.s3.*` config is build-time fixed; prod path is the AWS SDK default chain via `AWS_*` env vars (verified working). Dev bucket `megalith-lms-dev` auto-created, visible in `infra/data/rustfs/`. |
| 4 | Done | 2026-12-31 | Added `quarkus-oidc`. Realm file `infra/keycloak/lms-realm.json` (realm `lms`, public client `lms-backend` with direct grants, user `test-user`) auto-imports via `--import-realm`. Compose realm issues Bearer tokens. `%test` uses OIDC Dev Services — config root is `quarkus.keycloak.devservices` (moved in Quarkus 4), image pinned 26.8.4. Keycloak 26 Verify Profile quirk fixed with user names (keycloak#36108). Fixed a YAML slip: `s3.aws.region` had landed under `oidc`. 4/4 tests green |
| 5 | Done | 2026-12-31 | Added `quarkus-messaging-rabbitmq` (renamed from `quarkus-smallrye-reactive-messaging-rabbitmq` in Quarkus 4). No Dev Services for RabbitMQ exists in Quarkus 4; test uses a pinned Testcontainers resource. Round trip works after aligning `default-routing-key` with the queue binding key (non-mandatory publish drops silently otherwise). Management API verified on 15672. 5/5 tests green |
| 6 | Done | 2026-12-31 | Added `quarkus-smallrye-health`. Endpoints `/q/health`, `/q/health/live`, `/q/health/ready`. Built-in checks (datasource, redis, messaging) plus four custom readiness checks (redis probe key, rustfs headBucket, rabbitmq TCP, keycloak OIDC discovery). Negative test verified: postgres stop produces HTTP 503 DOWN with live unaffected; recovery returns UP. HealthEndpointTest (2 tests, hermetic) green. 7/7 tests green |
| 7 | Done | 2026-12-31 | Wrote ADR-002 (configuration and environments) and ADR-003 (infrastructure stack with all pinned versions), both in ASD-STE100. Added `config/application.properties.example` and gitignored `config/application.properties`. README gained Configuration and Service health sections. Secrets audit of 34 files clean. Quick start verified from a full data wipe: fresh initdb, realm import, bucket init, Flyway V1, app UP |
| 8 | Not started | | |
