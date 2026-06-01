# Tasks: Black-Box Integration Tests

**Input**: Design documents from `specs/002-black-box-integration-tests/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/black-box-test-scenarios.md`, `quickstart.md`

**Tests**: Required. This feature exists to add black-box integration tests using real HTTP calls and real PostgreSQL, Kafka-compatible broker, and Elasticsearch infrastructure.

**Organization**: Tasks follow the requested phases while preserving user-story traceability: `[US1]` complete E2E, `[US2]` practitioner-api, `[US3]` practitioner-indexer, `[US4]` practitioner-search-api.

## Phase 1: Shared Testing Foundation

**Purpose**: Add shared test dependencies, fixtures, schema access, and diagnostics that block all service and E2E tests.

- [X] T001 Configure shared test dependency versions for REST Assured, Awaitility, Testcontainers JUnit Jupiter, PostgreSQL, Kafka-compatible broker, Elasticsearch, and JSON schema validator in `build.gradle.kts`; Depends: none; Verify: `./gradlew :apps:practitioner-api:dependencies --configuration testRuntimeClasspath`
- [X] T002 Configure per-service test dependencies in `apps/practitioner-api/build.gradle.kts`, `apps/practitioner-indexer/build.gradle.kts`, and `apps/practitioner-search-api/build.gradle.kts`; Depends: T001; Verify: `./gradlew :apps:practitioner-api:dependencies --configuration testRuntimeClasspath :apps:practitioner-indexer:dependencies --configuration testRuntimeClasspath :apps:practitioner-search-api:dependencies --configuration testRuntimeClasspath`
- [X] T003 [P] Add shared Awaitility timeout and polling constants in `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/support/AwaitilitySupport.kt`; Depends: T002; Verify: `./gradlew :apps:practitioner-api:compileTestKotlin`
- [X] T004 [P] Add shared Awaitility timeout and polling constants in `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/support/AwaitilitySupport.kt`; Depends: T002; Verify: `./gradlew :apps:practitioner-indexer:compileTestKotlin`
- [X] T005 [P] Add shared Awaitility timeout and polling constants in `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/support/AwaitilitySupport.kt`; Depends: T002; Verify: `./gradlew :apps:practitioner-search-api:compileTestKotlin`
- [X] T006 [P] Add REST Assured request/response helpers for practitioner-api tests in `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/support/RestAssuredSupport.kt`; Depends: T002; Verify: `./gradlew :apps:practitioner-api:compileTestKotlin`
- [X] T007 [P] Add REST Assured request/response helpers for practitioner-search-api tests in `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/support/RestAssuredSupport.kt`; Depends: T002; Verify: `./gradlew :apps:practitioner-search-api:compileTestKotlin`
- [X] T008 [P] Add reusable practitioner request builder and unique practitionerId/npi generation in `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/support/PractitionerTestData.kt`; Depends: T002; Verify: `./gradlew :apps:practitioner-api:compileTestKotlin`
- [X] T009 [P] Add reusable PractitionerCreated event builder with unique eventId and aggregateVersion controls in `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/support/PractitionerEventTestData.kt`; Depends: T002; Verify: `./gradlew :apps:practitioner-indexer:compileTestKotlin`
- [X] T010 [P] Add reusable Elasticsearch practitioner projection fixture builder in `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/support/ProjectionTestData.kt`; Depends: T002; Verify: `./gradlew :apps:practitioner-search-api:compileTestKotlin`
- [X] T011 Add Kafka schema access helper that loads `contracts/kafka/practitioner-created-event.schema.json` in `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/support/KafkaSchemaSupport.kt`; Depends: T001; Verify: `./gradlew :apps:practitioner-api:compileTestKotlin`
- [X] T012 Add Kafka schema access helper that loads `contracts/kafka/practitioner-created-event.schema.json` in `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/support/KafkaSchemaSupport.kt`; Depends: T001; Verify: `./gradlew :apps:practitioner-indexer:compileTestKotlin`
- [X] T013 [P] Add diagnostic helper for service, endpoint, practitionerId, eventId, aggregateVersion, last HTTP response, and PostgreSQL/Kafka evidence in `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/support/Diagnostics.kt`; Depends: T002; Verify: `./gradlew :apps:practitioner-api:compileTestKotlin`
- [X] T014 [P] Add diagnostic helper for Kafka topic, Elasticsearch index, expected document, eventId, aggregateVersion, and last Elasticsearch state in `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/support/Diagnostics.kt`; Depends: T002; Verify: `./gradlew :apps:practitioner-indexer:compileTestKotlin`
- [X] T015 [P] Add diagnostic helper for endpoint, query parameters, fixture id, last HTTP response, and last Elasticsearch fixture state in `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/support/Diagnostics.kt`; Depends: T002; Verify: `./gradlew :apps:practitioner-search-api:compileTestKotlin`

