# Implementation Plan: Black-Box Integration Tests

**Branch**: `002-black-box-integration-tests` | **Date**: 2026-05-31 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/002-black-box-integration-tests/spec.md`

## Summary

Add a second verification layer for CareFinder that proves the running platform
works from the outside. The feature adds per-service `@QuarkusTest` integration
tests for each service boundary and a dedicated `e2e-tests` module that
orchestrates PostgreSQL, Kafka, Elasticsearch, `practitioner-api`,
`practitioner-indexer`, and `practitioner-search-api`, then verifies the
registration-to-search path through HTTP APIs with REST Assured and Awaitility.

No production behavior changes are planned. The implementation focuses on test
architecture, deterministic real-infrastructure orchestration, schema
validation, readable asynchronous diagnostics, ADR documentation, and CI/runbook
guidance. WireMock is excluded because the MVP has no external HTTP dependency.

## Technical Context

**Language/Version**: Java 21, Kotlin

**Primary Dependencies**: Quarkus native APIs, Gradle Kotlin DSL, JUnit 5,
REST Assured, Awaitility, Testcontainers, JSON schema validator

**Storage**: PostgreSQL remains the practitioner source of truth;
Elasticsearch remains the asynchronous practitioner projection; Kafka-compatible
broker carries `PractitionerCreated` events

**Testing**: Level 1 per-service `@QuarkusTest` integration tests; packaged
smoke tests with `@QuarkusIntegrationTest`; Level 2 black-box end-to-end tests
in `e2e-tests`; no mocked PostgreSQL, Kafka, Elasticsearch, or internal
CareFinder services

**Target Platform**: Local and CI JVM test execution with reproducible
infrastructure via Testcontainers or Quarkus Dev Services

**Project Type**: Kotlin/Quarkus multi-module monorepo

**Performance Goals**: Tests should optimize for determinism and clear
diagnostics over throughput. End-to-end propagation assertions must complete
within bounded Awaitility timeouts defined by the test harness.

**Constraints**: No `Thread.sleep`; all asynchronous assertions use Awaitility;
test data is unique per test; tests are order-independent; WireMock is not
introduced; no Schema Registry, retries, dead-letter queues, Kubernetes tests,
frontend tests, browser tests, performance tests, or chaos tests.

**Scale/Scope**: Covers three existing services plus one dedicated test module:
`apps:practitioner-api`, `apps:practitioner-indexer`,
`apps:practitioner-search-api`, and new `e2e-tests`.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- Kotlin/Quarkus: PASS. The plan uses Java 21, Kotlin, Gradle Kotlin DSL,
  Quarkus test APIs, and no Spring compatibility annotations.
- Hexagonal boundaries: PASS. The feature adds tests around existing service
  ports/adapters and does not move domain logic into framework APIs.
- Data authority: PASS. PostgreSQL remains authoritative; Elasticsearch is
  verified only as a projection.
- Kafka contracts: PASS. Producer and consumer contract tests validate the
  documented `PractitionerCreated` envelope and payload schema.
- Contract artifacts: PASS. Existing Kafka schema remains the shared contract;
  this feature adds test-scenario contracts under this feature's `contracts/`.
- Idempotency: PASS. Indexer tests cover duplicate delivery, restart-safe
  duplicate delivery, durable processed-event records, and stale version
  rejection.
- Testing: PASS. Each required user story maps to independently runnable
  integration/E2E coverage using real infrastructure.
- Local infrastructure: PASS. Testcontainers is preferred for lifecycle control;
  Quarkus Dev Services remain acceptable for per-service tests where equivalent.
- Service operations: PASS. Tests target existing HTTP APIs and health/readiness
  boundaries where needed.
- Scope control: PASS. Authentication, Kubernetes, tracing dashboards, Outbox
  Pattern, retries, dead-letter queues, advanced search, Schema Registry,
  frontend, browser, performance, and chaos testing remain deferred.
- Service boundaries: PASS. The feature keeps the existing three-app vertical
  slice and adds only a test module.
- Projection flow: PASS. The end-to-end flow observes Kafka-driven projection;
  no polling/reindex/direct-write production behavior is introduced.
- ADRs: PASS. ADR-005 will document the black-box integration testing strategy.

## Project Structure

### Documentation (this feature)

```text
specs/002-black-box-integration-tests/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── black-box-test-scenarios.md
└── tasks.md                    # Created by /speckit-tasks, not this command
```

### Source Code (repository root)

```text
apps/practitioner-api/
├── build.gradle.kts
└── src/test/kotlin/com/carefinder/practitioner/api/integration/
    ├── PractitionerRegistrationIT.kt
    ├── PractitionerEventPublicationIT.kt
    ├── PractitionerProducerContractIT.kt
    └── PractitionerApiSmokeIT.kt

apps/practitioner-indexer/
├── build.gradle.kts
└── src/test/kotlin/com/carefinder/practitioner/indexer/integration/
    ├── PractitionerIndexingIT.kt
    ├── DurableIdempotencyIT.kt
    ├── AggregateVersionProtectionIT.kt
    ├── PractitionerConsumerContractIT.kt
    └── PractitionerIndexerSmokeIT.kt

apps/practitioner-search-api/
├── build.gradle.kts
└── src/test/kotlin/com/carefinder/practitioner/search/integration/
    ├── PractitionerSearchIT.kt
    ├── PractitionerProjectionStatusIT.kt
    ├── PractitionerSearchPaginationIT.kt
    └── PractitionerSearchApiSmokeIT.kt

