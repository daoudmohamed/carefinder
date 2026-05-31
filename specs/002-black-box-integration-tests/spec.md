# Feature Specification: Black-Box Integration Tests

**Feature Branch**: `002-black-box-integration-tests`

**Created**: 2026-05-31

**Status**: Draft

**Input**: User description: "Create a new feature specification named 002-black-box-integration-tests. The goal is to validate the CareFinder platform using real HTTP calls and real infrastructure. The CareFinder platform must be verifiable from the outside as a running distributed system. A reviewer must be able to demonstrate that a practitioner can be registered through an HTTP API, persisted, emitted as an asynchronous event, consumed by the indexer, projected into search, and found through the search API. Verification must use black-box integration tests with real PostgreSQL, Kafka-compatible broker, and Elasticsearch. Do not mock internal services or infrastructure. Use WireMock only for external HTTP dependencies; the MVP has no external HTTP dependency, so WireMock must not be introduced yet. Use bounded polling for eventual consistency and no arbitrary fixed sleeps. Include practitioner-api, practitioner-indexer, practitioner-search-api, and complete platform test categories. Out of scope: frontend tests, browser tests, Kubernetes deployment tests, performance tests, chaos tests, Schema Registry, retry strategy, dead-letter queues, WireMock scenarios, and external specialty-reference-api. Stop after generating the specification."

## Clarifications

### Session 2026-05-31

- Q: Which test harness and infrastructure choices govern each black-box test category? -> A: Per-service tests use `@QuarkusTest`; packaged smoke tests use `@QuarkusIntegrationTest`; multi-service end-to-end tests live in a dedicated `e2e-tests` module orchestrated with Testcontainers; HTTP calls use REST Assured; eventual consistency uses Awaitility with bounded timeouts; PostgreSQL, Kafka-compatible broker, and Elasticsearch use Testcontainers or Quarkus Dev Services; WireMock remains limited to external HTTP services and is not used in this MVP.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Verify Complete Platform End to End (Priority: P1)

A reviewer verifies the complete running CareFinder platform as a distributed
system by registering a practitioner and observing eventual search discovery
through HTTP APIs.

**Why this priority**: This is the primary business demonstration that the
platform works from the outside, across service and infrastructure boundaries.

**Independent Test**: Start all CareFinder services with real infrastructure,
register a practitioner through HTTP, poll the projection administration HTTP
endpoint until the projection is visible, and search for the practitioner
through the public search HTTP API.

**Required Test Coverage**: Complete black-box platform integration test using
real HTTP calls against all running CareFinder services and real PostgreSQL,
Kafka-compatible broker, and Elasticsearch. The multi-service end-to-end tests
live in a dedicated `e2e-tests` module and orchestrate the platform with
Testcontainers.

**Acceptance Scenarios**:

1. **Given** the complete CareFinder platform is running, **When** a reviewer
   posts a valid practitioner with specialty `CARDIOLOGY` and city `PARIS` to
   the practitioner administration HTTP endpoint, **Then** the response is HTTP
   201 and includes the practitionerId.
2. **Given** a practitionerId was returned, **When** the reviewer polls the
   projection administration HTTP endpoint for that practitionerId using bounded
   polling, **Then** the endpoint eventually returns HTTP 200 within the allowed
   consistency window.
3. **Given** the projection is visible, **When** the reviewer calls the search
   HTTP endpoint with specialty `CARDIOLOGY` and city `PARIS`, **Then** the
   registered practitioner appears in the HTTP response.
4. **Given** the complete platform test finishes, **When** final behavioral
   assertions are evaluated, **Then** those assertions are based on HTTP API
   responses rather than internal implementation details.

---

### User Story 2 - Verify Practitioner Registration Externally (Priority: P2)

A reviewer verifies from outside the running platform that practitioner
registration works through the practitioner administration HTTP API and produces
the expected persistent and event-driven side effects.

**Why this priority**: Registration is the entry point for the platform. If this
cannot be verified as a black-box flow, the rest of the distributed slice cannot
be trusted.

**Independent Test**: Start the practitioner registration service with real
supporting infrastructure, submit a practitioner registration through HTTP, and
verify the HTTP response, persistence evidence, and emitted practitioner event.

