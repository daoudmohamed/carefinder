# Feature Specification: Practitioner Search Vertical Slice

**Feature Branch**: `001-practitioner-search-slice`

**Created**: 2026-05-31

**Status**: Draft

**Input**: User description: "Build the first demonstrable vertical slice of CareFinder. CareFinder helps users find healthcare practitioners. An administrator must be able to register a practitioner with a unique identifier, first name, last name, specialty, city, and whether teleconsultation is available. After registration, the practitioner must become searchable asynchronously. A user must be able to search practitioners by specialty, city, or both specialty and city. The search results must include practitioner identifier, display name, specialty, city, and teleconsultation availability. The registration operation must not wait for the search index update. Temporary eventual consistency is acceptable. The system must expose enough information to demonstrate persistence, event emission, event consumption, projection update, and search API discovery. Out of scope: authentication, authorization, appointment booking, complex availability management, geographic radius search, autocomplete, practitioner updates and deletions, Outbox Pattern, dead-letter queues, retries, Kubernetes deployment, frontend development."

## Clarifications

### Session 2026-05-31

- Q: What practitioner identifiers are stored in the MVP? → A: A stable practitionerId plus NPI as the canonical external identifier for US practitioners.
- Q: How should reviewers verify the end-to-end demonstration state? → A: Use service-owned endpoints for PostgreSQL persistence, Elasticsearch projection visibility, and search discovery by practitionerId.
- Q: What practitioner data must the registration event carry for search projection? → A: practitionerId, names, specialty, city, and teleconsultation availability.
- Q: How should matching search results be ordered? → A: Display name ascending.
- Q: Should search results support pagination in v1? → A: Yes, use limit and offset pagination.
- Q: Who owns demonstration projection verification? → A: `practitioner-search-api` exposes `GET /admin/projections/practitioners/{id}` and reads Elasticsearch directly.
- Q: How is indexer idempotency made durable? → A: Store processed event records in Elasticsearch index `processed-practitioner-events` by `eventId`.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Register a Practitioner (Priority: P1)

An administrator registers a healthcare practitioner with the minimum public
directory information needed for users to find them later.

**Why this priority**: Registration creates the authoritative practitioner
record and is required before any search result can exist.

**Independent Test**: Register one practitioner and verify the practitioner can
be retrieved or observed as persisted with the same practitioner id, NPI, name,
specialty, city, and teleconsultation availability.

**Required Test Coverage**: Domain unit tests for practitioner registration
rules; integration tests proving practitioner persistence and event emission
with the search projection payload defined by the shared Kafka contract.

**Acceptance Scenarios**:

1. **Given** no practitioner exists with practitioner id
   `11111111-1111-1111-1111-111111111111`, **When** an administrator registers
   that identifier with NPI `1234567890`, first name, last name, specialty, city,
   and teleconsultation enabled, **Then** the practitioner is persisted with
   exactly those public directory attributes.
2. **Given** a practitioner already exists with practitioner id
   `11111111-1111-1111-1111-111111111111`, **When** an administrator registers
   another practitioner with the same id or NPI, **Then**
   the registration is rejected and the existing practitioner record is not
   changed.
3. **Given** a practitioner registration succeeds, **When** the administrator
   receives the registration result, **Then** the result confirms persistence
   without waiting for the practitioner to appear in search results.

---

### User Story 2 - Search Practitioners (Priority: P2)

A user searches public practitioner directory results by specialty, city, or
both specialty and city.

**Why this priority**: Search is the primary user value of CareFinder and proves
that registered practitioners can be discovered.

**Independent Test**: Use already searchable practitioners and verify that
specialty-only, city-only, and combined searches return only matching results
with the required public directory fields.

**Required Test Coverage**: Domain unit tests for search filter interpretation;
integration tests proving searchable projection queries by specialty, city, and
both filters.

**Acceptance Scenarios**:

1. **Given** searchable practitioners exist across multiple specialties, **When**
   a user searches by specialty, **Then** every returned practitioner has that
   specialty.
2. **Given** searchable practitioners exist across multiple cities, **When** a
   user searches by city, **Then** every returned practitioner is in that city.
3. **Given** searchable practitioners exist across multiple specialties and
   cities, **When** a user searches by both specialty and city, **Then** every
   returned practitioner matches both filters.
4. **Given** no practitioners match the submitted filters, **When** a user
   searches, **Then** the user receives an empty result set rather than an error.
5. **Given** multiple practitioners match the submitted filters, **When** a user
   searches, **Then** results are ordered by display name ascending.
6. **Given** more practitioners match than the requested page size, **When** a
   user searches with limit and offset, **Then** the user receives only the
   requested page of ordered results and enough page information to request the
   next page.

