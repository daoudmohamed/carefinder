# Feature Specification: Practitioner Search Vertical Slice

**Feature Branch**: `001-practitioner-search-slice`

**Created**: 2026-05-31

**Status**: Draft

**Input**: User description: "Build the first demonstrable vertical slice of CareFinder. CareFinder helps users find healthcare practitioners. An administrator must be able to register a practitioner with a unique identifier, first name, last name, specialty, city, and whether teleconsultation is available. After registration, the practitioner must become searchable asynchronously. A user must be able to search practitioners by specialty, city, or both specialty and city. The search results must include practitioner identifier, display name, specialty, city, and teleconsultation availability. The registration operation must not wait for the search index update. Temporary eventual consistency is acceptable. The system must expose enough information to demonstrate persistence, event emission, event consumption, projection update, and search API discovery. Out of scope: authentication, authorization, appointment booking, complex availability management, geographic radius search, autocomplete, practitioner updates and deletions, Outbox Pattern, dead-letter queues, retries, Kubernetes deployment, frontend development."

## Clarifications

### Session 2026-05-31

- Q: What does the administrator-supplied practitioner identifier represent? → A: NPI.
- Q: How should reviewers verify the end-to-end demonstration state? → A: Provide a read-only status view per NPI showing persisted, event emitted, event consumed, projection updated, and searchable.
- Q: What practitioner data must the registration event carry for search projection? → A: NPI, names, specialty, city, and teleconsultation availability.
- Q: How should matching search results be ordered? → A: Display name ascending.
- Q: Should search results support pagination in v1? → A: Yes, use limit and offset pagination.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Register a Practitioner (Priority: P1)

An administrator registers a healthcare practitioner with the minimum public
directory information needed for users to find them later.

**Why this priority**: Registration creates the authoritative practitioner
record and is required before any search result can exist.

**Independent Test**: Register one practitioner and verify the practitioner can
be retrieved or observed as persisted with the same NPI, name, specialty,
city, and teleconsultation availability.

**Required Test Coverage**: Domain unit tests for practitioner registration
rules; integration tests proving practitioner persistence and event emission
with the complete public directory snapshot.

**Acceptance Scenarios**:

1. **Given** no practitioner exists with NPI `1234567890`, **When** an
   administrator registers `1234567890` with first name, last name, specialty, city,
   and teleconsultation availability, **Then** the practitioner is persisted
   with exactly those public directory attributes.
2. **Given** a practitioner already exists with NPI `1234567890`, **When** an
   administrator registers another practitioner with NPI `1234567890`, **Then**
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

**Independent Test**: Register one practitioner, observe persistence and event
flow, wait until projection completion is observable, and then find the
practitioner through search. The demonstration status for that NPI shows each
step as complete.

**Required Test Coverage**: Integration tests proving event emission, event
consumption of the public directory snapshot, idempotent projection update, and
eventual search discovery.

**Acceptance Scenarios**:

1. **Given** a valid practitioner registration request, **When** registration
   succeeds, **Then** the demonstration evidence shows the practitioner was
   persisted and an event was emitted.
2. **Given** a practitioner registration event was emitted, **When** the event is
   consumed, **Then** the demonstration evidence shows the event was processed
   and the search projection was updated.
3. **Given** the search projection has processed the registration event, **When**
   a user searches using matching filters, **Then** the practitioner appears in
   the search results.
4. **Given** registration has succeeded but projection has not completed yet,
   **When** a user immediately searches for the practitioner, **Then** the
   practitioner may be absent temporarily without causing registration failure.
5. **Given** a reviewer requests the demonstration status for a registered NPI,
   **When** the vertical slice has processed the registration end to end, **Then**
   the status shows persisted, event emitted, event consumed, projection
   updated, and searchable as complete.

### Edge Cases

- Registration with a missing NPI, first name, last name, specialty,
  city, or teleconsultation availability is rejected.
