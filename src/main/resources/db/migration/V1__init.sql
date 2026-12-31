-- Initial schema for the Megalith LMS backend.
-- Owner: Flyway. Hibernate does not generate or change the schema (ADR-001).
--
-- Matches the codestart entity `MyEntity extends PanacheEntity`:
--   table `myentity`, column `field`, id sequence `myentity_seq`.
-- Hibernate 6+ allocates ids in blocks of 50, so the sequence increments by 50.

CREATE TABLE myentity (
    id    BIGINT       NOT NULL,
    field VARCHAR(255),
    CONSTRAINT pk_myentity PRIMARY KEY (id)
);

CREATE SEQUENCE myentity_seq START WITH 1 INCREMENT BY 50;
