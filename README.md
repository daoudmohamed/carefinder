# CareFinder

CareFinder is a portfolio-grade cloud-native healthcare practitioner search
platform. This repository starts with the first demonstrable vertical slice:
register a public practitioner directory record, emit an event, project it into
search, and find it through a paginated search API.

## Applications

- `practitioner-api`: registers practitioners, persists PostgreSQL source-of-truth data, emits practitioner events, and exposes an admin persistence lookup.
- `practitioner-indexer`: consumes practitioner events, maintains the Elasticsearch projection idempotently, and exposes health endpoints only.
- `practitioner-search-api`: searches the Elasticsearch projection by specialty, city, or both with pagination, and exposes an admin projection lookup.

## Local Startup

```bash
docker compose -f docker/docker-compose.yml up -d
```

```bash
./gradlew :apps:practitioner-api:quarkusDev
./gradlew :apps:practitioner-indexer:quarkusDev
./gradlew :apps:practitioner-search-api:quarkusDev
```

## Demo Flow

```bash
curl -s -X POST http://localhost:8080/admin/practitioners \
  -H 'Content-Type: application/json' \
  -d '{
    "practitionerId": "11111111-1111-1111-1111-111111111111",
    "npi": "1234567890",
    "firstName": "Ada",
    "lastName": "Lovelace",
    "specialty": "Cardiology",
    "city": "Tunis",
    "teleconsultationEnabled": true
  }'
```

```bash
curl -s http://localhost:8080/admin/practitioners/11111111-1111-1111-1111-111111111111
curl -s http://localhost:8082/admin/projections/practitioners/11111111-1111-1111-1111-111111111111
curl -s 'http://localhost:8082/practitioners/search?specialty=Cardiology&city=Tunis&limit=10&offset=0'
```

Run all tests:

```bash
./gradlew test
```

## Black-Box Integration Tests

Feature `002-black-box-integration-tests` adds a second verification layer:

- per-service `@QuarkusTest` integration tests with real PostgreSQL, Kafka, and
  Elasticsearch;
- packaged smoke tests with `@QuarkusIntegrationTest`;
- a dedicated `e2e-tests` module that verifies registration-to-search behavior
  through HTTP APIs with REST Assured and Awaitility.

Per-service commands:

```bash
./gradlew :apps:practitioner-api:test --tests '*PractitionerRegistrationIT' --tests '*PractitionerEventPublicationIT' --tests '*PractitionerProducerContractIT'
./gradlew :apps:practitioner-indexer:test --tests '*PractitionerIndexingIT' --tests '*DurableIdempotencyIT' --tests '*AggregateVersionProtectionIT' --tests '*PractitionerConsumerContractIT'
./gradlew :apps:practitioner-search-api:test --tests '*PractitionerSearchIT' --tests '*PractitionerProjectionStatusIT' --tests '*PractitionerSearchPaginationIT'
```

Packaged smoke commands:

```bash
./gradlew :apps:practitioner-api:quarkusIntTest --tests '*PractitionerApiSmokeIT'
./gradlew :apps:practitioner-indexer:quarkusIntTest --tests '*PractitionerIndexerSmokeIT'
./gradlew :apps:practitioner-search-api:quarkusIntTest --tests '*PractitionerSearchApiSmokeIT'
```

Full-platform E2E command:

```bash
./gradlew :e2e-tests:test --tests '*PractitionerRegistrationToSearchE2E'
```

See [specs/002-black-box-integration-tests/plan.md](specs/002-black-box-integration-tests/plan.md)
and [docs/testing/black-box-integration-tests.md](docs/testing/black-box-integration-tests.md).

## Architecture

```mermaid
flowchart LR
    Admin[Administrator] --> API[practitioner-api]
    API --> PG[(PostgreSQL)]
    API -- PractitionerCreated<br/>Kafka key aggregateId --> Kafka[(Kafka)]
    Kafka --> Indexer[practitioner-indexer]
    Indexer --> ES[(Elasticsearch practitioners index)]
    Indexer --> PE[(processed-practitioner-events)]
    User[User] --> SearchAPI[practitioner-search-api]
    SearchAPI --> ES
    Reviewer[Reviewer] --> API
    Reviewer --> SearchAPI
```

PostgreSQL is the transactional source of truth. Elasticsearch is an
asynchronous searchable projection. Kafka events use the CareFinder envelope and
consumers must be idempotent. Processed event records are stored durably in
Elasticsearch with `eventId` as the document ID.

## Current Feature

See [specs/002-black-box-integration-tests/plan.md](specs/002-black-box-integration-tests/plan.md).