**Checkpoint**: Shared testing foundation compiles for all existing service modules.

---

## Phase 2: Practitioner API Integration Tests `[US2]`

**Goal**: Verify practitioner registration through HTTP, PostgreSQL persistence, Kafka publication, and producer schema compatibility.

**Independent Test**: `./gradlew :apps:practitioner-api:test --tests '*PractitionerRegistrationIT' --tests '*PractitionerEventPublicationIT' --tests '*PractitionerProducerContractIT'`

- [X] T016 [US2] Create `PractitionerRegistrationIT.kt` in `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerRegistrationIT.kt`; Module: `apps:practitioner-api`; Infrastructure: PostgreSQL Testcontainer or Quarkus Dev Services plus Kafka-compatible broker; Endpoint: `POST /admin/practitioners`; Assertion: HTTP 201 and response contains practitionerId; Expected class: `PractitionerRegistrationIT`; Depends: T003,T006,T008,T013; Verify: `./gradlew :apps:practitioner-api:test --tests '*PractitionerRegistrationIT'`
- [X] T017 [US2] Add PostgreSQL persistence verification to `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerRegistrationIT.kt`; Module: `apps:practitioner-api`; Infrastructure: PostgreSQL Testcontainer or Quarkus Dev Services; Endpoint: `POST /admin/practitioners`; Assertion: persisted practitioner row matches request public directory fields; Expected class: `PractitionerRegistrationIT`; Depends: T016; Verify: `./gradlew :apps:practitioner-api:test --tests '*PractitionerRegistrationIT'`
- [X] T018 [US2] Create `PractitionerEventPublicationIT.kt` in `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerEventPublicationIT.kt`; Module: `apps:practitioner-api`; Infrastructure: PostgreSQL plus real Kafka-compatible broker; Endpoint: `POST /admin/practitioners`; Assertion: a `PractitionerCreated` event is observed on the practitioner-created Kafka topic with aggregateId equal to practitionerId; Expected class: `PractitionerEventPublicationIT`; Depends: T008,T011,T013,T016; Verify: `./gradlew :apps:practitioner-api:test --tests '*PractitionerEventPublicationIT'`
- [X] T019 [US2] Add Kafka event observation helper usage in `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerEventPublicationIT.kt`; Module: `apps:practitioner-api`; Infrastructure: real Kafka-compatible broker; Endpoint: `POST /admin/practitioners`; Assertion: observed event includes eventId, eventType, aggregateId, aggregateVersion, occurredAt, schemaVersion, and payload; Expected class: `PractitionerEventPublicationIT`; Depends: T018; Verify: `./gradlew :apps:practitioner-api:test --tests '*PractitionerEventPublicationIT'`
- [X] T020 [US2] Create `PractitionerProducerContractIT.kt` in `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerProducerContractIT.kt`; Module: `apps:practitioner-api`; Infrastructure: real Kafka-compatible broker plus schema file access; Endpoint: `POST /admin/practitioners`; Assertion: published event validates against `contracts/kafka/practitioner-created-event.schema.json`; Expected class: `PractitionerProducerContractIT`; Depends: T011,T018; Verify: `./gradlew :apps:practitioner-api:test --tests '*PractitionerProducerContractIT'`
- [X] T021 [US2] Add invalid producer-contract regression assertion in `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerProducerContractIT.kt`; Module: `apps:practitioner-api`; Infrastructure: schema validator; Endpoint: `POST /admin/practitioners`; Assertion: schema validation fails if required envelope or payload fields are missing from captured event fixture; Expected class: `PractitionerProducerContractIT`; Depends: T020; Verify: `./gradlew :apps:practitioner-api:test --tests '*PractitionerProducerContractIT'`

