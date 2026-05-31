package com.carefinder.practitioner.indexer.domain.model

import java.time.Instant
import java.util.UUID

data class EventEnvelope<T>(
    val eventId: UUID,
    val eventType: String,
    val aggregateId: UUID,
    val aggregateVersion: Long,
    val occurredAt: Instant,
    val schemaVersion: Int,
    val payload: T
)

