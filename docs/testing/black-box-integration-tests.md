# Black-Box Integration Testing

This document records the testing strategy for feature
`002-black-box-integration-tests`.

## Test Levels

### Level 1: Per-Service Integration Tests

Per-service tests live in each service module and use `@QuarkusTest`.

Service suites:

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

Run the service suites with:

```bash
./gradlew :apps:practitioner-api:test --tests '*PractitionerRegistrationIT' --tests '*PractitionerEventPublicationIT' --tests '*PractitionerProducerContractIT'
./gradlew :apps:practitioner-indexer:test --tests '*PractitionerIndexingIT' --tests '*DurableIdempotencyIT' --tests '*AggregateVersionProtectionIT' --tests '*PractitionerConsumerContractIT'
./gradlew :apps:practitioner-search-api:test --tests '*PractitionerSearchIT' --tests '*PractitionerProjectionStatusIT' --tests '*PractitionerSearchPaginationIT'
```

### Level 2: Full Platform E2E

Full-platform tests live in a dedicated `e2e-tests` module. The module
orchestrates PostgreSQL, Kafka-compatible broker, Elasticsearch, and the three
CareFinder applications.

Final acceptance assertions are made through HTTP APIs:

1. Register a practitioner through `practitioner-api`.
2. Poll projection status through `practitioner-search-api`.
3. Search for the practitioner through `practitioner-search-api`.

Run the full-platform suite with:

```bash
./gradlew :e2e-tests:test --tests '*PractitionerRegistrationToSearchE2E'
```

Run packaged smoke tests with:

```bash
./gradlew :apps:practitioner-api:quarkusIntTest --tests '*PractitionerApiSmokeIT'
./gradlew :apps:practitioner-indexer:quarkusIntTest --tests '*PractitionerIndexerSmokeIT'
./gradlew :apps:practitioner-search-api:quarkusIntTest --tests '*PractitionerSearchApiSmokeIT'
```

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

The GitHub Actions workflow `.github/workflows/black-box-integration-tests.yml`
uses job-level `timeout-minutes`, Docker-backed Testcontainers, and publishes
Gradle/JUnit test reports from `build/test-results` and `build/reports/tests`.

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

## Troubleshooting

### Docker and Testcontainers

Ensure Docker is running and available to the Gradle process. Testcontainers
requires access to the Docker socket and may pull PostgreSQL, Kafka, and
Elasticsearch images during the first run.

### Port Collisions

The E2E harness starts packaged services on deterministic local ports. If an E2E
run fails during readiness, check whether another process is using the expected
ports before rerunning.

### Elasticsearch Readiness

Elasticsearch startup is the slowest part of the suite. The tests configure a
bounded startup timeout and reduced heap; CI runners still need enough memory
for the container to become healthy.

### Kafka Propagation

Kafka topics may be auto-created during tests, so transient
`UNKNOWN_TOPIC_OR_PARTITION` messages can appear during startup. Treat them as
actionable only when Awaitility times out waiting for projection or search
visibility.

### Awaitility Timeouts

Awaitility failures include the last observed HTTP or Elasticsearch state where
available. Use those diagnostics to determine whether the failure occurred at
registration, event publication, event consumption, projection update, or search
discovery.
