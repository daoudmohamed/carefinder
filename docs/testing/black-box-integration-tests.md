# Black-Box Integration Testing

This document records the planned testing strategy for feature
`002-black-box-integration-tests`. It is intentionally limited to testing
guidance and does not add test implementation.

## Test Levels

### Level 1: Per-Service Integration Tests

Per-service tests live in each service module and use `@QuarkusTest`.

Planned service suites:

- `apps:practitioner-api`: registration, PostgreSQL persistence, Kafka
  publication, and producer contract validation.
- `apps:practitioner-indexer`: Kafka consumption, Elasticsearch projection,
  durable idempotency, aggregate version protection, and consumer contract
  validation.
- `apps:practitioner-search-api`: search filters, pagination, projection status,
  and unknown projection handling.

Infrastructure must be real. Use Quarkus Dev Services where appropriate or
explicit Testcontainers when lifecycle control, inspection, or restart behavior
is required.

### Level 2: Full Platform E2E

Full-platform tests live in a dedicated `e2e-tests` module. The module
orchestrates PostgreSQL, Kafka-compatible broker, Elasticsearch, and the three
CareFinder applications.

Final acceptance assertions are made through HTTP APIs:

1. Register a practitioner through `practitioner-api`.
2. Poll projection status through `practitioner-search-api`.
3. Search for the practitioner through `practitioner-search-api`.

## Required Libraries

- REST Assured for HTTP assertions.
- Awaitility for bounded eventual consistency.
- Testcontainers for deterministic infrastructure and platform orchestration.
- JSON schema validation for Kafka producer and consumer contract tests.

WireMock is reserved for external HTTP services and is not used in this MVP.

## CI Guidance

CI must provide Docker access for Testcontainers. The recommended pipeline shape
is:

1. Compile all modules.
2. Run per-service tests.
3. Package runnable Quarkus applications.
4. Run packaged smoke tests.
5. Run `e2e-tests` after service artifacts are available.

E2E failures must expose enough diagnostics to identify whether registration,
persistence, event publication, event consumption, projection, or search
discovery failed.

## Failure Diagnostics

Asynchronous failures should report:

- service;
- endpoint;
- practitionerId;
- eventId;
- aggregateVersion;
- last observed HTTP response;
- last observed Elasticsearch state when diagnostics require it.

Tests must not use `Thread.sleep`. Every eventual consistency assertion must use
Awaitility with a bounded timeout and explicit success condition.
