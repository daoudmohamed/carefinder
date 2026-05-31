# ADR 0002: Kafka for Practitioner Registration Events

## Status

Accepted

## Context

The registration operation must not wait for search indexing. The system must
demonstrate event emission, event consumption, and projection update.

## Decision

Emit a `PractitionerCreated` Kafka event after successful persistence. Use the
CareFinder event envelope and use `aggregateId` as the Kafka message key. The
payload carries the public directory fields needed by search in this MVP.

The shared version-controlled event contract is
`contracts/kafka/practitioner-created-event.schema.json`. Producer tests in
`practitioner-api` validate emitted events against the schema. Consumer tests in
`practitioner-indexer` validate schema compatibility, successful
deserialization of a valid event, and rejection of invalid events.

Schema Registry is intentionally not introduced in this MVP. Schema evolution
expectations are documented in repository docs and can be enforced by a Schema
Registry in a later iteration.

## Consequences

- Search projection is asynchronous and decoupled from registration.
- Event contracts can drive producer and consumer tests.
- Outbox Pattern, retries, dead-letter queues, and Schema Registry are
  intentionally deferred.
