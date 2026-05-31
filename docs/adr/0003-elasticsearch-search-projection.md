# ADR 0003: Elasticsearch as Search Projection

## Status

Accepted

## Context

Users need to search practitioners by specialty and city with ordered paginated
results. PostgreSQL remains authoritative, but search queries should be served
from a read projection.

## Decision

Use Elasticsearch for the `practitioners` search projection. Maintain the index
from Kafka practitioner events through `practitioner-indexer`. Upsert projection
documents idempotently and keep duplicate event processing from creating
duplicate search results.

## Consequences

- Search is eventually consistent with registration.
- The indexer owns projection update logic.
- Advanced search capabilities are deferred.