e2e-tests/
├── build.gradle.kts
└── src/test/kotlin/com/carefinder/e2e/
    ├── PractitionerRegistrationToSearchE2E.kt
    └── support/
        ├── CareFinderPlatform.kt
        ├── CareFinderHttpClient.kt
        ├── Diagnostics.kt
        └── TestData.kt

docs/adr/
└── 0005-black-box-integration-testing-strategy.md
```

**Structure Decision**: Keep per-service tests inside the service module they
verify so they can use `@QuarkusTest` and service-local test resources. Add a
separate root-level `e2e-tests` Gradle module for full-platform orchestration so
multi-service lifecycle, ports, logs, and diagnostics do not leak into any
production service module.

## Phase 0 Research

Research is captured in [research.md](research.md). Key decisions:

- Use `@QuarkusTest` for per-service integration tests.
- Use `@QuarkusIntegrationTest` only for packaged smoke coverage.
- Use a dedicated `e2e-tests` module with Testcontainers orchestration for the
  complete distributed-system test.
- Use REST Assured for HTTP assertions and Awaitility for bounded eventual
  consistency.
- Use Testcontainers or Quarkus Dev Services for PostgreSQL, Kafka-compatible
  broker, and Elasticsearch.
- Do not introduce WireMock in this MVP.

## Phase 1 Design

Design artifacts:

- [data-model.md](data-model.md): test fixtures, event evidence, projection
  evidence, polling windows, and diagnostics model.
- [contracts/black-box-test-scenarios.md](contracts/black-box-test-scenarios.md):
  externally observable test scenario contract and diagnostics expectations.
- [quickstart.md](quickstart.md): reviewer/CI runbook for per-service and
  full-platform verification.
- [docs/adr/0005-black-box-integration-testing-strategy.md](../../docs/adr/0005-black-box-integration-testing-strategy.md):
  architectural decision record for the testing strategy.

## Test Matrix

| Module | Test file | Verifies |
|--------|-----------|----------|
| `apps:practitioner-api` | `PractitionerRegistrationIT.kt` | POST `/admin/practitioners`, HTTP 201, response payload, PostgreSQL persistence |
| `apps:practitioner-api` | `PractitionerEventPublicationIT.kt` | PractitionerCreated event is published to Kafka |
| `apps:practitioner-api` | `PractitionerProducerContractIT.kt` | Published event conforms to `contracts/kafka/practitioner-created-event.schema.json` |
| `apps:practitioner-api` | `PractitionerApiSmokeIT.kt` | Packaged `@QuarkusIntegrationTest` verifies runnable API artifact over HTTP |
| `apps:practitioner-indexer` | `PractitionerIndexingIT.kt` | Valid Kafka event creates Elasticsearch projection and processed-event record |
| `apps:practitioner-indexer` | `DurableIdempotencyIT.kt` | Duplicate delivery is safe, including after indexer restart |
| `apps:practitioner-indexer` | `AggregateVersionProtectionIT.kt` | Older `aggregateVersion` cannot overwrite newer projection |
| `apps:practitioner-indexer` | `PractitionerConsumerContractIT.kt` | Valid event deserializes; invalid schema is rejected; consumer contract stays compatible |
| `apps:practitioner-indexer` | `PractitionerIndexerSmokeIT.kt` | Packaged `@QuarkusIntegrationTest` verifies runnable indexer artifact over HTTP health |
| `apps:practitioner-search-api` | `PractitionerSearchIT.kt` | Search by specialty, city, and both |
| `apps:practitioner-search-api` | `PractitionerProjectionStatusIT.kt` | Projection admin endpoint reads Elasticsearch and returns 404 for unknown projection |
| `apps:practitioner-search-api` | `PractitionerSearchPaginationIT.kt` | Pagination metadata and page boundaries |
| `apps:practitioner-search-api` | `PractitionerSearchApiSmokeIT.kt` | Packaged `@QuarkusIntegrationTest` verifies runnable search artifact over HTTP |
| `e2e-tests` | `PractitionerRegistrationToSearchE2E.kt` | Complete registration-to-search flow through HTTP final assertions |

## Diagnostic Requirements

When asynchronous propagation fails, failure messages must include the relevant:

- service name;
- endpoint;
- practitionerId;
- eventId;
- aggregateVersion;
- last observed HTTP response;
- last observed Elasticsearch projection or processed-event state when
  diagnostics require infrastructure inspection.

## Documentation Plan

- ADR-005 created for the black-box integration testing strategy.
- `README.md` updated with the planned black-box verification layer and active
  feature link.
- Testing documentation and CI guidance added at
  `docs/testing/black-box-integration-tests.md`.
- Keep feature quickstart current as the planning runbook.

## Post-Design Constitution Check

- Kotlin/Quarkus: PASS. No Spring APIs or compatibility annotations are planned.
- Hexagonal boundaries: PASS. Tests exercise service boundaries and adapters;
  production domain code remains framework-independent.
- Data authority: PASS. PostgreSQL is verified as source of truth; Elasticsearch
  is verified as projection.
- Kafka contracts: PASS. Contract validation uses the shared schema file.
- Contract artifacts: PASS. Feature-level scenario contract added.
- Idempotency: PASS. Required idempotency and version-ordering tests are planned.
- Testing: PASS. Required per-service and E2E coverage is explicit.
- Local infrastructure: PASS. Testcontainers and Quarkus Dev Services provide
  reproducible infrastructure.
- Service operations: PASS. HTTP/health readiness are used only as observable
  service boundaries.
- Scope control: PASS. Deferred features remain excluded.
- Service boundaries: PASS. Only a dedicated test module is added.
- Projection flow: PASS. No production reindex or direct-write shortcut is
  introduced.
- ADRs: PASS. ADR-005 is created.

## Complexity Tracking

No constitutional violations are required for this plan.
