# Quickstart: Practitioner Search Vertical Slice

## Prerequisites

- Java 21
- Docker with Docker Compose
- Gradle wrapper from this repository

## Start Local Infrastructure

```bash
docker compose -f docker/docker-compose.yml up -d
```

Expected services:

- PostgreSQL for practitioner source-of-truth data
- Kafka for practitioner registration events
- Elasticsearch for practitioner search projection

## Run the Applications

Use three terminals:

```bash
./gradlew :apps:practitioner-api:quarkusDev
```

```bash
./gradlew :apps:practitioner-indexer:quarkusDev
```

```bash
./gradlew :apps:practitioner-search-api:quarkusDev
```

## Demonstrate the Slice

1. Register a practitioner through `practitioner-api`.
2. Confirm the practitioner is persisted by reading it by NPI.
3. Confirm the demonstration status shows `eventEmitted=true`.
4. Wait until the indexer consumes the event.
5. Confirm demonstration status shows `eventConsumed=true`,
   `projectionUpdated=true`, and `searchable=true`.
6. Search by specialty, city, or both through `practitioner-search-api`.
7. Verify results include NPI, display name, specialty, city, and
   teleconsultation availability.
8. Verify results are ordered by display name and support limit/offset
   pagination.

## Verification Commands

```bash
./gradlew test
```

```bash
curl -f http://localhost:8080/q/health
curl -f http://localhost:8081/q/health
curl -f http://localhost:8082/q/health
```

## Scope Boundaries

Do not add authentication, authorization, frontend development, Kubernetes,
Outbox Pattern, retries, dead-letter queues, advanced observability, or advanced
search in this iteration.