**Required Test Coverage**: Black-box practitioner-api integration tests using
real HTTP calls, real PostgreSQL, a real Kafka-compatible broker, and the shared
PractitionerCreated event schema. Per-service tests use `@QuarkusTest`, while
packaged smoke coverage uses `@QuarkusIntegrationTest`.

**Acceptance Scenarios**:

1. **Given** the practitioner registration service and required infrastructure
   are running, **When** a valid practitioner registration is submitted through
   the administration HTTP endpoint, **Then** the service returns HTTP 201.
2. **Given** a practitioner registration returns HTTP 201, **When** the response
   payload is inspected, **Then** it contains the generated or accepted
   practitioner identifier needed for later verification steps.
3. **Given** registration succeeds, **When** the persisted practitioner is
   checked through an allowed verification mechanism, **Then** the practitioner
   is present in the source-of-truth practitioner store with the submitted
   public directory attributes.
4. **Given** registration succeeds, **When** emitted practitioner events are
   observed from the real message broker, **Then** a PractitionerCreated event is
   present.
5. **Given** a PractitionerCreated event is observed, **When** the event payload
   and envelope are validated, **Then** it conforms to
   `contracts/kafka/practitioner-created-event.schema.json`.

---

### User Story 3 - Verify Indexer Projection Behavior (Priority: P3)

A reviewer verifies that the indexing service behaves correctly as a black-box
consumer of practitioner events and a maintainer of the search projection.

**Why this priority**: The platform relies on asynchronous projection. The
indexer must be demonstrably reliable under duplicate delivery, restart, stale
version, and invalid-event scenarios.

**Independent Test**: Start the indexer with a real message broker and real
search projection store, publish practitioner events to the broker, and verify
projection and processed-event outcomes through externally observable state.

**Required Test Coverage**: Black-box practitioner-indexer integration tests
using a real Kafka-compatible broker, real Elasticsearch, shared event schema
validation, duplicate delivery checks, restart-safe idempotency checks, stale
version checks, and invalid-event rejection checks. Per-service tests use
`@QuarkusTest`, while packaged smoke coverage uses `@QuarkusIntegrationTest`.

**Acceptance Scenarios**:

1. **Given** the indexer and required infrastructure are running, **When** a
   valid PractitionerCreated event is published to the real broker, **Then** a
   practitioner projection is created in the search projection store.
2. **Given** a valid event is processed, **When** processed event records are
   inspected, **Then** `processed-practitioner-events` contains a durable record
   keyed by that eventId.
3. **Given** the same valid event is delivered more than once, **When** the
   projection is inspected after bounded polling, **Then** duplicate delivery
   does not create duplicate search results or corrupt projected fields.
4. **Given** an event was already processed, **When** the indexer is restarted
   and the same event is delivered again, **Then** the duplicate remains safe and
   the durable processed-event record prevents projection corruption.
5. **Given** a newer aggregate version has already been projected, **When** an
   older aggregate version is delivered later, **Then** the older event does not
   overwrite the newer projection.
6. **Given** an invalid practitioner event is published, **When** the indexer
   consumes it, **Then** the event is rejected explicitly and no valid
   practitioner projection is created from it.
7. **Given** the shared PractitionerCreated event schema exists, **When** the
   consumer contract is validated, **Then** the indexer remains compatible with
   that schema.

---

### User Story 4 - Verify Search API Externally (Priority: P4)

A reviewer verifies that the search API returns only matching projected
practitioners and exposes the projection lookup needed for platform
demonstration.

**Why this priority**: Search is the user-facing outcome of the CareFinder
vertical slice and must be verifiable without relying on internal service calls.

**Independent Test**: Start the search service with real projection
infrastructure, prepare known practitioner projections, and call the public and
admin HTTP endpoints from outside the service.

**Required Test Coverage**: Black-box practitioner-search-api integration tests
using real HTTP calls and real Elasticsearch, covering specialty search, city
search, combined filters, pagination, projection lookup, and unknown projection
handling. Per-service tests use `@QuarkusTest`, while packaged smoke coverage
uses `@QuarkusIntegrationTest`.

**Acceptance Scenarios**:

1. **Given** projected practitioners exist across specialties, **When** a
   reviewer searches by specialty, **Then** the HTTP response contains only
   matching practitioners.
2. **Given** projected practitioners exist across cities, **When** a reviewer
   searches by city, **Then** the HTTP response contains only matching
   practitioners.
