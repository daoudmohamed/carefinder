package com.carefinder.practitioner.indexer.domain.model

import java.time.Instant
import java.util.UUID

data class PractitionerProjection(
    val practitionerId: UUID,
    val displayName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean,
    val aggregateVersion: Long,
    val lastEventId: UUID,
    val projectedAt: Instant
) {
    companion object {
        fun fromEvent(event: EventEnvelope<PractitionerCreatedPayload>, projectedAt: Instant = Instant.now()): PractitionerProjection {
            val payload = event.payload
            return PractitionerProjection(
                practitionerId = payload.practitionerId,
                displayName = "${payload.firstName.trim()} ${payload.lastName.trim()}",
                specialty = payload.specialty.trim(),
                city = payload.city.trim(),
                teleconsultationEnabled = payload.teleconsultationEnabled,
                aggregateVersion = event.aggregateVersion,
                lastEventId = event.eventId,
                projectedAt = projectedAt
            )
        }
    }
}

