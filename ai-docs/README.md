# ai-docs

This folder holds project documentation for developers and AI tools.

## Conventions

1. Write all documents in ASD-STE100 (Simplified Technical English).
   Keep sentences short. Use the active voice. Put one instruction in each sentence.
2. Write one markdown file for each decision or guide.
3. Name decision records `NNN-<title>.md`. Use three digits: `001`, `002`, `003`.
4. Put the status and the date at the top of each decision record.
5. Give the reason for each decision. Also list the rejected options with their reasons.

## Documents

| File | Content |
|---|---|
| `001-flyway-for-database-migrations.md` | Decision: Flyway owns the database schema. Hibernate does object mapping only. |
| `002-configuration-and-environments.md` | Decision: profile map, environment variables for prod, local overrides in `config/`. |
| `003-infrastructure-stack.md` | Decision: infrastructure services with all pinned versions. |