3. **Given** projected practitioners exist across specialties and cities,
   **When** a reviewer searches by specialty and city together, **Then** the HTTP
   response contains only practitioners matching both filters.
4. **Given** more matching practitioners exist than the requested page size,
   **When** a reviewer requests a page of results, **Then** the HTTP response
   contains only that page and enough pagination information to determine
   whether more results exist.
5. **Given** a known practitioner projection exists, **When** a reviewer calls
   the projection administration endpoint by practitioner identifier, **Then**
   the response is HTTP 200 and reflects the projection stored in the search
   projection store.
6. **Given** no projection exists for a practitioner identifier, **When** a
   reviewer calls the projection administration endpoint, **Then** the response
   is HTTP 404.

---

### Edge Cases

- The platform takes longer than the allowed consistency window to project a
  registered practitioner.
- A service starts but its health endpoint does not become ready before the test
  timeout.
- A duplicate event is delivered before and after an indexer restart.
- An older event version arrives after a newer projection exists.
- A malformed event is published to the broker.
- Search returns no matching practitioners for a valid filter.
- Projection lookup is requested for an unknown practitioner identifier.
- Infrastructure is unavailable or becomes unhealthy during setup.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The test suite MUST verify practitioner registration through a
  real HTTP call to the running practitioner administration service.
- **FR-002**: The registration verification MUST assert HTTP 201 for a valid
  practitioner registration request.
- **FR-003**: The registration verification MUST assert that the registration
  response contains the practitioner identifier required for later verification.
- **FR-004**: The registration verification MUST prove that the practitioner was
  persisted in the source-of-truth practitioner store.
- **FR-005**: The registration verification MUST prove that a PractitionerCreated
  event was published to the real message broker.
- **FR-006**: The published PractitionerCreated event MUST be validated against
  `contracts/kafka/practitioner-created-event.schema.json`.
- **FR-007**: The indexer verification MUST publish a valid PractitionerCreated
  event to the real broker and verify that a practitioner projection is created
  in the real search projection store.
- **FR-008**: The indexer verification MUST prove that
  `processed-practitioner-events` contains a durable eventId record after
  successful processing.
- **FR-009**: The indexer verification MUST prove duplicate delivery does not
  corrupt the projection.
- **FR-010**: The indexer verification MUST prove duplicate delivery remains
  safe after an indexer restart.
- **FR-011**: The indexer verification MUST prove an older aggregateVersion
  cannot overwrite a newer projection.
- **FR-012**: The indexer verification MUST prove invalid events are rejected
  explicitly and do not create valid practitioner projections.
- **FR-013**: The indexer verification MUST prove the consumer contract remains
  compatible with the shared PractitionerCreated JSON schema.
- **FR-014**: The search verification MUST call the running search service over
  HTTP and verify specialty-only search results.
- **FR-015**: The search verification MUST call the running search service over
  HTTP and verify city-only search results.
- **FR-016**: The search verification MUST call the running search service over
  HTTP and verify combined specialty and city search results.
- **FR-017**: The search verification MUST verify paginated search behavior from
  HTTP responses.
- **FR-018**: The search verification MUST verify that the projection
  administration endpoint reads the real search projection store directly.
- **FR-019**: The search verification MUST assert HTTP 404 for an unknown
  practitioner projection.
- **FR-020**: The complete platform verification MUST start the practitioner
  registration service, indexer service, search service, source-of-truth store,
  message broker, and search projection store.
- **FR-021**: The complete platform verification MUST register a practitioner,
  retain the returned practitionerId, poll for projection visibility, and search
  for the practitioner through HTTP APIs.
- **FR-022**: Final behavioral assertions in the complete platform verification
  MUST be made through HTTP API responses.
- **FR-023**: Technical assertions against infrastructure stores MAY be used only
  for diagnostics or category-specific infrastructure evidence, not as a
  replacement for final black-box behavior assertions.
- **FR-024**: Eventual consistency checks MUST use bounded polling with explicit
  timeout and success condition.
- **FR-025**: Tests MUST NOT use arbitrary fixed sleeps for eventual consistency.
- **FR-026**: Tests MUST NOT mock internal CareFinder services.
- **FR-027**: Tests MUST NOT mock PostgreSQL, the Kafka-compatible broker, or
  Elasticsearch.