- Registration with a practitioner NPI that is not valid is rejected.
- Registration with a duplicate NPI is rejected.
- Search with neither specialty nor city is rejected because this first feature
  only supports filtered searches.
- Search with filters that have no matches returns an empty result set.
- A registration event delivered more than once does not create duplicate search
  results or corrupt the projection.
- Search results may temporarily omit a newly registered practitioner until the
  asynchronous projection completes.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST allow an administrator to register a practitioner with
  a unique NPI, first name, last name, specialty, city, and
  teleconsultation availability.
- **FR-002**: System MUST reject practitioner registration when any required
  field is missing or invalid.
- **FR-003**: System MUST reject practitioner registration when the NPI is not
  exactly 10 digits or is already registered.
- **FR-004**: System MUST persist the registered practitioner as public
  practitioner directory data.
- **FR-005**: System MUST emit a practitioner registration event after successful
  persistence containing NPI, first name, last name, specialty, city, and
  teleconsultation availability.
- **FR-006**: System MUST complete the registration operation without waiting
  for the search projection to update.
- **FR-007**: System MUST consume practitioner registration events and update the
  searchable practitioner projection asynchronously.
- **FR-008**: System MUST ensure duplicate delivery of the same registration
  event does not create duplicate search results or corrupt projection data.
- **FR-009**: Users MUST be able to search practitioners by specialty, city, or
  both specialty and city.
- **FR-010**: Search results MUST include practitioner NPI, display name,
  specialty, city, and teleconsultation availability.
- **FR-011**: Display name MUST be formed from the registered first name and last
  name in that order.
- **FR-012**: Search with no specialty and no city MUST be rejected.
- **FR-013**: Search with no matching practitioners MUST return an empty result
  set.
- **FR-014**: Search results MUST be ordered by display name ascending.
- **FR-015**: Search MUST support limit and offset pagination.
- **FR-016**: Paginated search responses MUST include the returned items, the
  applied limit, the applied offset, and whether additional matching results are
  available.
- **FR-017**: System MUST expose demonstration evidence that shows practitioner
  persistence, event emission, event consumption, projection update, and search
  discovery.
- **FR-018**: System MUST provide a read-only demonstration status for a
  practitioner NPI showing whether persistence, event emission, event
  consumption, projection update, and search discovery have completed.
- **FR-019**: System MUST expose documentation for external service behavior and
  practitioner registration event contract for this feature.
- **FR-020**: System MUST expose health information sufficient to demonstrate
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

- **Practitioner**: Public directory record with unique NPI,
  first name, last name, specialty, city, and teleconsultation availability.
- **Practitioner Registration Event**: Notification that a practitioner was
  registered. It carries the public directory snapshot needed for search
  projection: NPI, first name, last name, specialty, city, and teleconsultation
  availability.
- **Search Result**: Public directory view containing practitioner NPI,
  display name, specialty, city, and teleconsultation availability.
- **Projection Evidence**: Demonstration information showing that persistence,
  event emission, event consumption, projection update, and search discovery
  occurred for a registered practitioner.
- **Demonstration Status**: Read-only view keyed by practitioner NPI that shows
  whether persistence, event emission, event consumption, projection update, and
  search discovery have completed.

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
- **SC-007**: For each successful end-to-end demonstration run, the status view
  shows all five demonstration steps as complete for the registered NPI.
- **SC-008**: Searches with multiple matching practitioners return results in
  display-name ascending order in 100% of acceptance test cases.
- **SC-009**: Paginated searches return the requested slice of ordered matching
  results with correct page information in 100% of pagination acceptance tests.

## Assumptions

- Practitioner identifiers are NPIs supplied by the administrator and are unique
  within CareFinder.
- Specialty and city matching are exact, case-insensitive text matches for this
  first feature.
- Teleconsultation availability is a required boolean value.
- Search result display names are compared case-insensitively for ordering.
- Default pagination values are chosen during planning, but every search request
  can specify limit and offset.
- Local demonstration uses public practitioner directory data only and does not
  include patient data or protected health information.
