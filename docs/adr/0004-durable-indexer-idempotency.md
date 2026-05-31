# ADR 0004: Durable Indexer Idempotency

## Status

Accepted

## Context

Kafka consumers must tolerate duplicate delivery. Duplicate delivery must also
remain safe after `practitioner-indexer` restarts, so in-memory duplicate
tracking is insufficient for the MVP.

## Decision

Store one processed-event document per successfully processed Kafka event in the
Elasticsearch index `processed-practitioner-events`. Use `eventId` as the
document ID and store `eventId`, `aggregateId`, `aggregateVersion`, `eventType`,
and `processedAt`.

Indexer processing must:

1. Check whether `eventId` already exists in `processed-practitioner-events`.
2. If it exists, acknowledge and ignore the duplicate safely.
3. If it does not exist, inspect the current practitioner projection.
4. Refuse to overwrite an existing projection when the incoming
   `aggregateVersion` is less than or equal to the indexed `aggregateVersion`.
5. Otherwise, upsert the practitioner projection.
6. Persist the processed-event record.

The practitioner projection stores `aggregateVersion`.

## Consequences

- Duplicate delivery cannot corrupt the Elasticsearch projection.
- Duplicate delivery remains safe across indexer restarts.
- Older aggregate versions cannot overwrite newer projections.
- The projection write and processed-event write are not transactionally atomic
  in Elasticsearch. This is accepted for the MVP because projection updates are
  deterministic upserts and `aggregateVersion` prevents stale overwrites.
- Outbox Pattern, retries, dead-letter queues, and additional transactional
  infrastructure remain deferred.
