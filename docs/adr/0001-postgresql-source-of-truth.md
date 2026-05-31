# ADR 0001: PostgreSQL as Practitioner Source of Truth

## Status

Accepted

## Context

CareFinder must register practitioners transactionally and prevent duplicate
practitioner identifiers. Search is eventually consistent and must not become
the authoritative record for practitioner data.

## Decision

Use PostgreSQL as the source of truth for practitioner registration data owned
by `practitioner-api`. Use Flyway for schema migration and integration tests for
persistence behavior.

## Consequences

- Practitioner uniqueness is enforced transactionally.
- Elasticsearch can be rebuilt from authoritative data and events.
- Search results may lag registration temporarily.
