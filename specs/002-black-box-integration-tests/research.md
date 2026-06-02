# Research: Black-Box Integration Tests

## Decision: Use `@QuarkusTest` for per-service integration tests

**Rationale**: `@QuarkusTest` starts the target Quarkus application in the test
JVM and integrates cleanly with Quarkus Dev Services and service-local test
resources. It is the right fit for validating a single service boundary with
real PostgreSQL, Kafka, or Elasticsearch while keeping lifecycle and
configuration close to the service under test.

**Alternatives considered**:
- Plain JUnit plus manual app startup: more lifecycle code and less alignment
  with Quarkus test facilities.
- Mocking infrastructure adapters: rejected because the feature requires real
  infrastructure and black-box behavior.

## Decision: Use `@QuarkusIntegrationTest` for packaged smoke tests

**Rationale**: Packaged smoke tests should verify runnable service artifacts
through HTTP after the application is packaged. `@QuarkusIntegrationTest`
matches this goal without replacing the deeper per-service integration tests.

**Alternatives considered**:
- Use only `@QuarkusTest`: insufficient for packaged artifact confidence.
- Make all tests packaged integration tests: slower feedback and unnecessary for
  most service-level assertions.

## Decision: Add a dedicated `e2e-tests` module for full-platform verification

**Rationale**: Multi-service orchestration has different concerns from
service-local tests: infrastructure lifecycle, app startup, port allocation,
log capture, cross-service diagnostics, and cleanup. A dedicated Gradle module
keeps those concerns isolated and prevents E2E support code from entering
production modules.

**Alternatives considered**:
- Put E2E tests in one service module: creates misleading ownership and couples
  that service to platform orchestration.
- Use only Docker Compose manually: useful for local demos but less deterministic
  for CI-managed startup and cleanup.

## Decision: Prefer Testcontainers for E2E orchestration

**Rationale**: Testcontainers gives the test harness deterministic lifecycle,
networking, cleanup, logs, and CI portability for PostgreSQL, Kafka-compatible
broker, Elasticsearch, and app containers. Docker Compose can remain useful for
manual development, but the automated E2E path should prefer Testcontainers.

**Alternatives considered**:
- Docker Compose managed by shell scripts: more external state and less precise
  cleanup from the JUnit lifecycle.
- Reusing developer-running services: fast locally but not reproducible.

## Decision: Use Quarkus Dev Services or explicit Testcontainers for per-service tests

**Rationale**: Quarkus Dev Services are concise and aligned with Quarkus for
common dependencies. Explicit Testcontainers are preferred when tests need
broker inspection, index cleanup, restart behavior, or lifecycle control that
Dev Services does not expose clearly.

**Alternatives considered**:
- Always explicit Testcontainers: more boilerplate where Quarkus Dev Services
  already provide equivalent real infrastructure behavior.
- Always Dev Services: insufficient for tests that need controlled restarts or
  direct infrastructure diagnostics.

## Decision: Use REST Assured for HTTP assertions

**Rationale**: REST Assured is the established Java/Kotlin test client for HTTP
API assertions and integrates well with JUnit 5 and Quarkus tests. It keeps
final E2E assertions at the HTTP boundary as required.

**Alternatives considered**:
- JDK HTTP client: lower-level and more verbose for JSON assertions.
- Quarkus-specific REST client: useful for typed clients but less black-box than
  raw HTTP assertions.

## Decision: Use Awaitility for bounded eventual consistency

**Rationale**: Awaitility expresses polling conditions with explicit timeout and
interval policies, avoiding arbitrary fixed sleeps while preserving readable
failure messages. It directly matches the asynchronous Kafka-to-Elasticsearch
projection behavior.

**Alternatives considered**:
- `Thread.sleep`: rejected because fixed sleeps are flaky and explicitly out of
  scope.
- Custom polling loops: more code and weaker diagnostics than Awaitility.

## Decision: Use JSON schema validation for producer and consumer contracts

**Rationale**: The shared `contracts/kafka/practitioner-created-event.schema.json`
is the version-controlled contract between producer and consumer. JSON schema
validation verifies producer output, consumer compatibility, valid
deserialization, and explicit rejection of invalid events without introducing a
Schema Registry.

**Alternatives considered**:
- Schema Registry: explicitly deferred from the MVP.
- Ad hoc JSON assertions only: weaker compatibility guarantee and easier to
  drift from the documented contract.

## Decision: Do not introduce WireMock

**Rationale**: The MVP has no external HTTP dependency. WireMock is reserved for
future external HTTP services and must not be used to replace internal
CareFinder services or infrastructure.

**Alternatives considered**:
- WireMock internal services: rejected because it violates black-box platform
  verification.
- Add placeholder WireMock support: unnecessary dependency and scope creep.
