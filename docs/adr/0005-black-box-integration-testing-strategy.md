# ADR 0005: Black-Box Integration Testing Strategy

## Status

Accepted

## Context

CareFinder must be verifiable as a running distributed system. A reviewer needs
to demonstrate that practitioner registration persists source-of-truth data,
emits a Kafka event, is consumed by the indexer, updates the Elasticsearch
projection, and becomes searchable through the public search API.

Unit tests and adapter integration tests are necessary but insufficient for this
external reviewer workflow. The platform also needs black-box tests that use
real HTTP calls and real infrastructure.

## Decision

Use two testing levels:

1. Per-service integration tests live in the service modules and use
   `@QuarkusTest`. They start the target Quarkus application with real
   infrastructure through Quarkus Dev Services or explicit Testcontainers.
2. Full-platform end-to-end tests live in a dedicated `e2e-tests` module. They
   orchestrate PostgreSQL, Kafka-compatible broker, Elasticsearch,
   `practitioner-api`, `practitioner-indexer`, and `practitioner-search-api`.
   Final acceptance assertions are made through HTTP APIs.

Use REST Assured for HTTP assertions and Awaitility for all eventual consistency
checks. Use Testcontainers where deterministic startup, cleanup, restart
behavior, logs, and CI execution matter.

Run the implemented suites with:

- `./gradlew :apps:practitioner-api:test --tests '*PractitionerRegistrationIT' --tests '*PractitionerEventPublicationIT' --tests '*PractitionerProducerContractIT'`
- `./gradlew :apps:practitioner-indexer:test --tests '*PractitionerIndexingIT' --tests '*DurableIdempotencyIT' --tests '*AggregateVersionProtectionIT' --tests '*PractitionerConsumerContractIT'`
- `./gradlew :apps:practitioner-search-api:test --tests '*PractitionerSearchIT' --tests '*PractitionerProjectionStatusIT' --tests '*PractitionerSearchPaginationIT'`
- `./gradlew :e2e-tests:test --tests '*PractitionerRegistrationToSearchE2E'`

Use the real shared Kafka JSON schema for producer and consumer contract tests.
Do not introduce a Schema Registry in this MVP.

Do not mock PostgreSQL, Kafka, Elasticsearch, or internal CareFinder services.
WireMock is reserved for future external HTTP dependencies outside the
CareFinder platform and is not introduced while the MVP has no such dependency.

## Consequences

- Reviewers can validate the system from outside the service boundaries.
- Tests cover both service-local evidence and complete distributed behavior.
- Asynchronous propagation is less flaky because Awaitility uses bounded polling
  instead of fixed sleeps.
- Test execution requires Docker-compatible infrastructure for Testcontainers.
- E2E tests will be slower than unit or service-local tests, so they are kept in
  a dedicated module and can be scheduled separately in CI.
- No production service is allowed to depend on the E2E orchestration code.
- CI must provide Docker access, bounded job timeouts, and test report artifacts
  for per-service, packaged smoke, and E2E jobs.
