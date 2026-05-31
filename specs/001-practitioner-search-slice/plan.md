# Implementation Plan: Practitioner Search Vertical Slice

**Branch**: `001-practitioner-search-slice` | **Date**: 2026-05-31 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-practitioner-search-slice/spec.md`

## Summary

Implement the first demonstrable CareFinder vertical slice as a Kotlin/Quarkus
Gradle monorepo with three independently runnable Quarkus applications:
`practitioner-api`, `practitioner-indexer`, and `practitioner-search-api`.
The registration path persists public practitioner directory data in
PostgreSQL, emits a documented Kafka event envelope keyed by aggregateId, and
returns without waiting for search indexing. The indexer consumes practitioner
created events idempotently and maintains the Elasticsearch projection. The
search API exposes specialty/city search with display-name sorting and
limit/offset pagination. Local review uses Docker Compose for PostgreSQL,
Kafka, and Elasticsearch.

## Technical Context

**Language/Version**: Java 21 + Kotlin

**Primary Dependencies**: Quarkus native APIs, Gradle Kotlin DSL, Quarkus REST Jackson, Hibernate ORM with Panache Kotlin, Flyway, Quarkus Messaging Kafka, Elasticsearch Java Client, SmallRye OpenAPI, SmallRye Health

**Storage**: PostgreSQL source of truth for practitioner registrations; Elasticsearch practitioners index as asynchronous searchable projection

**Testing**: Domain unit tests plus Quarkus integration tests for PostgreSQL, Kafka, and Elasticsearch interactions

**Target Platform**: Cloud-native JVM services runnable locally with Docker Compose

**Project Type**: Kotlin/Quarkus monorepo with three runnable applications

**Performance Goals**: Registration returns before indexing; registered practitioners become searchable within 30 seconds in local review; search returns ordered paginated results for demo-scale data within 1 second

**Constraints**: Public practitioner directory data only; exact case-insensitive specialty/city matching; display-name ascending ordering; limit/offset pagination; no auth, Kubernetes, Outbox Pattern, retries, dead-letter queues, advanced observability, or frontend

**Scale/Scope**: First vertical slice for local demonstration; supports enough records to prove pagination, duplicate event handling, and end-to-end asynchronous projection

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- Kotlin/Quarkus: PASS. The plan uses Java 21, Kotlin, Gradle Kotlin DSL, and
  Quarkus native APIs. Spring compatibility annotations are excluded.
- Hexagonal boundaries: PASS. Each runnable app uses `domain`, `application`,
  and `adapter` packages; domain models do not depend on Kafka, PostgreSQL,
  Elasticsearch, Quarkus REST, Panache, or framework annotations.
- Data authority: PASS. `practitioner-api` owns PostgreSQL writes.
  Elasticsearch is maintained only as a read projection.
- Kafka contracts: PASS. Practitioner created events use the CareFinder
  envelope with `eventId`, `eventType`, `aggregateId`, `aggregateVersion`,
  `occurredAt`, `schemaVersion`, and `payload`.
- Contract artifacts: PASS. OpenAPI contracts and Kafka event schema are
  documented under `contracts/`.
- Idempotency: PASS. `practitioner-indexer` tracks processed event IDs and
  upserts projection documents by NPI/internal practitioner identity.
- Testing: PASS. Plan includes domain unit tests plus integration tests for
  PostgreSQL, Kafka, and Elasticsearch flows.
- Local infrastructure: PASS. Docker Compose provides PostgreSQL, Kafka, and
  Elasticsearch.
- Service operations: PASS. HTTP apps expose OpenAPI and health; all apps expose
  health.
- Scope control: PASS. Authentication, authorization, Kubernetes, tracing
  dashboards, Outbox Pattern, retries, dead-letter queues, advanced search, and
  frontend development are deferred.
- Service boundaries: PASS WITH JUSTIFICATION. The implementation has two
  constitutional service boundaries: practitioner catalog and practitioner
  search/projection. The search/projection boundary is split into two runnable
  apps, `practitioner-indexer` and `practitioner-search-api`, because event
  consumption and search serving have distinct runtime lifecycles.
- Projection flow: PASS. Search projection updates from Kafka practitioner
  events only.
- ADRs: PASS. PostgreSQL, Kafka, and Elasticsearch decisions are documented in
  `docs/adr/`.

## Project Structure

### Documentation (this feature)

```text
specs/001-practitioner-search-slice/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── practitioner-api.openapi.yaml
│   ├── practitioner-search-api.openapi.yaml
│   └── practitioner-created-event.schema.json
└── tasks.md
```

### Source Code (repository root)

```text
settings.gradle.kts
build.gradle.kts
README.md
docker/
└── docker-compose.yml
docs/
└── adr/
    ├── 0001-postgresql-source-of-truth.md
    ├── 0002-kafka-practitioner-events.md
    └── 0003-elasticsearch-search-projection.md
