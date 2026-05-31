# ADR 0002: Kafka for Practitioner Registration Events

## Status

Accepted

## Context

The registration operation must not wait for search indexing. The system must
demonstrate event emission, event consumption, and projection update.

## Decision

Emit a `PractitionerCreated` Kafka event after successful persistence. Use the
CareFinder event envelope and use `aggregateId` as the Kafka message key. The
payload carries the complete public directory snapshot needed by search.

## Consequences

- Search projection is asynchronous and decoupled from registration.
- Event contracts can drive producer and consumer tests.
- Outbox Pattern, retries, and dead-letter queues are intentionally deferred.