---

### User Story 3 - Demonstrate Asynchronous Search Projection (Priority: P3)

A reviewer demonstrates the complete vertical slice: registration persists the
practitioner, emits an event, consumes the event, updates the search projection,
and makes the practitioner findable through search.

**Why this priority**: This proves the first cloud-native slice works end to end
while keeping registration independent from search indexing.

**Independent Test**: Register one practitioner, read the persisted practitioner
from the registration service by internal id, poll the search service projection
admin view by the same id until visible, and then find the practitioner through
search.

**Required Test Coverage**: Integration tests proving event emission, event
consumption of the shared Kafka payload, idempotent projection update, and
eventual search discovery.

**Acceptance Scenarios**:

1. **Given** a valid practitioner registration request, **When** registration
   succeeds through `POST /admin/practitioners`, **Then** the response includes
   the internal practitioner id and confirms persistence/event acceptance.
2. **Given** registration succeeded, **When** a reviewer calls
   `GET /admin/practitioners/{id}`, **Then** the registration service returns
   the PostgreSQL-backed practitioner record.
3. **Given** the registration event was consumed, **When** a reviewer polls
   `GET /admin/projections/practitioners/{id}`, **Then** the search service
   returns the Elasticsearch projection without calling another microservice.
4. **Given** the projection is visible, **When** a user searches with matching
   specialty and city, **Then** the practitioner appears in the paginated search
   results.
5. **Given** registration has succeeded but projection has not completed yet,
   **When** a user immediately searches for the practitioner, **Then** the
   practitioner may be absent temporarily without causing registration failure.

### Edge Cases

- Registration with a missing practitioner id, NPI, first name, last name,
  specialty, city, or teleconsultation availability is rejected.
- Registration with a practitioner id or NPI that is not valid is rejected.
- Registration with a duplicate practitioner id or NPI is rejected.
- Search with neither specialty nor city is rejected because this first feature
  only supports filtered searches.
- Search with filters that have no matches returns an empty result set.
- A registration event delivered more than once does not create duplicate search
  results or corrupt the projection.
- A duplicate event delivered after the indexer restarts is still ignored based
  on a durable processed-event record.
- An older aggregate version never overwrites a newer practitioner projection.
- Search results may temporarily omit a newly registered practitioner until the
  asynchronous projection completes.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST allow an administrator to register a practitioner with
  a unique practitioner id, NPI, first name, last name, specialty, city, and
  teleconsultation availability.
- **FR-002**: System MUST reject practitioner registration when any required
  field is missing or invalid.
- **FR-003**: System MUST reject practitioner registration when the practitioner
  id or NPI is invalid or already registered.
- **FR-004**: System MUST persist the registered practitioner as public
  practitioner directory data.
- **FR-005**: System MUST emit a practitioner registration event after successful
  persistence using the shared schema at `contracts/kafka/practitioner-created-event.schema.json`.
- **FR-006**: The practitioner registration event payload MUST contain
  practitionerId, firstName, lastName, specialty, city, and
  teleconsultationEnabled.
- **FR-007**: System MUST complete the registration operation without waiting
  for the search projection to update.
- **FR-008**: System MUST consume practitioner registration events and update the
  searchable practitioner projection asynchronously.
- **FR-009**: The indexer MUST store one processed-event document per
  successfully processed event in Elasticsearch index
  `processed-practitioner-events`, using eventId as the document id.
- **FR-010**: Each processed-event document MUST contain eventId, aggregateId,
  aggregateVersion, eventType, and processedAt.
- **FR-011**: The practitioner Elasticsearch projection MUST store
  aggregateVersion and MUST NOT be overwritten when an incoming event has an
  aggregateVersion less than or equal to the indexed aggregateVersion.
- **FR-012**: The indexer MUST handle duplicate delivery by checking eventId in
  `processed-practitioner-events`, acknowledging already-processed events, and
  leaving the practitioner projection unchanged.
- **FR-013**: The indexer MUST document that processed-event and practitioner
  projection writes are not transactionally atomic; deterministic upserts plus
  aggregateVersion prevent stale overwrites in this MVP.
- **FR-014**: Users MUST be able to search practitioners by specialty, city, or
  both specialty and city.
- **FR-015**: Search results MUST include practitioner id, display name,
  specialty, city, and teleconsultation enabled.
- **FR-016**: Display name MUST be formed from the registered first name and last
  name in that order.
- **FR-017**: Search with no specialty and no city MUST be rejected.
- **FR-018**: Search with no matching practitioners MUST return an empty result
  set.
