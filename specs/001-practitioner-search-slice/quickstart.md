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
- Elasticsearch for practitioner search projection and processed event records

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

1. Register a practitioner through `practitioner-api`:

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

2. Confirm PostgreSQL persistence through `practitioner-api`:

   ```bash
   curl -s http://localhost:8080/admin/practitioners/11111111-1111-1111-1111-111111111111
   ```

3. Poll the Elasticsearch projection through `practitioner-search-api` until
   the projection is visible:

   ```bash
   curl -s http://localhost:8082/admin/projections/practitioners/11111111-1111-1111-1111-111111111111
   ```

4. Search by specialty, city, or both through `practitioner-search-api`:

   ```bash
   curl -s 'http://localhost:8082/practitioners/search?specialty=Cardiology&city=Tunis&limit=10&offset=0'
   ```

5. Verify results include practitioner identifier, display name, specialty,
   city, teleconsultation availability, deterministic ordering, and pagination
   metadata.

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
Outbox Pattern, retries, dead-letter queues, Schema Registry, advanced tracing
dashboards, or advanced search in this iteration.
