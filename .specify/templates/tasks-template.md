---

description: "Task list template for feature implementation"
---

# Tasks: [FEATURE NAME]

**Input**: Design documents from `/specs/[###-feature-name]/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Tests are REQUIRED by the CareFinder constitution. Include domain
unit tests and integration tests for PostgreSQL, Kafka, and Elasticsearch
interactions that are in scope for each user story.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

- **Kotlin/Quarkus service**: `services/[service]/src/main/kotlin/` and
  `services/[service]/src/test/kotlin/`
- **Domain code**: `domain/` packages only, with no framework dependencies
- **Application ports/use cases**: `application/` packages
- **Adapters**: `adapter/in/` and `adapter/out/` packages for REST,
  persistence, messaging, and search
- Paths shown below assume the service layout from plan.md; adjust only when
  the plan documents a different constitution-compliant structure

<!--
  ============================================================================
  IMPORTANT: The tasks below are SAMPLE TASKS for illustration purposes only.

  The /speckit-tasks command MUST replace these with actual tasks based on:
  - User stories from spec.md (with their priorities P1, P2, P3...)
  - Feature requirements from plan.md
  - Entities from data-model.md
  - Endpoints from contracts/

  Tasks MUST be organized by user story so each story can be:
  - Implemented independently
  - Tested independently
  - Delivered as an MVP increment

  DO NOT keep these sample tasks in the generated tasks.md file.
  ============================================================================
-->

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization and basic structure

- [ ] T001 Create Kotlin/Quarkus project structure per implementation plan
- [ ] T002 Initialize Gradle Kotlin DSL project with Java 21 and Quarkus native API dependencies
- [ ] T003 [P] Configure linting and formatting tools

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core infrastructure that MUST be complete before ANY user story can be implemented

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

Examples of foundational tasks (adjust based on your project):

- [ ] T004 Setup database schema and migrations framework
- [ ] T005 [P] Define hexagonal package boundaries for domain, application ports, and adapters
- [ ] T006 [P] Configure Docker Compose or Quarkus Dev Services for PostgreSQL, Kafka, and Elasticsearch
- [ ] T007 Create documented Kafka event envelope contract
- [ ] T008 Configure OpenAPI documentation and health endpoints
- [ ] T009 Setup environment configuration management
- [ ] T010 Record required architectural decisions in ADR files
- [ ] T011 Document affected OpenAPI contracts and Kafka event schemas under specs/[feature]/contracts/

**Checkpoint**: Foundation ready - user story implementation can now begin in parallel

---

## Phase 3: User Story 1 - [Title] (Priority: P1) 🎯 MVP

**Goal**: [Brief description of what this story delivers]

**Independent Test**: [How to verify this story works on its own]

### Tests for User Story 1 ⚠️

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [ ] T012 [P] [US1] Domain unit test for [domain behavior] in services/[service]/src/test/kotlin/[package]/domain/[Name]Test.kt
- [ ] T013 [P] [US1] PostgreSQL integration test for [persistence behavior] in services/[service]/src/test/kotlin/[package]/integration/[Name]IT.kt
- [ ] T014 [P] [US1] Kafka/Elasticsearch integration test for projection idempotency in services/[service]/src/test/kotlin/[package]/integration/[Name]IT.kt
- [ ] T015 [P] [US1] Contract test for affected OpenAPI endpoint or Kafka event schema in services/[service]/src/test/kotlin/[package]/integration/[Name]IT.kt

### Implementation for User Story 1

- [ ] T016 [P] [US1] Create [Entity1] domain model in services/[service]/src/main/kotlin/[package]/domain/[Entity1].kt
- [ ] T017 [P] [US1] Create [Port] in services/[service]/src/main/kotlin/[package]/application/port/[Port].kt
- [ ] T018 [US1] Implement [UseCase] in services/[service]/src/main/kotlin/[package]/application/[UseCase].kt
- [ ] T019 [US1] Implement adapter in services/[service]/src/main/kotlin/[package]/adapter/[adapter]/[Name].kt
- [ ] T020 [US1] Add validation and error handling
- [ ] T021 [US1] Verify OpenAPI and health endpoint behavior when an HTTP API is involved

**Checkpoint**: At this point, User Story 1 should be fully functional and testable independently

---

## Phase 4: User Story 2 - [Title] (Priority: P2)

**Goal**: [Brief description of what this story delivers]

**Independent Test**: [How to verify this story works on its own]

### Tests for User Story 2 ⚠️

- [ ] T022 [P] [US2] Domain unit test for [domain behavior] in services/[service]/src/test/kotlin/[package]/domain/[Name]Test.kt
- [ ] T023 [P] [US2] Integration test for [PostgreSQL/Kafka/Elasticsearch interaction] in services/[service]/src/test/kotlin/[package]/integration/[Name]IT.kt

### Implementation for User Story 2

- [ ] T024 [P] [US2] Create [Entity] domain model in services/[service]/src/main/kotlin/[package]/domain/[Entity].kt
- [ ] T025 [US2] Implement [UseCase] in services/[service]/src/main/kotlin/[package]/application/[UseCase].kt
- [ ] T026 [US2] Implement adapter in services/[service]/src/main/kotlin/[package]/adapter/[adapter]/[Name].kt
- [ ] T027 [US2] Integrate with User Story 1 components through application ports only, if needed

**Checkpoint**: At this point, User Stories 1 AND 2 should both work independently

---

## Phase 5: User Story 3 - [Title] (Priority: P3)

**Goal**: [Brief description of what this story delivers]

**Independent Test**: [How to verify this story works on its own]

### Tests for User Story 3 ⚠️

- [ ] T028 [P] [US3] Domain unit test for [domain behavior] in services/[service]/src/test/kotlin/[package]/domain/[Name]Test.kt
- [ ] T029 [P] [US3] Integration test for [PostgreSQL/Kafka/Elasticsearch interaction] in services/[service]/src/test/kotlin/[package]/integration/[Name]IT.kt

### Implementation for User Story 3

- [ ] T030 [P] [US3] Create [Entity] domain model in services/[service]/src/main/kotlin/[package]/domain/[Entity].kt
- [ ] T031 [US3] Implement [UseCase] in services/[service]/src/main/kotlin/[package]/application/[UseCase].kt
- [ ] T032 [US3] Implement adapter in services/[service]/src/main/kotlin/[package]/adapter/[adapter]/[Name].kt

**Checkpoint**: All user stories should now be independently functional

---

[Add more user story phases as needed, following the same pattern]

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Improvements that affect multiple user stories

- [ ] TXXX [P] Documentation updates in docs/
- [ ] TXXX Code cleanup and refactoring
- [ ] TXXX Performance optimization across all stories
- [ ] TXXX [P] Additional domain unit tests in services/[service]/src/test/kotlin/
- [ ] TXXX Verify deferred-scope items remain excluded unless specified
- [ ] TXXX Run quickstart.md validation

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion - BLOCKS all user stories
- **User Stories (Phase 3+)**: All depend on Foundational phase completion
  - User stories can then proceed in parallel (if staffed)
  - Or sequentially in priority order (P1 → P2 → P3)
- **Polish (Final Phase)**: Depends on all desired user stories being complete

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Foundational (Phase 2) - No dependencies on other stories
- **User Story 2 (P2)**: Can start after Foundational (Phase 2) - May integrate with US1 but should be independently testable
- **User Story 3 (P3)**: Can start after Foundational (Phase 2) - May integrate with US1/US2 but should be independently testable

### Within Each User Story

- Tests MUST be written and FAIL before implementation
- Models before services
- Services before endpoints
- Core implementation before integration
- Story complete before moving to next priority

### Parallel Opportunities

- All Setup tasks marked [P] can run in parallel
- All Foundational tasks marked [P] can run in parallel (within Phase 2)
- Once Foundational phase completes, all user stories can start in parallel (if team capacity allows)
- All tests for a user story marked [P] can run in parallel
- Models within a story marked [P] can run in parallel
- Different user stories can be worked on in parallel by different team members

---

## Parallel Example: User Story 1

```bash
# Launch all tests for User Story 1 together:
Task: "Domain unit test for [domain behavior]"
Task: "PostgreSQL integration test for [persistence behavior]"
Task: "Kafka/Elasticsearch integration test for projection idempotency"

