# ADR 0003: Elasticsearch as Search Projection

## Status

Accepted

## Context

Users need to search practitioners by specialty and city with ordered paginated
results. PostgreSQL remains authoritative, but search queries should be served
from a read projection.

## Decision

Use Elasticsearch for the `practitioners` search projection. Maintain the index
from Kafka practitioner events through `practitioner-indexer`. Store
`aggregateVersion` in each projection document and reject incoming events whose
version is less than or equal to the indexed version.

Use a separate Elasticsearch index, `processed-practitioner-events`, for durable
consumer idempotency. Each processed-event document uses `eventId` as the
Elasticsearch document ID and stores `eventId`, `aggregateId`,
`aggregateVersion`, `eventType`, and `processedAt`.

## Consequences

- Search is eventually consistent with registration.
- The indexer owns projection update logic.
- Elasticsearch remains a projection and must not become the transactional
  source of truth for practitioner registrations.
- Advanced search capabilities are deferred.
