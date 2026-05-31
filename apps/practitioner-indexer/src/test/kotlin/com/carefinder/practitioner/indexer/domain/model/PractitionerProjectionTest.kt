package com.carefinder.practitioner.indexer.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class PractitionerProjectionTest {
    @Test
    fun `maps practitioner event to projection and processed event`() {
        val id = UUID.randomUUID()
        val event = EventEnvelope(
            eventId = UUID.randomUUID(),
            eventType = "PractitionerCreated",
            aggregateId = id,
            aggregateVersion = 2,
            occurredAt = Instant.now(),
            schemaVersion = 1,
            payload = PractitionerCreatedPayload(id, "Ada", "Lovelace", "Cardiology", "Tunis", true)
        )

        val projection = PractitionerProjection.fromEvent(event)
        val processed = ProcessedPractitionerEvent.from(event)

        assertThat(projection.displayName).isEqualTo("Ada Lovelace")
        assertThat(projection.aggregateVersion).isEqualTo(2)
        assertThat(processed.eventId).isEqualTo(event.eventId)
    }
}

