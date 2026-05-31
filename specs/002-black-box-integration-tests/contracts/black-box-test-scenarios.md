# Contract: Black-Box Test Scenarios

This contract documents the externally observable scenarios that the
implementation must test. It complements the existing HTTP OpenAPI contracts and
`contracts/kafka/practitioner-created-event.schema.json`.

## Shared Rules

- Final behavioral assertions in full-platform E2E tests are made through HTTP.
- PostgreSQL, Kafka, and Elasticsearch inspection is allowed for per-service
  evidence and diagnostics.
- Every asynchronous assertion uses Awaitility with explicit timeout and success
  condition.
- Tests do not use `Thread.sleep`.
- Tests prepare unique practitioner identifiers and do not depend on execution
  order.
- WireMock is not used for this MVP.

## Practitioner API Scenarios

### Registration

1. Send `POST /admin/practitioners`.
2. Expect HTTP 201.
3. Extract `practitionerId` from the response.
4. Verify source-of-truth PostgreSQL persistence as service-level evidence.

### Event Publication

1. Register a practitioner.
2. Observe a `PractitionerCreated` event from the real broker.
3. Validate the envelope and payload against the shared JSON schema.

## Practitioner Indexer Scenarios

### Valid Event Projection

1. Publish a valid `PractitionerCreated` event.
2. Await Elasticsearch practitioner projection.
3. Verify `processed-practitioner-events` contains the eventId.

### Durable Duplicate Delivery

1. Publish a valid event.
2. Await projection and processed-event record.
3. Publish the same event again.
4. Verify projected fields and result cardinality remain unchanged.
5. Restart indexer where lifecycle control is required.
6. Publish the same event again.
7. Verify the duplicate remains safe after restart.

### Aggregate Version Protection

1. Project a practitioner with a newer `aggregateVersion`.
2. Publish an older event for the same practitioner.
3. Verify the older event does not overwrite the projection.

### Invalid Event Rejection

1. Publish an event that violates the shared schema.
2. Verify explicit rejection behavior.
3. Verify no valid practitioner projection is created from that event.

## Practitioner Search API Scenarios

### Search

1. Prepare projected practitioners in real Elasticsearch.
2. Call `GET /practitioners/search?specialty=...`.
3. Call `GET /practitioners/search?city=...`.
4. Call `GET /practitioners/search?specialty=...&city=...`.
5. Verify each response contains only matching practitioners.

### Pagination

1. Prepare more matching practitioners than the requested page size.
2. Request a page.
3. Verify page boundaries and pagination metadata.

### Projection Status

1. Prepare a known projection.
2. Call `GET /admin/projections/practitioners/{id}` and expect HTTP 200.
3. Call the same endpoint for an unknown identifier and expect HTTP 404.

## Full Platform E2E Scenario

1. Start PostgreSQL, Kafka-compatible broker, Elasticsearch, `practitioner-api`,
   `practitioner-indexer`, and `practitioner-search-api`.
2. Send `POST /admin/practitioners` to `practitioner-api`.
3. Assert HTTP 201 and retain `practitionerId`.
4. Poll `GET /admin/projections/practitioners/{id}` on
   `practitioner-search-api` until HTTP 200.
5. Call `GET /practitioners/search?specialty=CARDIOLOGY&city=PARIS`.
6. Assert the registered practitioner appears in the HTTP response.

## Required Timeout Diagnostics

Timeout failures must identify the service, endpoint, practitionerId, eventId,
aggregateVersion, last observed HTTP response, and last observed Elasticsearch
state when infrastructure diagnostics are needed.