- **FR-019**: Search results MUST be ordered by display name ascending.
- **FR-020**: Search MUST support limit and offset pagination.
- **FR-021**: Paginated search responses MUST include the returned items, the
  applied limit, the applied offset, and whether additional matching results are
  available.
- **FR-022**: System MUST expose observable evidence of the complete
  asynchronous vertical slice: persistence, event acceptance, event consumption,
  projection update, and search discovery.
- **FR-023**: The concrete projection verification mechanism MUST be
  `GET /admin/projections/practitioners/{id}` in `practitioner-search-api`,
  reading Elasticsearch directly and not calling another microservice.
- **FR-024**: `practitioner-api` MUST expose `GET /admin/practitioners/{id}` to
  prove PostgreSQL persistence and MUST NOT read Elasticsearch.
- **FR-025**: `practitioner-indexer` MUST expose health endpoints only.
- **FR-026**: System MUST expose documentation for external service behavior and
  practitioner registration event contract for this feature.
- **FR-027**: System MUST expose health information sufficient to demonstrate
  that the vertical slice is available during local review.

### Scope Boundaries

- This feature handles public practitioner directory data only.
- Authentication and authorization are out of scope; administrator and user
  roles describe feature intent, not access control.
- Appointment booking, complex availability management, geographic radius
  search, autocomplete, practitioner updates, and practitioner deletions are out
  of scope.
- Outbox Pattern, dead-letter queues, retries, Kubernetes deployment, and
  frontend development are out of scope.
- Temporary eventual consistency between registration and search is acceptable.

### Key Entities *(include if feature involves data)*

- **Practitioner**: Public directory record with unique practitioner id, NPI,
  first name, last name, specialty, city, and teleconsultation availability.
- **Practitioner Registration Event**: Notification that a practitioner was
  registered. It follows `contracts/kafka/practitioner-created-event.schema.json`
  and carries practitionerId, firstName, lastName, specialty, city, and
  teleconsultationEnabled.
- **Search Result**: Public directory view containing practitioner id,
  display name, specialty, city, and teleconsultation enabled.
- **Projection Evidence**: Demonstration information showing that persistence,
  event emission, event consumption, projection update, and search discovery
  occurred for a registered practitioner.
- **Processed Practitioner Event**: Durable Elasticsearch document in
  `processed-practitioner-events` keyed by eventId with eventId, aggregateId,
  aggregateVersion, eventType, and processedAt.
- **Projection Verification**: Read-only admin view in practitioner-search-api
  keyed by practitioner id that proves the Elasticsearch projection exists.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A reviewer can register a valid practitioner and observe confirmed
  persistence in under 2 minutes.
- **SC-002**: Registration confirmation is returned before search discovery is
  required, demonstrating non-blocking projection behavior in 100% of review
  runs.
- **SC-003**: A newly registered practitioner becomes findable through matching
  search filters within 30 seconds during local demonstration.
- **SC-004**: Specialty-only, city-only, and combined specialty/city searches
  return only matching practitioners in 100% of acceptance test cases.
- **SC-005**: Search results expose exactly the required public fields for each
  practitioner in 100% of acceptance test cases.
- **SC-006**: Duplicate processing of the same registration event leaves exactly
  one searchable result for the practitioner in 100% of idempotency tests.
- **SC-007**: Duplicate delivery after an indexer restart still leaves the
  projection unchanged and records no second processed-event document in 100% of
  restart idempotency tests.
- **SC-008**: Searches with multiple matching practitioners return results in
  display-name ascending order in 100% of acceptance test cases.
- **SC-009**: Paginated searches return the requested slice of ordered matching
  results with correct page information in 100% of pagination acceptance tests.
- **SC-010**: An older aggregateVersion never overwrites a newer projection in
  100% of stale-event tests.
- **SC-011**: For each successful end-to-end demonstration run, the reviewer can
  prove persistence via `GET /admin/practitioners/{id}`, projection visibility
  via `GET /admin/projections/practitioners/{id}`, and search discovery via
  `GET /practitioners/search`.

## Assumptions

- Practitioner records store both `practitionerId` and NPI. `practitionerId` is
  the aggregate identifier used by Kafka and API path lookups; NPI is the
  canonical external identifier for US practitioners and is unique when present.
- Specialty and city matching are exact, case-insensitive text matches for this
  first feature.
- Teleconsultation enabled is a required boolean value.
- Search result display names are compared case-insensitively for ordering.
- Default pagination values are chosen during planning, but every search request
  can specify limit and offset.
- Schema Registry is deferred; JSON schema files are version-controlled contract
  artifacts for this MVP.
- Local demonstration uses public practitioner directory data only and does not
  include patient data or protected health information.
