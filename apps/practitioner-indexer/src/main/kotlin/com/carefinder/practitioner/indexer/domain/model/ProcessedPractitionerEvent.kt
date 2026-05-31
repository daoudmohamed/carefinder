package com.carefinder.practitioner.indexer.domain.model

import java.time.Instant
import java.util.UUID

data class ProcessedPractitionerEvent(
    val eventId: UUID,
    val aggregateId: UUID,
    val aggregateVersion: Long,
    val eventType: String,
    val processedAt: Instant
) {
    companion object {
        fun from(event: EventEnvelope<PractitionerCreatedPayload>, processedAt: Instant = Instant.now()): ProcessedPractitionerEvent =
            ProcessedPractitionerEvent(
                eventId = event.eventId,
                aggregateId = event.aggregateId,
                aggregateVersion = event.aggregateVersion,
                eventType = event.eventType,
                processedAt = processedAt
            )
    }
}

