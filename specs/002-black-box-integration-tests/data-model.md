# Data Model: Black-Box Integration Tests

This feature does not add production domain entities. It defines test fixtures
and observable evidence records used by per-service and full-platform
verification.

## Practitioner Test Fixture

Represents practitioner data prepared by each test.

| Field | Type | Rules |
|-------|------|-------|
| `practitionerId` | UUID string | Unique per test; retained for later lookup |
| `npi` | string | Unique per test when supplied |
| `firstName` | string | Non-empty |
| `lastName` | string | Non-empty |
| `specialty` | string | Test-specific value, e.g. `CARDIOLOGY` |
| `city` | string | Test-specific value, e.g. `PARIS` |
| `teleconsultationEnabled` | boolean | Asserted in registration/search payloads |

## Practitioner Event Evidence

Represents the emitted or injected Kafka event used to prove asynchronous
publication and consumption.

| Field | Type | Rules |
|-------|------|-------|
| `eventId` | UUID string | Unique per event; duplicate-delivery tests reuse it intentionally |
| `eventType` | string | Must be `PractitionerCreated` |
| `aggregateId` | UUID string | Matches `practitionerId` |
| `aggregateVersion` | integer | Positive; stale-version tests use lower value after newer projection exists |
| `occurredAt` | timestamp | ISO-8601 |
| `schemaVersion` | integer/string | Must match shared schema expectations |
| `payload` | object | Conforms to `contracts/kafka/practitioner-created-event.schema.json` |

## Projection Evidence

Represents the Elasticsearch practitioner projection observed directly by
service-level tests or through HTTP by E2E tests.

| Field | Type | Rules |
|-------|------|-------|
| `practitionerId` | UUID string | Matches fixture |
| `displayName` | string | Derived from first and last name |
| `specialty` | string | Matches fixture |
| `city` | string | Matches fixture |
| `teleconsultationEnabled` | boolean | Matches fixture |
| `aggregateVersion` | integer | Prevents stale overwrites |

## Processed Event Evidence

Represents durable idempotency evidence in `processed-practitioner-events`.

| Field | Type | Rules |
|-------|------|-------|
| `eventId` | UUID string | Elasticsearch document ID |
| `aggregateId` | UUID string | Matches event `aggregateId` |
| `aggregateVersion` | integer | Matches processed event |
| `eventType` | string | Must be `PractitionerCreated` |
| `processedAt` | timestamp | Present after successful processing |

## Bounded Polling Window

Represents an Awaitility policy used for eventual consistency.

| Field | Type | Rules |
|-------|------|-------|
| `timeout` | duration | Explicit maximum wait |
| `pollInterval` | duration | Explicit polling cadence |
| `successCondition` | description | Observable condition such as HTTP 200 or projection field match |
| `lastObservedState` | diagnostic object | Captured on timeout for failure messages |

## Diagnostic Context

Represents failure data included when asynchronous propagation fails.

| Field | Type | Rules |
|-------|------|-------|
| `service` | string | Service under verification |
| `endpoint` | string | HTTP endpoint involved, when applicable |
| `practitionerId` | UUID string | Present when known |
| `eventId` | UUID string | Present when known |
| `aggregateVersion` | integer | Present when relevant |
| `lastHttpResponse` | string/object | Status and body observed by REST Assured |
| `lastElasticsearchState` | string/object | Projection or processed-event state when diagnostics require it |

## State Transitions

1. Practitioner fixture prepared with unique identifiers.
2. Registration submitted or event published.
3. Persistence/event/projection evidence observed.
4. Awaitility polls until projection/search success condition passes.
5. Diagnostics are emitted if the bounded polling window expires.
