# ADR-001: Use Flyway for database migrations

| | |
|---|---|
| Status | Accepted |
| Date | 2026-12-31 |
| Scope | Database schema management for the Megalith LMS backend |

## Context

The application needs a repeatable way to change the database schema.
The team knows Spring Boot and Liquibase from past projects.
Three options were on the table:

- **Option A** — Hibernate schema generation for all schema changes
- **Option B** — Flyway for schema changes. Hibernate only for object mapping (ORM)
- **Option C** — Liquibase for schema changes

## Decision

We chose option B.

- Flyway owns the database schema. All schema changes go through Flyway migrations.
- Hibernate does object mapping only. Hibernate does not generate or change the schema.
- Flyway migrations are the single source of truth. They define the schema in every environment.

### Rules for developers

1. Put each migration in `src/main/resources/db/migration/`.
2. Name versioned migrations `V<number>__<description>.sql`. Use two underscores.
3. Make a new migration file for each schema change. Do not change an applied migration file.
4. Use integers or decimals for the version numbers. Numbers must increase: `1`, `2`, `2.1`, `3`.
5. Use `R__<description>.sql` only for repeatable logic, for example a view refresh.
6. Put seed data in a migration. Do not use `data.sql`.
7. Keep one schema owner. Do not activate Hibernate `drop-and-create` or `update`.

## Reasons for option B

- One migration path serves all environments: dev, test, CI, production. The environments cannot drift.
- Reviewers see each schema change as an SQL diff in the pull request.
- The `flyway_schema_history` table records each applied change. Anyone can see what ran and when.
- The team writes plain SQL files. This matches the SQL-first Liquibase work of the team. There is no changelog file.
- `migrate-at-start: true` applies pending migrations before the application serves traffic.
- PostgreSQL is the only target database. Plain SQL covers all needed changes.
- Full SQL power is available: drops, renames, backfills, indexes, and PostgreSQL-specific features.

## Costs of option B

- Each schema change needs a new SQL file.
- Developers must keep entities and migrations in step.
  A schema validation at startup reports a mismatch immediately.

## Rejected options

### Option A: Hibernate schema generation

- `drop-and-create` deletes all data at each restart. Not acceptable with real data.
- `update` only adds columns and tables. It never drops or renames. The schema collects unused objects.
- No history, no review, no rollback story.
- Different environments drift apart.

### Option C: Liquibase

- Liquibase adds changelog files (XML, YAML, or JSON). This is an extra layer with no value for one database.
- The diff and rollback features do not pay for the extra complexity.
- The team used plain SQL with Liquibase. Flyway gives the same workflow without the ceremony.

### Hybrid: Hibernate `update` in dev, Flyway in production

- Two code paths produce one schema. They will disagree.
- The disagreement shows up only in production. This is the worst failure mode.
- Do not use this pattern.

## Configuration

Target configuration in `src/main/resources/application.yml`:

```yaml
quarkus:
  flyway:
    migrate-at-start: true
  hibernate-orm:
    schema-management:
      strategy: none
```

## Status note

The decision is accepted and implemented on 2026-12-31:

- `src/main/resources/db/migration/V1__init.sql` exists. It creates `myentity` and `myentity_seq`.
- `migrate-at-start: true` is active. Flyway migrates before the application serves traffic.
- `schema-management.strategy: none` is active. Hibernate does not touch the schema.
- `data.sql` is removed. Seed data belongs in a future migration.
- Verified in the test profile (Dev Services database) and in the dev profile (compose database).
