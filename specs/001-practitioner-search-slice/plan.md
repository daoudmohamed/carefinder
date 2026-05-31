# Implementation Plan: Practitioner Search Vertical Slice

**Branch**: `001-practitioner-search-slice` | **Date**: 2026-05-31 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-practitioner-search-slice/spec.md`

## Summary

Implement the first demonstrable CareFinder vertical slice as a Kotlin/Quarkus
Gradle monorepo with three independently runnable Quarkus applications:
`practitioner-api`, `practitioner-indexer`, and `practitioner-search-api`.
The registration path persists practitioner data, including unique
`practitionerId` and NPI, in PostgreSQL, emits a
documented Kafka event envelope keyed by `aggregateId`, and returns without
waiting for search indexing. The indexer consumes `PractitionerCreated` events
idempotently, maintains the Elasticsearch practitioners projection, and records
processed events durably in `processed-practitioner-events`. The search API
exposes specialty/city search with pagination and owns the technical projection
verification endpoint.

## Technical Context

**Language/Version**: Java 21 + Kotlin

**Primary Dependencies**: Quarkus native APIs, Gradle Kotlin DSL, Quarkus REST Jackson, Hibernate ORM with Panache Kotlin, Flyway, Quarkus Messaging Kafka, Elasticsearch Java Client, SmallRye OpenAPI, SmallRye Health

**Storage**: PostgreSQL source of truth for practitioner registrations, including unique practitioner identifiers and unique NPIs; Elasticsearch `practitioners` index as asynchronous searchable projection; Elasticsearch `processed-practitioner-events` index for durable consumer idempotency

**Testing**: Domain unit tests plus Quarkus integration tests for PostgreSQL, Kafka, Elasticsearch, shared Kafka schema validation, duplicate delivery, restart-safe idempotency, stale version protection, and complete vertical flow

**Target Platform**: Cloud-native JVM services runnable locally with Docker Compose

**Project Type**: Kotlin/Quarkus monorepo with three runnable applications

**Performance Goals**: Registration returns before indexing; registered practitioners become searchable within 30 seconds in local review; search returns ordered paginated results for demo-scale data within 1 second

**Constraints**: Public practitioner directory data only; exact case-insensitive specialty/city matching; pagination; no authentication, authorization, Kubernetes, Outbox Pattern, retries, dead-letter queues, frontend, Schema Registry, advanced tracing dashboard, or advanced search

**Scale/Scope**: First vertical slice for local demonstration; supports enough records to prove pagination, duplicate event handling, and end-to-end asynchronous projection

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- Kotlin/Quarkus: PASS. The plan uses Java 21, Kotlin, Gradle Kotlin DSL, and
  Quarkus native APIs. Spring compatibility annotations are excluded.
- Hexagonal boundaries: PASS. Each runnable app uses explicit
  `domain/model`, `application/port/in`, `application/port/out`,
  `application/service`, `adapter/in/*`, and `adapter/out/*` packages. Domain
  models do not depend on Kafka, PostgreSQL, Elasticsearch, Quarkus REST,
  Panache, or framework annotations.
- Data authority: PASS. `practitioner-api` owns PostgreSQL writes.
  Elasticsearch is maintained only as a read projection.
- Kafka contracts: PASS. Practitioner created events use the CareFinder
  envelope with `eventId`, `eventType`, `aggregateId`, `aggregateVersion`,
  `occurredAt`, `schemaVersion`, and `payload`; the shared schema lives at
  `contracts/kafka/practitioner-created-event.schema.json`.
- Idempotency: PASS. `practitioner-indexer` stores processed events durably in
  `processed-practitioner-events` and prevents stale projection overwrites with
  `aggregateVersion`.
- Testing: PASS. Plan includes domain unit tests plus integration tests for
  PostgreSQL, Kafka, Elasticsearch, schema validation, duplicate delivery,
  restart-safe idempotency, stale version rejection, and complete vertical flow.
- Local infrastructure: PASS. Docker Compose provides PostgreSQL, Kafka, and
  Elasticsearch.
- Service operations: PASS. HTTP apps expose OpenAPI and health; all apps expose
  health.
- Scope control: PASS. Authentication, authorization, Kubernetes, tracing
  dashboards, Outbox Pattern, retries, dead-letter queues, advanced search,
  frontend development, and Schema Registry are deferred.
- Service boundaries: PASS WITH JUSTIFICATION. The implementation has two
  constitutional service boundaries: practitioner catalog and practitioner
  search/projection. The search/projection boundary is split into two runnable
  apps, `practitioner-indexer` and `practitioner-search-api`, because event
  consumption and search serving have distinct runtime lifecycles.
- Projection flow: PASS. Search projection updates from Kafka practitioner
  events only. `practitioner-api` never reads Elasticsearch.
- ADRs: PASS. PostgreSQL, Kafka, Elasticsearch, and durable idempotency
  decisions are documented in `docs/adr/`.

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
│   └── kafka/
│       └── practitioner-created-event.schema.json
└── tasks.md
contracts/
└── kafka/
    └── practitioner-created-event.schema.json
```

The root `contracts/kafka/practitioner-created-event.schema.json` file is the
shared producer/consumer contract. The feature-local Kafka contract file may
reference the root schema for Spec Kit artifact discoverability.

### Source Code (repository root)

```text
settings.gradle.kts
build.gradle.kts
README.md
docker/
└── docker-compose.yml
docs/
├── adr/
│   ├── 0001-postgresql-source-of-truth.md
│   ├── 0002-kafka-practitioner-events.md
│   ├── 0003-elasticsearch-search-projection.md
│   └── 0004-durable-indexer-idempotency.md
└── kafka/
    └── practitioner-created-event.md
apps/
├── practitioner-api/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/kotlin/com/carefinder/practitioner/api/
│       │   ├── domain/model/
│       │   ├── application/
│       │   │   ├── port/in/
│       │   │   ├── port/out/
│       │   │   └── service/
│       │   └── adapter/
│       │       ├── in/rest/admin/
│       │       └── out/
│       │           ├── persistence/
│       │           └── messaging/
│       └── test/kotlin/com/carefinder/practitioner/api/
│           ├── domain/model/
│           └── integration/
├── practitioner-indexer/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/kotlin/com/carefinder/practitioner/indexer/
│       │   ├── domain/model/
│       │   ├── application/
│       │   │   ├── port/in/
│       │   │   ├── port/out/
│       │   │   └── service/
│       │   └── adapter/
│       │       ├── in/messaging/
│       │       └── out/elasticsearch/
│       └── test/kotlin/com/carefinder/practitioner/indexer/
│           ├── domain/model/
│           └── integration/
└── practitioner-search-api/
    ├── build.gradle.kts
    └── src/
        ├── main/kotlin/com/carefinder/practitioner/search/
        │   ├── domain/model/
        │   ├── application/
        │   │   ├── port/in/
        │   │   ├── port/out/
        │   │   └── service/
        │   └── adapter/
        │       ├── in/rest/
        │       ├── in/rest/admin/
        │       └── out/elasticsearch/
        └── test/kotlin/com/carefinder/practitioner/search/
            ├── domain/model/
            └── integration/
```

**Structure Decision**: Use `apps/` for independently runnable Quarkus
applications in one Gradle monorepo. The catalog boundary is implemented by
`practitioner-api`; the search/projection boundary is implemented by
`practitioner-indexer` plus `practitioner-search-api`.

## Durable Idempotency Flow

`practitioner-indexer` MUST process each Kafka event in this order:

1. Check whether `eventId` already exists in `processed-practitioner-events`.
2. If it exists, acknowledge and ignore the duplicate safely.
3. If it does not exist, inspect the current practitioner projection.
4. Do not overwrite an existing projection when the incoming `aggregateVersion`
   is less than or equal to the indexed `aggregateVersion`.
5. Otherwise, upsert the practitioner projection.
6. Persist the processed-event record.

The projection upsert and processed-event write are not transactionally atomic in
Elasticsearch. The MVP remains safe because projection updates are deterministic
upserts and `aggregateVersion` prevents stale overwrites.

## Demonstration Ownership

- `practitioner-api` exposes `POST /admin/practitioners` and
  `GET /admin/practitioners/{id}` to prove PostgreSQL persistence and event
  emission through tests/logs.
- `practitioner-indexer` exposes health endpoints only.
- `practitioner-search-api` exposes
  `GET /admin/projections/practitioners/{id}` to prove the Elasticsearch
  projection exists. It reads Elasticsearch directly and does not call another
  service.
- `practitioner-search-api` exposes `GET /practitioners/search` for
  user-facing search.

The demo scenario is:

1. `POST /admin/practitioners`
2. `GET /admin/practitioners/{id}`
3. Poll `GET /admin/projections/practitioners/{id}` until the projection is visible.
4. `GET /practitioners/search?specialty=...&city=...`

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| Search/projection boundary split into two runnable apps | The user requested three independently runnable Quarkus applications, and the indexer has a different lifecycle from the search HTTP API | A single search app would mix event consumption and query serving, making idempotency and operational demonstration less explicit |
| Two Elasticsearch writes for idempotency | Durable duplicate detection must survive indexer restarts without introducing new infrastructure | A transactional outbox or Schema Registry is explicitly deferred from the MVP |

## Phase 0: Research

Research decisions are captured in [research.md](./research.md). All technical
context is resolved; no `NEEDS CLARIFICATION` items remain.

## Phase 1: Design & Contracts

- Data model: [data-model.md](./data-model.md)
- Practitioner API contract: [contracts/practitioner-api.openapi.yaml](./contracts/practitioner-api.openapi.yaml)
- Practitioner Search API contract: [contracts/practitioner-search-api.openapi.yaml](./contracts/practitioner-search-api.openapi.yaml)
- Shared Kafka event schema: [../../contracts/kafka/practitioner-created-event.schema.json](../../contracts/kafka/practitioner-created-event.schema.json)
- Feature Kafka schema reference: [contracts/kafka/practitioner-created-event.schema.json](./contracts/kafka/practitioner-created-event.schema.json)
- Quickstart: [quickstart.md](./quickstart.md)
- Local infrastructure: [docker/docker-compose.yml](../../docker/docker-compose.yml)
- ADRs:
  - [docs/adr/0001-postgresql-source-of-truth.md](../../docs/adr/0001-postgresql-source-of-truth.md)
  - [docs/adr/0002-kafka-practitioner-events.md](../../docs/adr/0002-kafka-practitioner-events.md)
  - [docs/adr/0003-elasticsearch-search-projection.md](../../docs/adr/0003-elasticsearch-search-projection.md)
  - [docs/adr/0004-durable-indexer-idempotency.md](../../docs/adr/0004-durable-indexer-idempotency.md)

## Post-Design Constitution Check

PASS. Design artifacts preserve the governing decisions: PostgreSQL remains
authoritative, Elasticsearch remains a projection, Kafka events are documented
and keyed by `aggregateId`, consumers are durably idempotent, local
infrastructure is reproducible, and deferred scope remains excluded.
