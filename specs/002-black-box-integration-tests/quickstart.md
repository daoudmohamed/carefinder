# Quickstart: Black-Box Integration Tests

This runbook describes the intended reviewer workflow for the planned test
feature. It is a planning artifact; exact Gradle task names may be finalized
during implementation.

## Prerequisites

- Java 21
- Docker runtime available to Testcontainers
- Network access for first-time dependency resolution

## Per-Service Integration Tests

Per-service tests run in each application module with `@QuarkusTest` and real
infrastructure supplied by Quarkus Dev Services or explicit Testcontainers.

Planned commands:

```bash
./gradlew :apps:practitioner-api:test
./gradlew :apps:practitioner-indexer:test
./gradlew :apps:practitioner-search-api:test
```

Expected coverage:

- registration HTTP behavior, PostgreSQL persistence, Kafka publication, and
  producer schema validation;
- indexer projection, durable idempotency, restart duplicate safety, aggregate
  version protection, and consumer schema validation;
- search filters, pagination, projection lookup, and 404 handling.

## Packaged Smoke Tests

Packaged smoke tests use `@QuarkusIntegrationTest` to verify runnable service
artifacts through HTTP.

Planned command shape:

```bash
./gradlew quarkusIntTest
```

## Full Platform E2E

The dedicated `e2e-tests` module starts real infrastructure and all three
CareFinder applications, then verifies the registration-to-search flow through
HTTP final assertions.

Planned command:

```bash
./gradlew :e2e-tests:test
```

Expected scenario:

1. `POST /admin/practitioners` to `practitioner-api`.
2. Assert HTTP 201 and retain `practitionerId`.
3. Poll `GET /admin/projections/practitioners/{id}` on
   `practitioner-search-api` with Awaitility.
4. Call `GET /practitioners/search?specialty=CARDIOLOGY&city=PARIS`.
5. Assert the registered practitioner appears in the response.

## Failure Diagnostics

When asynchronous propagation fails, the test output should include:

- service;
- endpoint;
- practitionerId;
- eventId;
- aggregateVersion;
- last observed HTTP response;
- last observed Elasticsearch projection or processed-event state when useful.

## CI Guidance

CI must provide Docker access for Testcontainers. The E2E module should run
after service artifacts are built so the harness can start the packaged
applications deterministically. Tests must not depend on execution order and
must use unique practitioner identifiers.
