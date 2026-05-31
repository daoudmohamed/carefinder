# Implementation Plan: [FEATURE]

**Branch**: `[###-feature-name]` | **Date**: [DATE] | **Spec**: [link]

**Input**: Feature specification from `/specs/[###-feature-name]/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

[Extract from feature spec: primary requirement + technical approach from research]

## Technical Context

<!--
  ACTION REQUIRED: Replace the content in this section with the technical details
  for the project. The structure here is presented in advisory capacity to guide
  the iteration process.
-->

**Language/Version**: Java 21 + Kotlin

**Primary Dependencies**: Quarkus native APIs, Gradle Kotlin DSL

**Storage**: PostgreSQL source of truth; Elasticsearch projection when search is in scope

**Testing**: Domain unit tests plus integration tests for PostgreSQL, Kafka, and Elasticsearch interactions

**Target Platform**: Cloud-native JVM service with local Docker Compose or Quarkus Dev Services

**Project Type**: Kotlin/Quarkus microservice

**Performance Goals**: [domain-specific, e.g., 1000 req/s, 10k lines/sec, 60 fps or NEEDS CLARIFICATION]

**Constraints**: [domain-specific, e.g., <200ms p95, <100MB memory, offline-capable or NEEDS CLARIFICATION]

**Scale/Scope**: [domain-specific, e.g., 10k users, 1M LOC, 50 screens or NEEDS CLARIFICATION]

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- Kotlin/Quarkus: Uses Java 21, Kotlin, Gradle Kotlin DSL, and Quarkus native
  APIs; no Spring compatibility annotations unless explicitly requested.
- Hexagonal boundaries: Domain logic has no dependencies on Kafka, PostgreSQL,
  Elasticsearch, Quarkus REST, or framework-specific APIs.
- Data authority: PostgreSQL is the practitioner source of truth;
  Elasticsearch is only a searchable projection.
- Kafka contracts: Events use the documented envelope with `eventId`,
  `eventType`, `aggregateId`, `aggregateVersion`, `occurredAt`,
  `schemaVersion`, and `payload`.
- Contract artifacts: OpenAPI contracts and Kafka event schemas affected by
  this feature are documented under `contracts/`.
- Idempotency: Consumers can handle duplicate delivery without corrupting the
  Elasticsearch projection.
- Testing: Each user story is independently testable; domain unit tests and
  PostgreSQL/Kafka/Elasticsearch integration tests are planned.
- Local infrastructure: Docker Compose or Quarkus Dev Services reproduces
  local dependencies.
- Service operations: OpenAPI documentation and health endpoints are exposed
  for HTTP services.
- Scope control: Authentication, Kubernetes, tracing dashboards, Outbox
  Pattern, retries, dead-letter queues, and advanced search are deferred unless
  this spec explicitly includes them.
- Service boundaries: Initial implementation uses practitioner catalog as the
  PostgreSQL source-of-truth service and practitioner search as the
  Elasticsearch projection/search service.
- Projection flow: Practitioner search updates Elasticsearch from Kafka
  practitioner events only; polling, manual reindex endpoints, and direct
  catalog-to-search writes are deferred unless explicitly specified.
- ADRs: Important architectural decisions are recorded under `docs/adr/` or
  this feature's design documentation.

## Project Structure

### Documentation (this feature)

```text
specs/[###-feature]/
├── plan.md              # This file (/speckit-plan command output)
├── research.md          # Phase 0 output (/speckit-plan command)
├── data-model.md        # Phase 1 output (/speckit-plan command)
├── quickstart.md        # Phase 1 output (/speckit-plan command)
├── contracts/           # Phase 1 output (/speckit-plan command)
└── tasks.md             # Phase 2 output (/speckit-tasks command - NOT created by /speckit-plan)
```

### Source Code (repository root)
<!--
  ACTION REQUIRED: Replace the placeholder tree below with the concrete layout
  for this feature. Delete unused options and expand the chosen structure with
  real paths (e.g., apps/admin, packages/something). The delivered plan must
  not include Option labels.
-->

```text
# [REMOVE IF UNUSED] Kotlin/Quarkus services
services/practitioner-catalog/
├── build.gradle.kts
├── src/main/kotlin/[base/package]/
│   ├── domain/
│   ├── application/
│   │   ├── port/in/
│   │   └── port/out/
│   └── adapter/
│       ├── in/rest/
│       └── out/
│           ├── persistence/
│           ├── messaging/
│           └── search/
└── src/test/kotlin/[base/package]/
    ├── domain/
    └── integration/

services/practitioner-search/
├── build.gradle.kts
├── src/main/kotlin/[base/package]/
│   ├── domain/
│   ├── application/
│   │   ├── port/in/
│   │   └── port/out/
│   └── adapter/
│       ├── in/rest/
│       └── out/
│           ├── messaging/
│           └── search/
└── src/test/kotlin/[base/package]/
    ├── domain/
    └── integration/

# [REMOVE IF UNUSED] Option 2: Web application (when "frontend" + "backend" detected)
backend/
├── src/
│   ├── models/
│   ├── services/
│   └── api/
└── tests/

frontend/
├── src/
│   ├── components/
│   ├── pages/
│   └── services/
└── tests/

# [REMOVE IF UNUSED] Option 3: Mobile + API (when "iOS/Android" detected)
api/
└── [same as backend above]

ios/ or android/
└── [platform-specific structure: feature modules, UI flows, platform tests]
```

**Structure Decision**: [Document the selected structure and reference the real
directories captured above]

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| [e.g., 4th project] | [current need] | [why 3 projects insufficient] |
| [e.g., Repository pattern] | [specific problem] | [why direct DB access insufficient] |
