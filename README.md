# Megalith LMS Backend

Backend for a learning management system (LMS).

| Component | Version |
|---|---|
| Quarkus | 4.0.2.1 |
| Java | 25 |
| Maven | 3.9+ |
| PostgreSQL | 19.0 (pinned tag) |
| Redis | 8.12.2 (pinned tag) |
| RustFS (file storage) | 1.1.0 (pinned tag) |
| Keycloak | 26.8.4 (pinned tag) |
| RabbitMQ | 4.4.2 (pinned tag) |

## Before you start

Install this software:

| Software | Note |
|---|---|
| JDK 25 | Quarkus 4 needs Java 21 or later. This project uses 25. |
| Maven 3.9+ | Not necessary if you use the Maven wrapper (see note). |
| Docker Desktop | You need Docker to run the infrastructure and the tests. |
| Git | To clone the repository. |

> **Note:** You can use the Maven wrapper instead of a local Maven.
> On Linux/macOS, replace `mvn` with `./mvnw`. On Windows, replace `mvn` with `.\mvnw`.

## Quick start

To run the project for the first time:

1. Clone the repository:

   ```shell
   git clone https://example.com/megalith-lms-be.git
   ```

2. Go to the project directory:

   ```shell
   cd megalith-lms-be
   ```

3. Start the infrastructure (all services):

   ```shell
   docker compose -f infra/docker-compose.yml up -d
   ```

4. Start the application:

   ```shell
   mvn quarkus:dev
   ```

5. Open <http://localhost:8080/hello> in your browser.

**Result:** The page shows `Hello from Quarkus REST`.

## Daily workflow

### Start your work

1. Start the infrastructure:

   ```shell
   docker compose -f infra/docker-compose.yml up -d
   ```

2. Start the application:

   ```shell
   mvn quarkus:dev
   ```

3. Change the code. Quarkus reloads the changes automatically.
4. Open the Dev UI at <http://localhost:8080/q/dev/> to see the application status.

### End your work

1. Stop the application. Press `q` in the application terminal.
2. Stop the infrastructure:

   ```shell
   docker compose -f infra/docker-compose.yml down
   ```

**Result:** `down` keeps all service data in the `infra/data/` folders. Your data stays for the next work day.

### Delete the service data (optional)

1. Stop the stack:

   ```shell
   docker compose -f infra/docker-compose.yml down
   ```

2. Delete one folder or all folders under `infra/data/`.

> **Warning:** This step deletes the data of the services. Flyway creates the database schema again at the next start.

## Run the tests

```shell
mvn test
```

- The test starts a temporary PostgreSQL 19.0 database. Quarkus Dev Services does this automatically.
- You do not need to start the infrastructure for the tests.
- The system removes the temporary database after the tests stop.

## Infrastructure services

All data lives in gitignored folders under `infra/data/`. This design gives simple filesystem backups.

| Service | Image (pinned) | Host port | Credentials | Data folder |
|---|---|---|---|---|
| PostgreSQL | `postgres:19.0` | 5433 | database `megalith_lms`, user `megalith`, password `megalith` | `infra/data/postgres/` |
| Redis | `redis:8.12.2` | 6379 | none (local dev) | `infra/data/redis/` |
| RustFS (S3 API) | `rustfs/rustfs:1.1.0` | 9000 (API), 9001 (console) | access key `megalith`, secret `megalith123` | `infra/data/rustfs/` |
| Keycloak | `keycloak:26.8.4` | 8180 (web console) | admin / admin | `infra/data/keycloak/` |
| RabbitMQ | `rabbitmq:4.4.2-management` | 5672 (AMQP), 15672 (management UI) | user `megalith`, password `megalith` | `infra/data/rabbitmq/` |

> **Warning:** These credentials are for local development only. Do not use them in production.

Note: MinIO no longer publishes community images. The PRD stack uses RustFS. RustFS speaks the same S3 API.

## Configuration

The application uses three profiles:

| Profile | Services come from | Configuration |
|---|---|---|
| dev | `infra/docker-compose.yml` | `%dev` section of `application.yml` |
| test | Dev Services and Testcontainers | `%test` section of `application.yml` |
| prod | External services | Environment variables |

To override values locally, copy `config/application.properties.example` to `config/application.properties` and edit it. This file is gitignored.

Prod reads addresses and credentials from environment variables, for example `QUARKUS_DATASOURCE_JDBC_URL` and `AWS_ACCESS_KEY_ID`. See [ADR-002](ai-docs/002-configuration-and-environments.md).

## Service health

The application exposes three endpoints:

| Endpoint | Purpose |
|---|---|
| `/q/health` | Overall status |
| `/q/health/live` | Liveness. The process runs |
| `/q/health/ready` | Readiness. Checks the database, Redis, file storage, RabbitMQ, and Keycloak |

## Build a package (optional)

To make a production-style package:

1. Build the package:

   ```shell
   mvn package
   ```

2. Start the infrastructure (see **Quick start**, step 3). The package does not include the infrastructure services.
3. Run the package:

   ```shell
   java -jar target/quarkus-app/quarkus-run.jar
   ```

## Troubleshooting

| Problem | Solution |
|---|---|
| `docker compose` says "docker daemon not running" | Start Docker Desktop. Then start the infrastructure again. |
| A service port is in use | Stop the program that uses the port. Or change the host port mapping in `infra/docker-compose.yml` and in `src/main/resources/application.yml`. |
| The application cannot connect to the database | Run `docker compose -f infra/docker-compose.yml up -d`. Wait until the container status is `healthy`. |
| The application port 8080 is in use | Run `mvn quarkus:dev -Dquarkus.http.port=8081`. |

## Architecture decisions

The `ai-docs/` folder holds the architecture decision records.
Start with [001 — Flyway for database migrations](ai-docs/001-flyway-for-database-migrations.md).
It explains who owns the database schema.

## More information

- Quarkus guides: <https://quarkus.io/guides/>
- Hibernate ORM with Panache: <https://quarkus.io/guides/hibernate-orm-panache>
- REST endpoints: <https://quarkus.io/guides/rest>
- Flyway migrations: <https://quarkus.io/guides/flyway>
- RustFS: <https://rustfs.com/>
