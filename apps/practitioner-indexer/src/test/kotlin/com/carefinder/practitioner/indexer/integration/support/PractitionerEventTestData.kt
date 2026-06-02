package com.carefinder.practitioner.indexer.integration.support

import com.carefinder.practitioner.indexer.domain.model.EventEnvelope
import com.carefinder.practitioner.indexer.domain.model.PractitionerCreatedPayload
import java.time.Instant
import java.util.UUID

object PractitionerEventTestData {
    fun practitionerCreatedEvent(
        eventId: UUID = UUID.randomUUID(),
        practitionerId: UUID = UUID.randomUUID(),
        aggregateVersion: Long = 1,
        firstName: String = "Ada",
        lastName: String = "Lovelace",
        specialty: String = "CARDIOLOGY",
        city: String = "PARIS",
        teleconsultationEnabled: Boolean = true
    ): EventEnvelope<PractitionerCreatedPayload> =
        EventEnvelope(
            eventId = eventId,
            eventType = "PractitionerCreated",
            aggregateId = practitionerId,
            aggregateVersion = aggregateVersion,
            occurredAt = Instant.now(),
            schemaVersion = 1,
            payload = PractitionerCreatedPayload(
                practitionerId = practitionerId,
                firstName = firstName,
                lastName = lastName,
                specialty = specialty,
                city = city,
                teleconsultationEnabled = teleconsultationEnabled
            )
        )
}
