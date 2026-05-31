# Data Model: Practitioner Search Vertical Slice

## Practitioner

Authoritative public practitioner directory record owned by `practitioner-api`.

| Field | Type | Rules |
|-------|------|-------|
| id | UUID | Internal stable practitioner identifier generated on registration |
| npi | String | Required, exactly 10 digits, unique |
| firstName | String | Required, non-blank |
| lastName | String | Required, non-blank |
| specialty | String | Required, non-blank, normalized for case-insensitive match |
| city | String | Required, non-blank, normalized for case-insensitive match |
| teleconsultationAvailable | Boolean | Required |
| aggregateVersion | Long | Starts at 1 for creation |
| createdAt | Instant | Set when registration is persisted |

### Validation

- Missing required fields are rejected.
- NPI must be exactly 10 digits.
- Duplicate NPI is rejected.
- Practitioner updates and deletions are out of scope.

### State

```text
Not Registered -> Registered
```

No other lifecycle states are introduced in this feature.

## PractitionerCreated Event

Kafka event emitted after successful practitioner persistence.

| Envelope Field | Type | Rules |
|----------------|------|-------|
| eventId | UUID | Globally unique event identifier |
| eventType | String | `PractitionerCreated` |
| aggregateId | UUID | Internal practitioner id; also Kafka message key |
| aggregateVersion | Long | `1` for creation |
| occurredAt | Instant | Time event was created |
| schemaVersion | Integer | `1` |
| payload | Object | Public directory snapshot |

| Payload Field | Type | Rules |
|---------------|------|-------|
| npi | String | Required, exactly 10 digits |
| firstName | String | Required |
| lastName | String | Required |
| specialty | String | Required |
| city | String | Required |
| teleconsultationAvailable | Boolean | Required |

## Practitioner Search Document

Elasticsearch projection maintained by `practitioner-indexer`.

| Field | Type | Rules |
|-------|------|-------|
| practitionerId | UUID | Internal practitioner id from event aggregateId |
| npi | String | Public identifier shown in results |
| displayName | String | First name + space + last name |
| specialty | String | Searchable exact case-insensitive field |
| city | String | Searchable exact case-insensitive field |
| teleconsultationAvailable | Boolean | Returned in search results |
| lastEventId | UUID | Most recent processed event for this document |
| lastAggregateVersion | Long | Most recent aggregate version projected |
| projectedAt | Instant | Time projection was updated |

### Projection Rules

- Upsert by `practitionerId`.
- Do not create duplicates for repeated `eventId`.
- Do not overwrite a projection with an already processed event.
- Search result ordering uses `displayName` ascending, case-insensitive.

## Processed Event

Idempotency record owned by `practitioner-indexer`.

| Field | Type | Rules |
|-------|------|-------|
| eventId | UUID | Unique processed event identifier |
| aggregateId | UUID | Practitioner aggregate id |
| processedAt | Instant | Time the event was processed |

## Demonstration Status

Read-only view keyed by NPI.

| Field | Type | Meaning |
|-------|------|---------|
| npi | String | Practitioner NPI |
| persisted | Boolean | Practitioner exists in PostgreSQL |
| eventEmitted | Boolean | PractitionerCreated event has been produced |
| eventConsumed | Boolean | Indexer has processed the event |
| projectionUpdated | Boolean | Elasticsearch document exists or was updated |
| searchable | Boolean | Practitioner can be found with matching search filters |

Demonstration status is for local review only and is not a patient-facing
feature.