**Checkpoint**: Practitioner API integration tests prove registration, persistence, publication, and producer contract behavior.

---

## Phase 3: Practitioner Indexer Integration Tests `[US3]`

**Goal**: Verify real Kafka consumption, Elasticsearch projection updates, durable idempotency, restart safety, aggregate version protection, and invalid event rejection.

**Independent Test**: `./gradlew :apps:practitioner-indexer:test --tests '*PractitionerIndexingIT' --tests '*DurableIdempotencyIT' --tests '*AggregateVersionProtectionIT' --tests '*PractitionerConsumerContractIT'`

- [X] T022 [US3] Create `PractitionerIndexingIT.kt` in `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerIndexingIT.kt`; Kafka topic: practitioner-created topic; Elasticsearch index: `practitioners`; Expected document: practitioner projection with aggregateVersion; eventId: unique generated eventId; aggregateVersion: 1; Polling: Awaitility until projection exists; Depends: T004,T009,T014; Verify: `./gradlew :apps:practitioner-indexer:test --tests '*PractitionerIndexingIT'`
- [X] T023 [US3] Add real Kafka publication path to `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerIndexingIT.kt`; Kafka topic: practitioner-created topic; Elasticsearch index: `practitioners`; Expected document: projection from published event payload; eventId: event builder value; aggregateVersion: 1; Polling: Awaitility projection lookup; Depends: T022; Verify: `./gradlew :apps:practitioner-indexer:test --tests '*PractitionerIndexingIT'`
- [X] T024 [US3] Add durable processed-event verification to `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerIndexingIT.kt`; Kafka topic: practitioner-created topic; Elasticsearch index: `processed-practitioner-events`; Expected document: processed event keyed by eventId with aggregateId, aggregateVersion, eventType, processedAt; eventId: published eventId; aggregateVersion: 1; Polling: Awaitility until processed event exists; Depends: T023; Verify: `./gradlew :apps:practitioner-indexer:test --tests '*PractitionerIndexingIT'`
- [X] T025 [US3] Create `DurableIdempotencyIT.kt` in `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/DurableIdempotencyIT.kt`; Kafka topic: practitioner-created topic; Elasticsearch index: `practitioners` and `processed-practitioner-events`; Expected document: single stable projection plus one processed-event document; eventId: reused duplicate eventId; aggregateVersion: 1; Polling: Awaitility after each duplicate delivery; Depends: T009,T014,T024; Verify: `./gradlew :apps:practitioner-indexer:test --tests '*DurableIdempotencyIT'`
- [X] T026 [US3] Add duplicate delivery assertion to `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/DurableIdempotencyIT.kt`; Kafka topic: practitioner-created topic; Elasticsearch index: `practitioners`; Expected document: unchanged projected fields and no duplicate projection; eventId: same as first delivery; aggregateVersion: 1; Polling: Awaitility stable projection assertion; Depends: T025; Verify: `./gradlew :apps:practitioner-indexer:test --tests '*DurableIdempotencyIT'`
- [X] T027 [US3] Add restart-safe duplicate delivery scenario to `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/DurableIdempotencyIT.kt`; Kafka topic: practitioner-created topic; Elasticsearch index: `processed-practitioner-events`; Expected document: durable eventId record still prevents corruption after indexer restart; eventId: same eventId before and after restart; aggregateVersion: 1; Polling: Awaitility after restarted consumer resumes; Depends: T026; Verify: `./gradlew :apps:practitioner-indexer:test --tests '*DurableIdempotencyIT'`
- [X] T028 [US3] Create `AggregateVersionProtectionIT.kt` in `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/AggregateVersionProtectionIT.kt`; Kafka topic: practitioner-created topic; Elasticsearch index: `practitioners`; Expected document: newer projection remains unchanged; eventId: unique per event; aggregateVersion: newer 2 then stale 1; Polling: Awaitility until stale event has no overwrite effect; Depends: T009,T014,T024; Verify: `./gradlew :apps:practitioner-indexer:test --tests '*AggregateVersionProtectionIT'`
- [X] T029 [US3] Add stale aggregateVersion assertion to `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/AggregateVersionProtectionIT.kt`; Kafka topic: practitioner-created topic; Elasticsearch index: `practitioners`; Expected document: aggregateVersion stays 2 and projected fields stay from newer event; eventId: stale eventId; aggregateVersion: 1; Polling: Awaitility with stability assertion; Depends: T028; Verify: `./gradlew :apps:practitioner-indexer:test --tests '*AggregateVersionProtectionIT'`
- [X] T030 [US3] Create `PractitionerConsumerContractIT.kt` in `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerConsumerContractIT.kt`; Kafka topic: practitioner-created topic; Elasticsearch index: `practitioners`; Expected document: projection for valid schema event; eventId: valid generated eventId; aggregateVersion: 1; Polling: Awaitility for valid event, bounded rejection check for invalid event; Depends: T012,T009,T014; Verify: `./gradlew :apps:practitioner-indexer:test --tests '*PractitionerConsumerContractIT'`
- [X] T031 [US3] Add valid consumer schema compatibility assertion to `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerConsumerContractIT.kt`; Kafka topic: practitioner-created topic; Elasticsearch index: `practitioners`; Expected document: projection created from schema-valid event; eventId: valid eventId; aggregateVersion: 1; Polling: Awaitility projection lookup; Depends: T030; Verify: `./gradlew :apps:practitioner-indexer:test --tests '*PractitionerConsumerContractIT'`
- [X] T032 [US3] Add invalid-event rejection assertion to `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerConsumerContractIT.kt`; Kafka topic: practitioner-created topic; Elasticsearch index: `practitioners` and `processed-practitioner-events`; Expected document: no practitioner projection and no valid processed-event record from invalid schema event; eventId: invalid eventId if parseable; aggregateVersion: invalid or missing; Polling: Awaitility bounded absence assertion; Depends: T030; Verify: `./gradlew :apps:practitioner-indexer:test --tests '*PractitionerConsumerContractIT'`

