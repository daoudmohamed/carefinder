# PractitionerCreated Kafka Contract

The shared schema is `contracts/kafka/practitioner-created-event.schema.json`.
Both producer and consumer tests must validate against this file.

## Envelope

The event envelope contains `eventId`, `eventType`, `aggregateId`,
`aggregateVersion`, `occurredAt`, `schemaVersion`, and `payload`.
`aggregateId` is the Kafka message key and refers to the stable practitioner
identifier.

## Payload

The v1 payload contains `practitionerId`, `firstName`, `lastName`, `specialty`,
`city`, and `teleconsultationEnabled`.

## Evolution Expectations

- Keep `schemaVersion` explicit and increment it for incompatible payload
  changes.
- Additive optional fields may be introduced in a later version only with
  producer and consumer compatibility tests.
- Removing or renaming existing v1 fields requires a separate specification.
- Invalid events must be rejected explicitly by the consumer.
- Schema Registry is deferred for this MVP and may be introduced in a later
  iteration.
