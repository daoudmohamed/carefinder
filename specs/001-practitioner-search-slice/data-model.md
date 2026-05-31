# Data Model: Practitioner Search Vertical Slice

## Practitioner

Authoritative public practitioner directory record owned by `practitioner-api`
and persisted in PostgreSQL.

| Field | Type | Rules |
|-------|------|-------|
| practitionerId | UUID | Stable practitioner identifier generated or accepted during registration; unique |
| npi | String | Required for this MVP, exactly 10 digits, unique canonical external identifier |
| firstName | String | Required, non-blank |
| lastName | String | Required, non-blank |
| specialty | String | Required, non-blank, normalized for case-insensitive match |
| city | String | Required, non-blank, normalized for case-insensitive match |
| teleconsultationEnabled | Boolean | Required |
| aggregateVersion | Long | Starts at 1 for creation |
| createdAt | Instant | Set when registration is persisted |

### Validation

- Missing required fields are rejected.
- NPI must be exactly 10 digits.
- Duplicate practitioner identifiers are rejected.
- Duplicate NPIs are rejected.
- Practitioner updates and deletions are out of scope.

### State

```text
Not Registered -> Registered
```

No other lifecycle states are introduced in this feature.

## PractitionerCreated Event

Kafka event emitted after successful practitioner persistence. The
version-controlled contract is `contracts/kafka/practitioner-created-event.schema.json`.
The Kafka payload intentionally uses `practitionerId` and does not require NPI in
this MVP contract.

| Envelope Field | Type | Rules |
|----------------|------|-------|
| eventId | UUID | Globally unique event identifier |
| eventType | String | `PractitionerCreated` |
| aggregateId | UUID | Practitioner identifier; also Kafka message key |
| aggregateVersion | Long | `1` for creation |
| occurredAt | Instant | Time event was created |
| schemaVersion | Integer | `1` |
| payload | Object | Public directory snapshot |

| Payload Field | Type | Rules |
|---------------|------|-------|
| practitionerId | UUID | Required; matches `aggregateId` |
| firstName | String | Required |
| lastName | String | Required |
| specialty | String | Required |
| city | String | Required |
| teleconsultationEnabled | Boolean | Required |

## Practitioner Search Document

Elasticsearch projection maintained by `practitioner-indexer` in the
`practitioners` index. Elasticsearch is not the transactional source of truth.

| Field | Type | Rules |
|-------|------|-------|
| practitionerId | UUID | Elasticsearch document ID and public identifier returned by search |
| displayName | String | First name + space + last name |
| specialty | String | Searchable exact case-insensitive field |
| city | String | Searchable exact case-insensitive field |
| teleconsultationEnabled | Boolean | Returned in search results |
| aggregateVersion | Long | Most recent aggregate version projected |
| lastEventId | UUID | Most recent processed event for this document |
| projectedAt | Instant | Time projection was updated |

### Projection Rules

- Upsert by `practitionerId`.
- Inspect the current projection before writing.
- Do not overwrite an existing projection when the incoming `aggregateVersion`
  is less than or equal to the indexed `aggregateVersion`.
- Search result ordering uses `displayName` ascending, case-insensitive.

## Processed Practitioner Event

Durable idempotency record owned by `practitioner-indexer` and stored in the
Elasticsearch index `processed-practitioner-events`. The Elasticsearch document
ID is `eventId`.

| Field | Type | Rules |
|-------|------|-------|
| eventId | UUID | Unique processed event identifier and document ID |
| aggregateId | UUID | Practitioner aggregate id |
| aggregateVersion | Long | Event aggregate version |
| eventType | String | `PractitionerCreated` for this feature |
| processedAt | Instant | Time the event was successfully processed |

### Idempotency Flow

1. Check whether `eventId` already exists in `processed-practitioner-events`.
2. If it exists, acknowledge and ignore the duplicate safely.
3. If it does not exist, inspect the current practitioner projection.
4. Do not overwrite an existing projection when the incoming `aggregateVersion`
   is less than or equal to the indexed `aggregateVersion`.
5. Otherwise, upsert the practitioner projection.
6. Persist the processed-event record.

The projection write and processed-event write are not transactionally atomic in
Elasticsearch. The MVP remains safe because projection updates are deterministic
upserts and `aggregateVersion` prevents stale overwrites.

## Projection Verification View

Read-only technical demonstration endpoint owned by `practitioner-search-api`.
It reads Elasticsearch directly and does not call another microservice.

| Field | Type | Meaning |
|-------|------|---------|
| practitionerId | UUID | Practitioner identifier |
| displayName | String | Projected display name |
| specialty | String | Projected specialty |
| city | String | Projected city |
| teleconsultationEnabled | Boolean | Projected teleconsultation flag |
| aggregateVersion | Long | Indexed aggregate version |
| projectedAt | Instant | Projection update timestamp |

`practitioner-api` exposes `GET /admin/practitioners/{id}` only to prove
PostgreSQL persistence. `practitioner-indexer` exposes health endpoints only.