**Checkpoint**: Practitioner indexer integration tests prove projection, durable idempotency, version protection, and contract behavior.

---

## Phase 4: Practitioner Search API Integration Tests `[US4]`

**Goal**: Verify search filters, pagination, and projection status using real Elasticsearch fixtures and REST Assured HTTP calls.

**Independent Test**: `./gradlew :apps:practitioner-search-api:test --tests '*PractitionerSearchIT' --tests '*PractitionerProjectionStatusIT' --tests '*PractitionerSearchPaginationIT'`

- [X] T033 [US4] Create `PractitionerSearchIT.kt` in `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchIT.kt`; Endpoint: `GET /practitioners/search`; Query parameters: `specialty=CARDIOLOGY`, `city=PARIS`, and both together; Expected response: only matching practitioners; Elasticsearch fixture: projected practitioners across specialties and cities; Depends: T005,T007,T010,T015; Verify: `./gradlew :apps:practitioner-search-api:test --tests '*PractitionerSearchIT'`
- [X] T034 [US4] Add specialty-only REST Assured assertion to `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchIT.kt`; Endpoint: `GET /practitioners/search`; Query parameters: `specialty=CARDIOLOGY`; Expected response: every result has specialty `CARDIOLOGY`; Elasticsearch fixture: at least one cardiology and one non-cardiology projection; Depends: T033; Verify: `./gradlew :apps:practitioner-search-api:test --tests '*PractitionerSearchIT'`
- [X] T035 [US4] Add city-only REST Assured assertion to `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchIT.kt`; Endpoint: `GET /practitioners/search`; Query parameters: `city=PARIS`; Expected response: every result has city `PARIS`; Elasticsearch fixture: at least one Paris and one non-Paris projection; Depends: T033; Verify: `./gradlew :apps:practitioner-search-api:test --tests '*PractitionerSearchIT'`
- [X] T036 [US4] Add combined specialty-and-city REST Assured assertion to `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchIT.kt`; Endpoint: `GET /practitioners/search`; Query parameters: `specialty=CARDIOLOGY&city=PARIS`; Expected response: every result matches both filters; Elasticsearch fixture: matching projection plus near misses; Depends: T033; Verify: `./gradlew :apps:practitioner-search-api:test --tests '*PractitionerSearchIT'`
- [X] T037 [US4] Create `PractitionerProjectionStatusIT.kt` in `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerProjectionStatusIT.kt`; Endpoint: `GET /admin/projections/practitioners/{id}`; Query parameters: none; Expected response: HTTP 200 with projection fields for known projection and HTTP 404 for unknown id; Elasticsearch fixture: one known practitioner projection; Depends: T005,T007,T010,T015; Verify: `./gradlew :apps:practitioner-search-api:test --tests '*PractitionerProjectionStatusIT'`
- [X] T038 [US4] Add known projection REST Assured assertion to `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerProjectionStatusIT.kt`; Endpoint: `GET /admin/projections/practitioners/{id}`; Query parameters: known practitionerId path variable; Expected response: HTTP 200 with practitionerId, displayName, specialty, city, teleconsultationEnabled, aggregateVersion; Elasticsearch fixture: known projection; Depends: T037; Verify: `./gradlew :apps:practitioner-search-api:test --tests '*PractitionerProjectionStatusIT'`
- [X] T039 [US4] Add unknown projection REST Assured assertion to `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerProjectionStatusIT.kt`; Endpoint: `GET /admin/projections/practitioners/{id}`; Query parameters: random practitionerId path variable; Expected response: HTTP 404; Elasticsearch fixture: no document for random id; Depends: T037; Verify: `./gradlew :apps:practitioner-search-api:test --tests '*PractitionerProjectionStatusIT'`
- [X] T040 [US4] Create `PractitionerSearchPaginationIT.kt` in `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchPaginationIT.kt`; Endpoint: `GET /practitioners/search`; Query parameters: `specialty=CARDIOLOGY&city=PARIS&limit=2&offset=0`; Expected response: page contains two items and pagination metadata indicates more results; Elasticsearch fixture: more than two matching projections; Depends: T005,T007,T010,T015; Verify: `./gradlew :apps:practitioner-search-api:test --tests '*PractitionerSearchPaginationIT'`
- [X] T041 [US4] Add second-page pagination assertion to `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchPaginationIT.kt`; Endpoint: `GET /practitioners/search`; Query parameters: `specialty=CARDIOLOGY&city=PARIS&limit=2&offset=2`; Expected response: page boundaries exclude first-page items and expose correct metadata; Elasticsearch fixture: stable ordered matching projections; Depends: T040; Verify: `./gradlew :apps:practitioner-search-api:test --tests '*PractitionerSearchPaginationIT'`