apps/
├── practitioner-api/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/kotlin/com/carefinder/practitioner/api/
│       │   ├── domain/
│       │   ├── application/
│       │   │   └── port/
│       │   │       ├── in/
│       │   │       └── out/
│       │   └── adapter/
│       │       ├── in/rest/
│       │       └── out/
│       │           ├── persistence/
│       │           └── messaging/
│       └── test/kotlin/com/carefinder/practitioner/api/
│           ├── domain/
│           └── integration/
├── practitioner-indexer/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/kotlin/com/carefinder/practitioner/indexer/
│       │   ├── domain/
│       │   ├── application/
│       │   │   └── port/out/
│       │   └── adapter/
│       │       ├── in/messaging/
│       │       └── out/search/
│       └── test/kotlin/com/carefinder/practitioner/indexer/
│           ├── domain/
│           └── integration/
└── practitioner-search-api/
    ├── build.gradle.kts
    └── src/
        ├── main/kotlin/com/carefinder/practitioner/search/
        │   ├── domain/
        │   ├── application/
        │   │   └── port/out/
        │   └── adapter/
        │       ├── in/rest/
        │       └── out/search/
        └── test/kotlin/com/carefinder/practitioner/search/
            ├── domain/
            └── integration/
```

**Structure Decision**: Use `apps/` for independently runnable Quarkus
applications in one Gradle monorepo. The catalog boundary is implemented by
`practitioner-api`; the search/projection boundary is implemented by
`practitioner-indexer` plus `practitioner-search-api`.

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| Search/projection boundary split into two runnable apps | The user requested three independently runnable Quarkus applications, and the indexer has a different lifecycle from the search HTTP API | A single search app would mix event consumption and query serving, making idempotency and operational demonstration less explicit |

## Phase 0: Research

Research decisions are captured in [research.md](./research.md). All technical
context is resolved; no `NEEDS CLARIFICATION` items remain.

## Phase 1: Design & Contracts

- Data model: [data-model.md](./data-model.md)
- Practitioner API contract: [contracts/practitioner-api.openapi.yaml](./contracts/practitioner-api.openapi.yaml)
- Practitioner Search API contract: [contracts/practitioner-search-api.openapi.yaml](./contracts/practitioner-search-api.openapi.yaml)
- Kafka event schema: [contracts/practitioner-created-event.schema.json](./contracts/practitioner-created-event.schema.json)
- Quickstart: [quickstart.md](./quickstart.md)
- Local infrastructure: [docker/docker-compose.yml](../../docker/docker-compose.yml)
- ADRs:
  - [docs/adr/0001-postgresql-source-of-truth.md](../../docs/adr/0001-postgresql-source-of-truth.md)
  - [docs/adr/0002-kafka-practitioner-events.md](../../docs/adr/0002-kafka-practitioner-events.md)
  - [docs/adr/0003-elasticsearch-search-projection.md](../../docs/adr/0003-elasticsearch-search-projection.md)

## Post-Design Constitution Check

PASS. Design artifacts preserve the same decisions as the initial gate:
PostgreSQL remains authoritative, Elasticsearch remains a projection, Kafka
events are documented and keyed by aggregateId, consumers are idempotent, local
infrastructure is reproducible, and deferred scope remains excluded.
