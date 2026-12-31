# Megalith LMS Backend

Backend for a learning management system (LMS).

| Component | Version |
|---|---|
| Quarkus | 4.0.2.1 |
| Java | 25 |
| Maven | 3.9+ |
| PostgreSQL | 19.0 (pinned tag) |

## Before you start

Install this software:

| Software | Note |
|---|---|
| JDK 25 | Quarkus 4 needs Java 21 or later. This project uses 25. |
| Maven 3.9+ | Not necessary if you use the Maven wrapper (see note). |
| Docker Desktop | You need Docker to run the database and the tests. |
| Git | To clone the repository. |

> **Note:** You can use the Maven wrapper instead of a local Maven.
> On Linux/macOS, replace `mvn` with `./mvnw`. On Windows, replace `mvn` with `.\mvnw`.

## Quick start

To run the project for the first time:

1. Clone the repository
2. Go to the project directory
3. Start the database:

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

1. Start the database:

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
2. Stop the database:

   ```shell
   docker compose -f infra/docker-compose.yml down
   ```

**Result:** `down` keeps the database data in a Docker volume. Your data stays for the next work day.

### Delete the database data (optional)

```shell
docker compose -f infra/docker-compose.yml down -v
```

> **Warning:** This command deletes all data in the database.

## Run the tests

```shell
mvn test
```

- The test starts a temporary PostgreSQL 19.0 database. Quarkus Dev Services does this automatically.
- You do not need to start the database from `infra/docker-compose.yml` for the tests.
- The system removes the temporary database after the tests stop.

## Database details

| Item | Value |
|---|---|
| Image | `megalith-lms/postgres:19.0` (from `postgres:19.0`, pinned tag) |
| Host port | 5433 |
| Container port | 5432 |
| Database name | `megalith_lms` |
| Username | `megalith` |
| Password | `megalith` |
| Data storage | Docker volume `megalith-postgres-data` |

> **Warning:** These credentials are for local development only. Do not use them in production.

## Build a package (optional)

To make a production-style package:

1. Build the package:

   ```shell
   mvn package
   ```

2. Start the database (see **Quick start**, step 3). The package does not include the database.
3. Run the package:

   ```shell
   java -jar target/quarkus-app/quarkus-run.jar
   ```

## Troubleshooting

| Problem | Solution |
|---|---|
| `docker compose` says "docker daemon not running" | Start Docker Desktop. Then start the database again. |
| Port 5433 is in use | Stop the program that uses port 5433. Or change the port mapping in `infra/docker-compose.yml` and in `src/main/resources/application.yml`. |
| The application cannot connect to the database | Run `docker compose -f infra/docker-compose.yml up -d`. Wait until the container status is `healthy`. |
| The application port 8080 is in use | Run `mvn quarkus:dev -Dquarkus.http.port=8081`. |

## Project structure

| Path | Content |
|---|---|
| `infra/` | Infrastructure for local development (PostgreSQL) |
| `src/main/java/` | Application code |
| `src/main/docker/` | Dockerfiles for the application image |
| `src/main/resources/application.yml` | Application configuration |
| `src/test/java/` | Tests |

## Architecture decisions

The `ai-docs/` folder holds the architecture decision records.
Start with [001 — Flyway for database migrations](ai-docs/001-flyway-for-database-migrations.md).
It explains who owns the database schema.

## More information

- Quarkus guides: <https://quarkus.io/guides/>
- Hibernate ORM with Panache: <https://quarkus.io/guides/hibernate-orm-panache>
- REST endpoints: <https://quarkus.io/guides/rest>
- Flyway migrations: <https://quarkus.io/guides/flyway>