**Checkpoint**: Practitioner search-api integration tests prove filter, pagination, and projection status behavior.

---

## Phase 5: Complete E2E Platform Harness `[US1]`

**Goal**: Verify packaged service smoke behavior and the complete platform from registration to search using only HTTP for final acceptance assertions, without bypassing Kafka or writing directly to Elasticsearch.

**Independent Test**: `./gradlew :e2e-tests:test --tests '*PractitionerRegistrationToSearchE2E'`

- [X] T042 [US1] Register the `e2e-tests` Gradle module in `settings.gradle.kts`; Depends: T001; Verify: `./gradlew projects`
- [X] T043 [US1] Create `e2e-tests/build.gradle.kts` with Kotlin, JUnit 5, REST Assured, Awaitility, Testcontainers PostgreSQL, Kafka-compatible broker, Elasticsearch, and JSON support; Depends: T042; Verify: `./gradlew :e2e-tests:dependencies --configuration testRuntimeClasspath`
- [X] T044 [US1] Create packaged `@QuarkusIntegrationTest` smoke test for practitioner-api in `apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerApiSmokeIT.kt`; Endpoint: `GET /q/health/ready`; Assertion: packaged service responds over HTTP; Depends: T002; Verify: `./gradlew :apps:practitioner-api:quarkusIntTest --tests '*PractitionerApiSmokeIT'`
- [X] T045 [US1] Create packaged `@QuarkusIntegrationTest` smoke test for practitioner-indexer in `apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerIndexerSmokeIT.kt`; Endpoint: `GET /q/health/ready`; Assertion: packaged service responds over HTTP; Depends: T002; Verify: `./gradlew :apps:practitioner-indexer:quarkusIntTest --tests '*PractitionerIndexerSmokeIT'`
- [X] T046 [US1] Create packaged `@QuarkusIntegrationTest` smoke test for practitioner-search-api in `apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchApiSmokeIT.kt`; Endpoint: `GET /q/health/ready`; Assertion: packaged service responds over HTTP; Depends: T002; Verify: `./gradlew :apps:practitioner-search-api:quarkusIntTest --tests '*PractitionerSearchApiSmokeIT'`
- [X] T047 [US1] Build packaged Quarkus applications for E2E startup in `apps/practitioner-api/build.gradle.kts`, `apps/practitioner-indexer/build.gradle.kts`, and `apps/practitioner-search-api/build.gradle.kts`; Depends: T044,T045,T046; Verify: `./gradlew :apps:practitioner-api:quarkusBuild :apps:practitioner-indexer:quarkusBuild :apps:practitioner-search-api:quarkusBuild`
- [X] T048 [US1] Create Testcontainers orchestration skeleton in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/CareFinderPlatform.kt`; Depends: T043; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T049 [US1] Add PostgreSQL Testcontainer startup and connection wiring in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/CareFinderPlatform.kt`; Depends: T048; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T050 [US1] Add Kafka-compatible Testcontainer startup and broker wiring in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/CareFinderPlatform.kt`; Depends: T048; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T051 [US1] Add Elasticsearch Testcontainer startup and URL wiring in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/CareFinderPlatform.kt`; Depends: T048; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T052 [US1] Add `practitioner-api` packaged application startup on a deterministic mapped port in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/CareFinderPlatform.kt`; Depends: T047,T049,T050; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T053 [US1] Add `practitioner-indexer` packaged application startup connected to Kafka and Elasticsearch in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/CareFinderPlatform.kt`; Depends: T047,T050,T051; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T054 [US1] Add `practitioner-search-api` packaged application startup connected to Elasticsearch in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/CareFinderPlatform.kt`; Depends: T047,T051; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T055 [US1] Add service readiness checks for all three applications in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/CareFinderPlatform.kt`; Depends: T052,T053,T054; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T056 [US1] Add bounded polling utilities with Awaitility in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/AwaitilitySupport.kt`; Depends: T043; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T057 [US1] Add REST Assured HTTP client wrapper in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/CareFinderHttpClient.kt`; Depends: T043; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T058 [US1] Add unique E2E practitioner data builder in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/TestData.kt`; Depends: T043; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T059 [US1] Add E2E diagnostic output helper in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/Diagnostics.kt`; Depends: T043; Verify: `./gradlew :e2e-tests:compileTestKotlin`
- [X] T060 [US1] Create `PractitionerRegistrationToSearchE2E.kt` in `e2e-tests/src/test/kotlin/com/carefinder/e2e/PractitionerRegistrationToSearchE2E.kt`; Scenario: POST `/admin/practitioners`, assert HTTP 201, retain practitionerId, poll `GET /admin/projections/practitioners/{id}`, call `GET /practitioners/search?specialty=CARDIOLOGY&city=PARIS`, assert practitioner appears; Depends: T055,T056,T057,T058,T059; Verify: `./gradlew :e2e-tests:test --tests '*PractitionerRegistrationToSearchE2E'`
- [X] T061 [US1] Add explicit no-bypass assertions in `e2e-tests/src/test/kotlin/com/carefinder/e2e/PractitionerRegistrationToSearchE2E.kt`; Scenario constraint: do not write directly to Elasticsearch, do not publish Kafka manually, do not mock services; Depends: T060; Verify: `./gradlew :e2e-tests:test --tests '*PractitionerRegistrationToSearchE2E'`
- [X] T062 [US1] Add cleanup for E2E containers, generated practitioner data, and captured logs in `e2e-tests/src/test/kotlin/com/carefinder/e2e/support/CareFinderPlatform.kt`; Depends: T060; Verify: `./gradlew :e2e-tests:test --tests '*PractitionerRegistrationToSearchE2E'`

