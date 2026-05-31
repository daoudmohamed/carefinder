<!--
Sync Impact Report
Version change: template -> 1.0.0
Modified principles:
- Template principle 1 -> I. Kotlin and Quarkus Native APIs
- Template principle 2 -> II. Hexagonal Microservice Boundaries
- Template principle 3 -> III. PostgreSQL Authority and Search Projection
- Template principle 4 -> IV. Documented Kafka Events and Idempotent Consumers
- Template principle 5 -> V. Independently Testable Stories
Added sections:
- Platform and Delivery Constraints
- Development Workflow and Scope Control
Removed sections:
- Placeholder template guidance
Templates requiring updates:
- ✅ .specify/templates/plan-template.md
- ✅ .specify/templates/spec-template.md
- ✅ .specify/templates/tasks-template.md
- ✅ .specify/templates/checklist-template.md
- ✅ .specify/extensions/git/commands/*.md (reviewed; no changes required)
- ✅ AGENTS.md (reviewed; no changes required)
Follow-up TODOs: None
-->

# CareFinder Constitution

## Core Principles

### I. Kotlin and Quarkus Native APIs
CareFinder services MUST use Java 21, Kotlin, Gradle Kotlin DSL, and Quarkus
native APIs. Spring compatibility annotations and Spring-style abstractions MUST
NOT be used unless a feature explicitly requests a migration example. Package
boundaries MUST be clear enough to distinguish domain, application ports,
adapters, configuration, and API entry points.

Rationale: The platform is a portfolio-grade cloud-native system. Native Quarkus
usage demonstrates the intended runtime model and avoids hiding Quarkus behavior
behind compatibility layers.

### II. Hexagonal Microservice Boundaries
Each microservice MUST apply hexagonal architecture. Domain logic MUST NOT
depend on Kafka, PostgreSQL, Elasticsearch, Quarkus REST, Panache, framework
annotations, generated transport models, or other adapter-specific APIs. Domain
rules belong in domain packages; application services coordinate use cases
through ports; adapters implement persistence, messaging, search, and HTTP
concerns at the edges.

Rationale: Practitioner search behavior must remain testable and portable even
when infrastructure, protocols, or deployment topology change.

### III. PostgreSQL Authority and Search Projection
PostgreSQL MUST be the transactional source of truth for practitioner data.
Elasticsearch MUST be treated only as a searchable projection derived from
PostgreSQL-backed state and Kafka events. Application behavior MUST NOT depend
on Elasticsearch as the authoritative record for practitioner identity,
availability, credentials, or other source data.

Rationale: Separating authority from projection prevents search indexing
concerns from corrupting transactional correctness.

### IV. Documented Kafka Events and Idempotent Consumers
Kafka events MUST use a documented envelope containing `eventId`, `eventType`,
`aggregateId`, `aggregateVersion`, `occurredAt`, `schemaVersion`, and `payload`.
Every event contract MUST define payload semantics and versioning expectations.
Consumers MUST be idempotent: duplicate delivery, replay, or out-of-order
already-applied events MUST NOT corrupt the Elasticsearch projection or produce
duplicate side effects.

Rationale: Kafka is an at-least-once integration boundary. Durable event
contracts and idempotent consumers are required for a reliable projection.

### V. Independently Testable Stories
Each user story MUST be independently testable and demonstrable. Domain logic
MUST have unit tests. PostgreSQL, Kafka, and Elasticsearch interactions MUST
have integration tests using reproducible local infrastructure. OpenAPI
documentation and health endpoints MUST be exposed and covered by verification
where a service has an HTTP API.

Rationale: The first implementation must remain small without sacrificing
confidence in the system's core contracts.

## Platform and Delivery Constraints

Local development infrastructure MUST be reproducible with Docker Compose or
Quarkus Dev Services. Specifications and implementation plans MUST prefer the
smallest useful slice and MUST defer authentication, Kubernetes, tracing
dashboards, the Outbox Pattern, retries, dead-letter queues, and advanced search
unless a separate specification explicitly includes them.

Important architectural decisions MUST be documented as ADR files under
`docs/adr/` or the feature's design documentation. ADRs MUST capture the
decision, status, context, consequences, and links to relevant specs or plans.

## Development Workflow and Scope Control

Feature specifications MUST describe user stories as independently testable
slices. Implementation plans MUST include a Constitution Check that verifies
Kotlin/Quarkus native usage, hexagonal boundaries, PostgreSQL authority,
Elasticsearch projection behavior, Kafka envelope compliance, idempotent
consumption, required tests, reproducible local infrastructure, OpenAPI, health
endpoints, ADR needs, and deferred-scope exclusions.

Task lists MUST include the tests required by this constitution before
implementation tasks for each story. Any intentional constitutional exception
MUST be recorded in the plan's Complexity Tracking table with a concrete reason
and a simpler alternative that was rejected.

## Governance

This constitution supersedes conflicting project guidance. Amendments require a
documented change to this file, an updated Sync Impact Report, review of affected
Spec Kit templates and runtime guidance, and a semantic version bump.

Versioning policy:
- MAJOR: backward-incompatible governance changes, removed principles, or
  redefined architectural authority.
- MINOR: new principles or materially expanded requirements.
- PATCH: clarifications, wording improvements, or non-semantic corrections.

Compliance review is mandatory during specification, planning, task generation,
and implementation review. Plans that violate a principle MUST either revise the
approach or document the violation in Complexity Tracking before work proceeds.

**Version**: 1.0.0 | **Ratified**: 2026-05-31 | **Last Amended**: 2026-05-31