# Launch all models for User Story 1 together:
Task: "Create [Entity1] domain model in services/[service]/src/main/kotlin/[package]/domain/[Entity1].kt"
Task: "Create [Entity2] domain model in services/[service]/src/main/kotlin/[package]/domain/[Entity2].kt"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational (CRITICAL - blocks all stories)
3. Complete Phase 3: User Story 1
4. **STOP and VALIDATE**: Test User Story 1 independently
5. Deploy/demo if ready

### Incremental Delivery

1. Complete Setup + Foundational → Foundation ready
2. Add User Story 1 → Test independently → Deploy/Demo (MVP!)
3. Add User Story 2 → Test independently → Deploy/Demo
4. Add User Story 3 → Test independently → Deploy/Demo
5. Each story adds value without breaking previous stories

### Parallel Team Strategy

With multiple developers:

1. Team completes Setup + Foundational together
2. Once Foundational is done:
   - Developer A: User Story 1
   - Developer B: User Story 2
   - Developer C: User Story 3
3. Stories complete and integrate independently

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story for traceability
- Each user story MUST be independently completable and testable
- Verify tests fail before implementing
- Commit after each task or logical group
- Stop at any checkpoint to validate story independently
- Avoid: Spring compatibility annotations, framework-dependent domain logic,
  Elasticsearch as source of truth, non-idempotent consumers, auth/Kubernetes/
  tracing dashboards/Outbox/retries/dead-letter queues/advanced search unless
  a separate spec includes them, vague tasks, same file conflicts, and
  cross-story dependencies that break independence