**Checkpoint**: Full-platform E2E verifies registration-to-search through HTTP final assertions and Kafka-driven projection.

---

## Phase 6: Documentation and CI

**Goal**: Document the testing strategy, local commands, CI execution, reports, and troubleshooting.

- [X] T063 [P] Finalize ADR-005 in `docs/adr/0005-black-box-integration-testing-strategy.md`; Depends: T001; Verify: `test -f docs/adr/0005-black-box-integration-testing-strategy.md`
- [X] T064 [P] Update README integration-test section with per-service, packaged smoke, and E2E commands in `README.md`; Depends: T043,T060; Verify: `rg -n "e2e-tests|QuarkusTest|QuarkusIntegrationTest|Awaitility|REST Assured|quarkusIntTest" README.md`
- [X] T065 [P] Update local execution commands in `specs/002-black-box-integration-tests/quickstart.md`; Depends: T043,T060; Verify: `rg -n "./gradlew :e2e-tests:test|:apps:practitioner-api:test|:apps:practitioner-indexer:test|:apps:practitioner-search-api:test|quarkusIntTest" specs/002-black-box-integration-tests/quickstart.md`
- [X] T066 Create GitHub Actions workflow for per-service, packaged smoke, and E2E tests in `.github/workflows/black-box-integration-tests.yml`; Depends: T043,T060; Verify: `test -f .github/workflows/black-box-integration-tests.yml`
- [X] T067 Add CI timeout configuration for Testcontainers-backed service and E2E jobs in `.github/workflows/black-box-integration-tests.yml`; Depends: T066; Verify: `rg -n "timeout-minutes|TESTCONTAINERS" .github/workflows/black-box-integration-tests.yml`
- [X] T068 Add Gradle/JUnit test report publishing steps in `.github/workflows/black-box-integration-tests.yml`; Depends: T066; Verify: `rg -n "test-results|reports/tests|upload-artifact" .github/workflows/black-box-integration-tests.yml`
- [X] T069 [P] Add troubleshooting section for Docker/Testcontainers, port collisions, Elasticsearch readiness, Kafka propagation, and Awaitility timeouts in `docs/testing/black-box-integration-tests.md`; Depends: T060; Verify: `rg -n "Troubleshooting|Testcontainers|Elasticsearch|Kafka|Awaitility" docs/testing/black-box-integration-tests.md`
- [X] T070 Verify deferred-scope exclusions are documented and no deferred-scope source paths are planned in `specs/002-black-box-integration-tests/tasks.md`; Depends: T001; Verify: `rg -n "Do not add implementation tasks|deferred-scope source paths" specs/002-black-box-integration-tests/tasks.md`