- **FR-028**: WireMock MUST NOT be introduced in this MVP because the platform
  has no external HTTP dependency.
- **FR-029**: The test suite MUST expose enough failure information for a
  reviewer to identify whether registration, persistence, event publication,
  event consumption, projection, or search discovery failed.
- **FR-030**: Per-service integration tests MUST use `@QuarkusTest` against the
  relevant running service boundary and real infrastructure.
- **FR-031**: Packaged smoke tests MUST use `@QuarkusIntegrationTest` to verify
  runnable service artifacts through HTTP.
- **FR-032**: Multi-service end-to-end tests MUST live in a dedicated
  `e2e-tests` module and orchestrate the CareFinder services and infrastructure
  with Testcontainers.
- **FR-033**: HTTP assertions MUST use REST Assured.
- **FR-034**: Eventual consistency assertions MUST use Awaitility with bounded
  timeouts and explicit success conditions.
- **FR-035**: PostgreSQL, the Kafka-compatible broker, and Elasticsearch MUST be
  provided by Testcontainers or Quarkus Dev Services.
- **FR-036**: WireMock MAY be used only for external HTTP services outside the
  CareFinder platform and MUST NOT be added while the MVP has no external HTTP
  dependency.

### Scope Boundaries

- Frontend tests and browser tests are out of scope.
- Kubernetes deployment tests are out of scope.
- Performance tests and chaos tests are out of scope.
- Schema Registry, retry strategy, and dead-letter queues are out of scope.
- WireMock scenarios and external specialty-reference-api integration are out
  of scope.
- Authentication and authorization remain out of scope for this testing feature.
- Tests must validate the running platform from the outside and must not rely on
  mocking internal services or infrastructure.

### Key Entities *(include if feature involves data)*

- **Black-Box Integration Test**: A verification scenario that interacts with
  running CareFinder services through their external interfaces and observes
  externally visible outcomes.
- **Platform Test Environment**: The complete running set of CareFinder services
  and real supporting infrastructure required for distributed verification.
- **Practitioner Test Fixture**: Public practitioner directory data used to
  prove registration, projection, and search behavior.
- **Published Practitioner Event**: The externally observed PractitionerCreated
  event that links registration to asynchronous projection.
- **Projection Evidence**: Search projection visibility used to prove that the
  indexer consumed a practitioner event and updated the projection.
- **Bounded Polling Window**: A finite polling policy with a timeout and success
  condition used to handle eventual consistency without arbitrary sleeps.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A reviewer can run the complete black-box platform verification
  and observe practitioner registration, projection visibility, and search
  discovery in a single test run.
- **SC-002**: 100% of required practitioner-api scenarios have black-box tests
  that use real HTTP calls and real infrastructure.
- **SC-003**: 100% of required practitioner-indexer scenarios have tests that
  use a real broker and real search projection store.
- **SC-004**: 100% of required practitioner-search-api scenarios have black-box
  HTTP tests against a running service and real search projection store.
- **SC-005**: 100% of eventual consistency checks use bounded polling with a
  documented timeout and success condition.
- **SC-006**: 0 black-box tests use arbitrary fixed sleeps to wait for platform
  state changes.
- **SC-007**: 0 black-box tests mock internal CareFinder services or the required
  infrastructure stores.
- **SC-008**: Complete platform verification identifies the failing stage when
  registration, event publication, event consumption, projection, or search
  discovery does not complete.
- **SC-009**: The complete platform verification demonstrates successful search
  discovery for a practitioner registered with specialty `CARDIOLOGY` and city
  `PARIS`.

## Assumptions

- The black-box test environment can start or connect to all three CareFinder
  services and the required infrastructure for a single test run.
- A Kafka-compatible broker is acceptable when it preserves the behavior needed
  to publish and consume PractitionerCreated events.
- Category-specific tests may use infrastructure inspection for diagnostics or
  to prove infrastructure side effects, while final end-to-end behavioral
  assertions remain HTTP-based.
- The existing PractitionerCreated event schema is the source of truth for event
  contract validation.
- Eventual consistency timeout values will be selected during planning and must
  be long enough for local reviewer environments.
- Quarkus Dev Services are acceptable for per-service tests when they provide
  the same real infrastructure behavior as the corresponding Testcontainer.
