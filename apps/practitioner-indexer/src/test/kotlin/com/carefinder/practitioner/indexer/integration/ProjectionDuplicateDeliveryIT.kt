package com.carefinder.practitioner.indexer.integration

import com.carefinder.practitioner.indexer.application.port.out.PractitionerProjectionRepository
import com.carefinder.practitioner.indexer.application.port.out.ProcessedEventRepository
import com.carefinder.practitioner.indexer.application.service.ProjectPractitionerService
import com.carefinder.practitioner.indexer.domain.model.EventEnvelope
import com.carefinder.practitioner.indexer.domain.model.PractitionerCreatedPayload
import com.carefinder.practitioner.indexer.domain.model.PractitionerProjection
import com.carefinder.practitioner.indexer.domain.model.ProcessedPractitionerEvent
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

open class InMemoryProcessedEventRepository : ProcessedEventRepository {
    val events = mutableMapOf<UUID, ProcessedPractitionerEvent>()
    override fun exists(eventId: UUID): Boolean = events.containsKey(eventId)
    override fun save(processedEvent: ProcessedPractitionerEvent) {
        events[processedEvent.eventId] = processedEvent
    }
}

open class InMemoryProjectionRepository : PractitionerProjectionRepository {
    val projections = mutableMapOf<UUID, PractitionerProjection>()
    var writes = 0
    override fun findByPractitionerId(practitionerId: UUID): PractitionerProjection? = projections[practitionerId]
    override fun upsert(projection: PractitionerProjection) {
        writes++
        projections[projection.practitionerId] = projection
    }
}

fun practitionerEvent(version: Long = 1, eventId: UUID = UUID.randomUUID(), practitionerId: UUID = UUID.randomUUID()) =
    EventEnvelope(eventId, "PractitionerCreated", practitionerId, version, Instant.now(), 1, PractitionerCreatedPayload(practitionerId, "Ada", "Lovelace", "Cardiology", "Tunis", true))

class ProjectionDuplicateDeliveryIT {
    @Test
    fun `duplicate delivery does not corrupt projection`() {
        val processed = InMemoryProcessedEventRepository()
        val projections = InMemoryProjectionRepository()
        val service = ProjectPractitionerService(processed, projections)
        val event = practitionerEvent()

        service.project(event)
        service.project(event)

        assertThat(projections.writes).isEqualTo(1)
        assertThat(processed.events).hasSize(1)
    }
}