**Checkpoint**: Documentation and CI guidance are complete without adding deferred-scope implementation tasks.

---

## Dependencies & Execution Order

### Phase Dependencies

- Phase 1 blocks all other phases.
- Phase 2 depends on Phase 1 and can run independently of Phases 3 and 4.
- Phase 3 depends on Phase 1 and can run independently of Phases 2 and 4, except shared contract/schema helpers.
- Phase 4 depends on Phase 1 and can run independently of Phases 2 and 3.
- Phase 5 depends on Phase 1 and requires service artifacts from the existing application modules.
- Phase 6 can start after Phase 1, but README/CI command finalization depends on Phase 5 task names and commands.

### User Story Dependencies

- `[US1]` Complete platform E2E depends on shared foundation and packaged app startup support.
- `[US2]` Practitioner API tests depend only on shared foundation.
- `[US3]` Practitioner Indexer tests depend only on shared foundation.
- `[US4]` Practitioner Search API tests depend only on shared foundation.

### Parallel Opportunities

- T003-T015 can proceed in parallel after T002 where files do not overlap.
- T016, T018, and T020 can be split after their helper dependencies are ready, but T020 needs event capture from T018.
- T022, T025, T028, and T030 can be developed in parallel after Phase 1.
- T033, T037, and T040 can be developed in parallel after Phase 1.
- T044, T045, and T046 can be developed in parallel after T002.
- T049, T050, and T051 can be developed in parallel after T048.
- T056, T057, T058, and T059 can be developed in parallel after T043.
- T063, T064, T065, and T069 can be documented in parallel once relevant command names are stable.

