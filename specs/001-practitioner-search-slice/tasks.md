# Tasks: Practitioner Search Vertical Slice

**Input**: Design documents from `/specs/001-practitioner-search-slice/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/

**Tests**: Required by the CareFinder constitution and this feature spec. Domain
unit tests and integration tests for PostgreSQL, Kafka, Elasticsearch, and the
shared Kafka schema are included before implementation tasks.

**Organization**: Tasks are grouped by user story so each story can be
implemented and tested as an independently demonstrable increment.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependency on incomplete tasks)
- **[Story]**: User story label for story phases only
- Every task includes an exact target file path

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Initialize the Gradle Kotlin DSL monorepo and three runnable Quarkus applications.

- [ ] T001 Create root Gradle settings with `apps:practitioner-api`, `apps:practitioner-indexer`, and `apps:practitioner-search-api` modules in settings.gradle.kts
- [ ] T002 Create root Gradle convention configuration for Java 21, Kotlin, repositories, and common test dependencies in build.gradle.kts
- [ ] T003 Create practitioner-api Quarkus Gradle module with REST Jackson, Hibernate ORM Panache Kotlin, Flyway, Kafka, OpenAPI, Health, PostgreSQL, and test dependencies in apps/practitioner-api/build.gradle.kts
- [ ] T004 Create practitioner-indexer Quarkus Gradle module with Messaging Kafka, Elasticsearch Java Client, Health, and test dependencies in apps/practitioner-indexer/build.gradle.kts
- [ ] T005 Create practitioner-search-api Quarkus Gradle module with REST Jackson, Elasticsearch Java Client, OpenAPI, Health, and test dependencies in apps/practitioner-search-api/build.gradle.kts
- [ ] T006 [P] Create practitioner-api hexagonal package directories under apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/domain/model, apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/application/port/in, apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/application/port/out, apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/application/service, apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/adapter/in/rest/admin, apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/adapter/out/persistence, and apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/adapter/out/messaging
- [ ] T007 [P] Create practitioner-indexer hexagonal package directories under apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/domain/model, apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/application/port/in, apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/application/port/out, apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/application/service, apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/adapter/in/messaging, and apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/adapter/out/elasticsearch
- [ ] T008 [P] Create practitioner-search-api hexagonal package directories under apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/domain/model, apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/application/port/in, apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/application/port/out, apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/application/service, apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/adapter/in/rest, apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/adapter/in/rest/admin, and apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/adapter/out/elasticsearch
- [ ] T009 Add PostgreSQL and Kafka local infrastructure properties to apps/practitioner-api/src/main/resources/application.properties
- [ ] T010 Add Kafka and Elasticsearch local infrastructure properties to apps/practitioner-indexer/src/main/resources/application.properties
- [ ] T011 Add Elasticsearch local infrastructure properties to apps/practitioner-search-api/src/main/resources/application.properties

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Establish contracts, schema, migrations, mappings, and adapter boundaries required by all stories.

**CRITICAL**: No user story work can begin until this phase is complete.

- [ ] T012 [P] Create practitioner API OpenAPI contract test fixture from specs/001-practitioner-search-slice/contracts/practitioner-api.openapi.yaml in apps/practitioner-api/src/test/resources/contracts/practitioner-api.openapi.yaml
- [ ] T013 [P] Create practitioner search API OpenAPI contract test fixture from specs/001-practitioner-search-slice/contracts/practitioner-search-api.openapi.yaml in apps/practitioner-search-api/src/test/resources/contracts/practitioner-search-api.openapi.yaml
- [ ] T014 [P] Create shared PractitionerCreated event schema test fixture from contracts/kafka/practitioner-created-event.schema.json in apps/practitioner-api/src/test/resources/contracts/practitioner-created-event.schema.json
- [ ] T015 [P] Create shared PractitionerCreated event schema test fixture from contracts/kafka/practitioner-created-event.schema.json in apps/practitioner-indexer/src/test/resources/contracts/practitioner-created-event.schema.json
- [ ] T016 Create Flyway migration for practitioners with unique practitionerId and unique NPI plus emitted practitioner events tables in apps/practitioner-api/src/main/resources/db/migration/V1__create_practitioner_tables.sql
- [ ] T017 Create Elasticsearch practitioners index mapping including practitionerId, displayName, specialty, city, teleconsultationEnabled, aggregateVersion, lastEventId, and projectedAt in apps/practitioner-indexer/src/main/resources/elasticsearch/practitioners-index.json
- [ ] T018 Create Elasticsearch processed-practitioner-events index mapping including eventId, aggregateId, aggregateVersion, eventType, and processedAt in apps/practitioner-indexer/src/main/resources/elasticsearch/processed-practitioner-events-index.json
- [ ] T019 [P] Create framework-free event envelope domain model in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/domain/model/EventEnvelope.kt
- [ ] T020 [P] Create matching framework-free event envelope domain model in apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/domain/model/EventEnvelope.kt
- [ ] T021 [P] Create practitioner created payload model with practitionerId and teleconsultationEnabled in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/domain/model/PractitionerCreatedPayload.kt
- [ ] T022 [P] Create practitioner created payload model with practitionerId and teleconsultationEnabled in apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/domain/model/PractitionerCreatedPayload.kt
- [ ] T023 [P] Create shared test container resource for PostgreSQL and Kafka in apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerApiTestResource.kt
- [ ] T024 [P] Create shared test container resource for Kafka and Elasticsearch in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerIndexerTestResource.kt
- [ ] T025 [P] Create shared test container resource for Elasticsearch in apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchTestResource.kt
- [ ] T026 Verify Docker Compose service names and ports match application properties in docker/docker-compose.yml
- [ ] T027 Verify Kafka schema evolution expectations and Schema Registry deferral are documented in docs/kafka/practitioner-created-event.md

**Checkpoint**: Foundation ready; all user story implementation can start from stable contracts and infrastructure.

---

## Phase 3: User Story 1 - Register a Practitioner (Priority: P1) MVP

**Goal**: An administrator registers a practitioner, the record is persisted, and a registration event is emitted without waiting for search indexing.

**Independent Test**: Register one practitioner and verify persisted data plus the emitted event payload defined by the shared Kafka contract.

### Tests for User Story 1

- [ ] T028 [P] [US1] Create domain unit tests for practitioner identifier, NPI, required fields, display name, and duplicate validation behavior in apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/domain/model/PractitionerRegistrationTest.kt
- [ ] T029 [P] [US1] Create PostgreSQL integration test for successful practitioner persistence plus duplicate practitioner identifier and duplicate NPI rejection in apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerPersistenceIT.kt
- [ ] T030 [P] [US1] Create Kafka producer integration test for PractitionerCreated envelope, payload snapshot, aggregateId message key, and producer-side schema validation against contracts/kafka/practitioner-created-event.schema.json in apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerCreatedProducerIT.kt
- [ ] T031 [P] [US1] Create REST contract integration test for POST /admin/practitioners, GET /admin/practitioners/{id}, validation errors, and conflict errors in apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerAdminResourceIT.kt

### Implementation for User Story 1

- [ ] T032 [P] [US1] Create framework-free Practitioner aggregate with practitionerId, NPI, and validation functions in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/domain/model/Practitioner.kt
- [ ] T033 [P] [US1] Create RegisterPractitionerCommand and RegisterPractitionerResult models in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/application/port/in/RegisterPractitionerUseCase.kt
- [ ] T034 [P] [US1] Create GetPractitionerQuery output model and inbound port in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/application/port/in/GetPractitionerUseCase.kt
- [ ] T035 [P] [US1] Create practitioner persistence output port in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/application/port/out/PractitionerRepository.kt
- [ ] T036 [P] [US1] Create practitioner event publisher output port in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/application/port/out/PractitionerEventPublisher.kt
- [ ] T037 [US1] Implement registration application service coordinating validation, persistence, and event publication in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/application/service/RegisterPractitionerService.kt
- [ ] T038 [US1] Implement persisted practitioner lookup service in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/application/service/GetPractitionerService.kt
- [ ] T039 [US1] Implement Panache persistence entity and mapper in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/adapter/out/persistence/PractitionerEntity.kt
- [ ] T040 [US1] Implement PostgreSQL practitioner repository adapter in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/adapter/out/persistence/PanachePractitionerRepository.kt
- [ ] T041 [US1] Implement Kafka practitioner event publisher adapter with aggregateId as key in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/adapter/out/messaging/KafkaPractitionerEventPublisher.kt
- [ ] T042 [US1] Implement admin REST request/response DTOs for practitioner registration and lookup in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/adapter/in/rest/admin/PractitionerAdminDtos.kt
- [ ] T043 [US1] Implement admin REST resource for POST /admin/practitioners and GET /admin/practitioners/{id} in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/adapter/in/rest/admin/PractitionerAdminResource.kt
- [ ] T044 [US1] Implement REST exception mapper for validation and duplicate identifier errors in apps/practitioner-api/src/main/kotlin/com/carefinder/practitioner/api/adapter/in/rest/admin/ApiExceptionMapper.kt
- [ ] T045 [US1] Configure practitioner-api OpenAPI metadata and health checks in apps/practitioner-api/src/main/resources/application.properties

**Checkpoint**: US1 is independently functional when registration persists the practitioner, emits a valid event, rejects invalid input, exposes persisted lookup, and exposes health/OpenAPI.

---

## Phase 4: User Story 2 - Search Practitioners (Priority: P2)

**Goal**: A user searches projected practitioners by specialty, city, or both, with deterministic ordering and pagination.

**Independent Test**: Seed the Elasticsearch projection directly and verify search filters, empty results, sorting, and pagination without requiring registration flow.

### Tests for User Story 2

- [ ] T046 [P] [US2] Create domain unit tests for search criteria validation, display-name ordering, and pagination rules in apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/domain/model/PractitionerSearchTest.kt
- [ ] T047 [P] [US2] Create Elasticsearch integration test for specialty-only, city-only, combined filters, empty results, sorting, and pagination in apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchRepositoryIT.kt
- [ ] T048 [P] [US2] Create REST contract integration test for GET /practitioners/search success and validation errors in apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchResourceIT.kt

### Implementation for User Story 2

- [ ] T049 [P] [US2] Create framework-free search criteria, page request, page result, and search result domain models in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/domain/model/PractitionerSearchModels.kt
- [ ] T050 [P] [US2] Create search practitioners inbound port in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/application/port/in/SearchPractitionersUseCase.kt
- [ ] T051 [P] [US2] Create practitioner search output port in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/application/port/out/PractitionerSearchRepository.kt
- [ ] T052 [US2] Implement search application service validating filters and pagination in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/application/service/SearchPractitionersService.kt
- [ ] T053 [US2] Implement Elasticsearch query adapter for exact case-insensitive specialty/city filters and deterministic display-name sorting in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/adapter/out/elasticsearch/ElasticsearchPractitionerSearchRepository.kt
- [ ] T054 [US2] Implement REST DTOs for search request parameters and paginated responses in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/adapter/in/rest/PractitionerSearchDtos.kt
- [ ] T055 [US2] Implement REST resource for GET /practitioners/search in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/adapter/in/rest/PractitionerSearchResource.kt
- [ ] T056 [US2] Implement REST exception mapper for missing filters and invalid pagination in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/adapter/in/rest/SearchExceptionMapper.kt
- [ ] T057 [US2] Configure practitioner-search-api OpenAPI metadata and health checks in apps/practitioner-search-api/src/main/resources/application.properties

**Checkpoint**: US2 is independently functional when seeded projection documents can be searched with deterministic ordering and pagination.

---

## Phase 5: User Story 3 - Demonstrate Asynchronous Search Projection (Priority: P3)

**Goal**: A reviewer demonstrates persistence, event emission, event consumption, projection update, and search discovery through service-owned endpoints.

**Independent Test**: Register one practitioner, verify PostgreSQL persistence, wait for projection visibility in the search API admin endpoint, prove durable idempotency, and find the practitioner through search.

### Tests for User Story 3

- [ ] T058 [P] [US3] Create indexer domain unit tests for projection document mapping, processed-event mapping, and aggregateVersion stale overwrite protection in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/domain/model/PractitionerProjectionTest.kt
- [ ] T059 [P] [US3] Create consumer-side schema compatibility test against contracts/kafka/practitioner-created-event.schema.json in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerCreatedSchemaCompatibilityIT.kt
- [ ] T060 [P] [US3] Create consumer deserialization test proving successful deserialization of a valid PractitionerCreated event in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerCreatedDeserializationIT.kt
- [ ] T061 [P] [US3] Create invalid event rejection test proving malformed or schema-invalid PractitionerCreated events are rejected explicitly in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/InvalidPractitionerCreatedEventIT.kt
- [ ] T062 [P] [US3] Create Kafka consumer and Elasticsearch projection integration test proving valid first delivery updates the practitioner projection and records eventId durably in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerCreatedConsumerIT.kt
- [ ] T063 [P] [US3] Create duplicate delivery idempotency integration test proving duplicate events do not corrupt the projection in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/ProjectionDuplicateDeliveryIT.kt
- [ ] T064 [P] [US3] Create restart-safe idempotency integration test proving duplicate delivery remains safe after indexer restart because processed-practitioner-events is durable in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/ProjectionRestartIdempotencyIT.kt
- [ ] T065 [P] [US3] Create stale aggregateVersion integration test proving an older aggregateVersion cannot overwrite a newer projection in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/ProjectionVersionOrderingIT.kt
- [ ] T066 [P] [US3] Create projection admin REST integration test for GET /admin/projections/practitioners/{id} reading Elasticsearch directly in apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/ProjectionAdminResourceIT.kt
- [ ] T067 [US3] Create end-to-end integration test covering POST /admin/practitioners, GET /admin/practitioners/{id}, projection polling through GET /admin/projections/practitioners/{id}, and GET /practitioners/search in apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerVerticalSliceIT.kt

### Implementation for User Story 3

- [ ] T068 [P] [US3] Create framework-free projection document model and mapper with aggregateVersion in apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/domain/model/PractitionerProjection.kt
- [ ] T069 [P] [US3] Create framework-free processed practitioner event model in apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/domain/model/ProcessedPractitionerEvent.kt
- [ ] T070 [P] [US3] Create projection event handling inbound port in apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/application/port/in/ProjectPractitionerUseCase.kt
- [ ] T071 [P] [US3] Create processed event output port in apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/application/port/out/ProcessedEventRepository.kt
- [ ] T072 [P] [US3] Create practitioner projection output port in apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/application/port/out/PractitionerProjectionRepository.kt
- [ ] T073 [US3] Implement idempotent projection application service with the six-step processed-practitioner-events and aggregateVersion algorithm in apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/application/service/ProjectPractitionerService.kt
- [ ] T074 [US3] Implement Kafka consumer adapter for PractitionerCreated events and explicit invalid event rejection in apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/adapter/in/messaging/PractitionerCreatedConsumer.kt
- [ ] T075 [US3] Implement Elasticsearch practitioners projection repository adapter with upsert by practitionerId and aggregateVersion inspection in apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/adapter/out/elasticsearch/ElasticsearchPractitionerProjectionRepository.kt
- [ ] T076 [US3] Implement Elasticsearch processed event repository adapter backed by processed-practitioner-events using eventId as document ID in apps/practitioner-indexer/src/main/kotlin/com/carefinder/practitioner/indexer/adapter/out/elasticsearch/ElasticsearchProcessedEventRepository.kt
- [ ] T077 [US3] Configure practitioner-indexer Kafka channel, Elasticsearch client, index mappings, and health checks in apps/practitioner-indexer/src/main/resources/application.properties
- [ ] T078 [P] [US3] Create projection lookup inbound port in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/application/port/in/GetPractitionerProjectionUseCase.kt
- [ ] T079 [P] [US3] Create projection lookup output port in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/application/port/out/PractitionerProjectionRepository.kt
- [ ] T080 [US3] Implement projection lookup application service in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/application/service/GetPractitionerProjectionService.kt
- [ ] T081 [US3] Implement Elasticsearch projection lookup repository for GET /admin/projections/practitioners/{id} in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/adapter/out/elasticsearch/ElasticsearchPractitionerProjectionRepository.kt
- [ ] T082 [US3] Implement admin REST DTOs for projection lookup in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/adapter/in/rest/admin/ProjectionAdminDtos.kt
- [ ] T083 [US3] Implement admin REST resource for GET /admin/projections/practitioners/{id} in apps/practitioner-search-api/src/main/kotlin/com/carefinder/practitioner/search/adapter/in/rest/admin/ProjectionAdminResource.kt

**Checkpoint**: US3 is functional when the complete asynchronous path can be demonstrated and duplicate event delivery is durably idempotent.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Final verification, documentation, and scope guardrails.

- [ ] T084 [P] Update README startup and demonstration commands with final ports and sample requests in README.md
- [ ] T085 [P] Update quickstart verification flow with sample registration, PostgreSQL persistence lookup, projection polling, and search requests in specs/001-practitioner-search-slice/quickstart.md
- [ ] T086 [P] Verify OpenAPI generated output matches contract intent for practitioner-api in apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/OpenApiContractIT.kt
- [ ] T087 [P] Verify OpenAPI generated output matches contract intent for practitioner-search-api in apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/OpenApiContractIT.kt
- [ ] T088 [P] Verify ADR 0004 documents the non-atomic Elasticsearch write caveat and verify no MVP implementation tasks introduce practitioner-api Elasticsearch reads, authentication, Kubernetes, Outbox Pattern, dead-letter queues, retries, frontend, Schema Registry infrastructure, or advanced tracing dashboard in docs/adr/0004-durable-indexer-idempotency.md and specs/001-practitioner-search-slice/plan.md
- [ ] T089 Run the full Gradle verification suite and fix failures in build.gradle.kts
- [ ] T090 Run Docker Compose local infrastructure validation and update docker/docker-compose.yml if needed

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies.
- **Foundational (Phase 2)**: Depends on Setup; blocks all user stories.
- **US1 Registration (Phase 3)**: Depends on Foundational.
- **US2 Search (Phase 4)**: Depends on Foundational; can use seeded Elasticsearch data and does not require US1.
- **US3 End-to-End Projection (Phase 5)**: Depends on US1 and US2 because it demonstrates registration through search.
- **Polish (Phase 6)**: Depends on completed user stories.

### User Story Dependencies

- **US1 (P1)**: MVP, no dependency on other stories.
- **US2 (P2)**: Independent after foundation using seeded projection data.
- **US3 (P3)**: Integrates US1 registration, indexer projection, admin projection lookup, and US2 search.

### Within Each User Story

- Tests MUST be written and fail before implementation.
- Domain models before application services.
- Application ports before adapters.
- Persistence, messaging, and Elasticsearch adapters before REST resources that depend on them.
- Story complete before moving to the next priority unless working in parallel on independent files.

## Parallel Opportunities

- T006-T008 can run in parallel after module build files exist.
- T012-T015 can run in parallel because they copy separate contract fixtures.
- T023-T025 can run in parallel because each app has its own test resource.
- US1 tests T028-T031 can run in parallel.
- US2 tests T046-T048 can run in parallel.
- US3 tests T058-T066 can run in parallel before the end-to-end test T067.
- Domain/port tasks marked [P] in each story can run in parallel with other story files after foundational setup.

## Parallel Example: User Story 1

```bash
Task: "T028 Create domain unit tests in apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/domain/model/PractitionerRegistrationTest.kt"
Task: "T029 Create PostgreSQL integration test in apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerPersistenceIT.kt"
Task: "T030 Create Kafka producer integration test in apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerCreatedProducerIT.kt"
Task: "T031 Create REST contract integration test in apps/practitioner-api/src/test/kotlin/com/carefinder/practitioner/api/integration/PractitionerAdminResourceIT.kt"
```

## Parallel Example: User Story 2

```bash
Task: "T046 Create search domain unit tests in apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/domain/model/PractitionerSearchTest.kt"
Task: "T047 Create Elasticsearch search integration test in apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchRepositoryIT.kt"
Task: "T048 Create REST contract integration test in apps/practitioner-search-api/src/test/kotlin/com/carefinder/practitioner/search/integration/PractitionerSearchResourceIT.kt"
```

## Parallel Example: User Story 3

```bash
Task: "T062 Create first-delivery projection integration test in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/PractitionerCreatedConsumerIT.kt"
Task: "T063 Create duplicate delivery idempotency integration test in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/ProjectionDuplicateDeliveryIT.kt"
Task: "T064 Create restart-safe idempotency integration test in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/ProjectionRestartIdempotencyIT.kt"
Task: "T065 Create stale aggregateVersion integration test in apps/practitioner-indexer/src/test/kotlin/com/carefinder/practitioner/indexer/integration/ProjectionVersionOrderingIT.kt"
```

## Implementation Strategy

### MVP First (US1 Only)

1. Complete Phase 1 and Phase 2.
2. Complete US1 tests and implementation.
3. Validate practitioner registration, persistence lookup, event publication, OpenAPI, and health.
4. Stop and demo registration without search projection.

### Incremental Delivery

1. Add US1 registration and event emission.
2. Add US2 search using seeded projection data.
3. Add US3 indexer, durable idempotency, projection lookup, and end-to-end asynchronous demonstration.
4. Complete polish and full local quickstart validation.

### Final Validation

Run:

```bash
./gradlew test
docker compose -f docker/docker-compose.yml config
```
