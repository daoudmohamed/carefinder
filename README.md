# CareFinder

CareFinder is a portfolio-grade cloud-native healthcare practitioner search
platform. This repository starts with the first demonstrable vertical slice:
register a public practitioner directory record, emit an event, project it into
search, and find it through a paginated search API.

## Applications

- `practitioner-api`: registers practitioners, persists PostgreSQL source-of-truth data, emits practitioner events, and exposes demonstration status.
- `practitioner-indexer`: consumes practitioner events and maintains the Elasticsearch projection idempotently.
- `practitioner-search-api`: searches the Elasticsearch projection by specialty, city, or both with display-name sorting and pagination.

## Local Startup

```bash
docker compose -f docker/docker-compose.yml up -d
```

```bash
./gradlew :apps:practitioner-api:quarkusDev
./gradlew :apps:practitioner-indexer:quarkusDev
./gradlew :apps:practitioner-search-api:quarkusDev
```

Run tests:

```bash
./gradlew test
```

## Architecture

```mermaid
flowchart LR
    Admin[Administrator] --> API[practitioner-api]
    API --> PG[(PostgreSQL)]
    API -- PractitionerCreated<br/>Kafka key aggregateId --> Kafka[(Kafka)]
    Kafka --> Indexer[practitioner-indexer]
    Indexer --> ES[(Elasticsearch practitioners index)]
    User[User] --> SearchAPI[practitioner-search-api]
    SearchAPI --> ES
    Reviewer[Reviewer] --> API
```

PostgreSQL is the transactional source of truth. Elasticsearch is an
asynchronous searchable projection. Kafka events use the CareFinder envelope and
consumers must be idempotent.

## Current Feature

See [specs/001-practitioner-search-slice/plan.md](specs/001-practitioner-search-slice/plan.md).