## Parallel Execution Examples

### Practitioner API `[US2]`

```text
Task: T016 PractitionerRegistrationIT.kt
Task: T018 PractitionerEventPublicationIT.kt
Task: T020 PractitionerProducerContractIT.kt
```

### Practitioner Indexer `[US3]`

```text
Task: T022 PractitionerIndexingIT.kt
Task: T025 DurableIdempotencyIT.kt
Task: T028 AggregateVersionProtectionIT.kt
Task: T030 PractitionerConsumerContractIT.kt
```

### Practitioner Search API `[US4]`

```text
Task: T033 PractitionerSearchIT.kt
Task: T037 PractitionerProjectionStatusIT.kt
Task: T040 PractitionerSearchPaginationIT.kt
```

### E2E Harness `[US1]`

```text
Task: T049 PostgreSQL startup
Task: T050 Kafka startup
Task: T051 Elasticsearch startup
Task: T056 Awaitility support
Task: T057 HTTP client
Task: T058 Test data
Task: T059 Diagnostics
```

## Implementation Strategy

### MVP First

1. Complete Phase 1 shared testing foundation.
2. Complete Phase 5 enough to run `PractitionerRegistrationToSearchE2E.kt`.
3. Validate the complete platform scenario with `./gradlew :e2e-tests:test --tests '*PractitionerRegistrationToSearchE2E'`.

### Incremental Delivery

1. Add Phase 2 practitioner-api tests.
2. Add Phase 3 practitioner-indexer tests.
3. Add Phase 4 practitioner-search-api tests.
4. Add Phase 5 full-platform E2E tests.
5. Finish Phase 6 documentation and CI.

## Notes

- Every asynchronous assertion must use Awaitility with bounded timeout.
- `Thread.sleep` is prohibited.
- Every test must prepare unique data and avoid execution-order dependencies.
- E2E tests must not bypass Kafka, must not write directly to Elasticsearch, and must not mock internal CareFinder services.
- Do not add implementation tasks for WireMock, frontend, Kubernetes, performance tests, retry logic, or dead-letter queues.
- Do not add implementation tasks for deferred-scope source paths such as WireMock scenarios, frontend code, Kubernetes manifests, retry handlers, or dead-letter queue handlers in this MVP.
