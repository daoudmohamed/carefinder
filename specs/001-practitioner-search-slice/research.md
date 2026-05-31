# Research: Practitioner Search Vertical Slice

## Decision: Kotlin/Quarkus Gradle Monorepo

Use a single Gradle Kotlin DSL repository with three Quarkus applications:
`practitioner-api`, `practitioner-indexer`, and `practitioner-search-api`.

**Rationale**: A monorepo keeps shared build conventions, test setup, event
contracts, and local Docker Compose orchestration simple for a portfolio-grade
vertical slice while still allowing each app to run independently.

**Alternatives considered**:
- Separate repositories: rejected because this is a first vertical slice and
  would add coordination overhead.
- Single Quarkus application: rejected because the feature must demonstrate
  asynchronous projection and independently runnable apps.

## Decision: Hexagonal Package Boundaries Per App

Each app uses explicit `domain/model`, `application/port/in`,
`application/port/out`, `application/service`, `adapter/in/*`, and
`adapter/out/*` package boundaries. Domain types and rules are framework-free.
Quarkus REST, Panache, Kafka, Elasticsearch, and health/OpenAPI code live in
adapters.

**Rationale**: This satisfies the constitution and keeps domain behavior unit
testable without infrastructure.

**Alternatives considered**:
- Panache entities as domain objects: rejected because persistence annotations
  would leak into domain logic.
- Controller-first package structure: rejected because it obscures ports and
  adapters.

## Decision: PostgreSQL Source of Truth

`practitioner-api` persists practitioner registrations in PostgreSQL and rejects
duplicate or invalid practitioner identifiers and NPIs before emitting an event.

**Rationale**: PostgreSQL is the transactional authority for practitioner data.
Flyway migrations make local schema setup reproducible.

**Alternatives considered**:
- Elasticsearch-first writes: rejected because search is a projection.
- In-memory persistence: rejected because integration tests must verify
  PostgreSQL interaction.

## Decision: Shared Kafka Event Contract

Successful registration emits a `PractitionerCreated` event using the envelope
fields required by the constitution. Kafka message key is `aggregateId`. The
shared version-controlled schema is
`contracts/kafka/practitioner-created-event.schema.json` and is used by
producer-side and consumer-side tests.

**Rationale**: The envelope gives producer and consumer tests a stable contract.
Using `aggregateId` as the key preserves practitioner event ordering within a
partition.

**Alternatives considered**:
- Payload-only events: rejected because schema evolution and idempotency need
  stable metadata.
- Kafka key as eventId: rejected because ordering should follow aggregate
  identity.
- Schema Registry: deferred because this MVP needs a small repository-local
  contract without additional infrastructure.

## Decision: Event Snapshot Payload

The event payload contains practitionerId, first name, last name, specialty,
city, and `teleconsultationEnabled`.

**Rationale**: The indexer can update the Elasticsearch projection without a
direct catalog lookup, preserving asynchronous decoupling.

**Alternatives considered**:
- Event with identifier only: rejected because it would force the indexer to
  query the catalog service.
- Event with a resource link: rejected because it introduces a runtime coupling
  and failure mode not needed for v1.

## Decision: Durable Idempotent Elasticsearch Projection

`practitioner-indexer` records processed events in the Elasticsearch index
`processed-practitioner-events`, using `eventId` as the document ID, and upserts
practitioner projection documents by `practitionerId`. The practitioner
projection stores `aggregateVersion`.

Processing requires this order:

1. Check whether `eventId` exists in `processed-practitioner-events`.
2. If it exists, acknowledge and ignore the duplicate safely.
3. If it does not exist, inspect the current practitioner projection.
4. Do not overwrite an existing projection when the incoming `aggregateVersion`
   is less than or equal to the indexed `aggregateVersion`.
5. Otherwise, upsert the practitioner projection.
6. Persist the processed-event record.

**Rationale**: Kafka delivery is at least once; the projection must tolerate
duplicates. Duplicate delivery remains safe across indexer restarts because the
processed-event record is durable.

**Alternatives considered**:
- Blind append into Elasticsearch: rejected because duplicates would corrupt
  search results.
- In-memory duplicate tracking: rejected because duplicate delivery after an
  indexer restart must remain safe.
- Retries and dead-letter queues: deferred by scope.

**Atomicity note**: The projection upsert and processed-event write are not
transactionally atomic in Elasticsearch. The MVP remains safe because projection
updates are deterministic upserts and `aggregateVersion` prevents stale
overwrites.

## Decision: Exact Case-Insensitive Search With Pagination

Search supports specialty, city, or both. Matching is exact and
case-insensitive. Results are sorted by display name ascending and returned via
limit/offset pagination with an indicator for more results.

**Rationale**: This is enough to demonstrate user value and pagination while
avoiding advanced search behavior.

**Alternatives considered**:
- Autocomplete, geographic search, relevance ranking: deferred as advanced
  search.
- No pagination: rejected during clarification because v1 should demonstrate
  paginated search behavior.

## Decision: Local Docker Compose

Provide Docker Compose for PostgreSQL, Kafka, and Elasticsearch.

**Rationale**: Local infrastructure must be reproducible without Kubernetes.

**Alternatives considered**:
- Quarkus Dev Services only: useful for tests but less explicit for reviewers.
- Kubernetes manifests: deferred by scope.
