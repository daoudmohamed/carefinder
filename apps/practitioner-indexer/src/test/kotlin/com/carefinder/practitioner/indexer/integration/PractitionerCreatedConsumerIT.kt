package com.carefinder.practitioner.indexer.integration

import com.carefinder.practitioner.indexer.application.service.ProjectPractitionerService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class PractitionerCreatedConsumerIT {
    @Test
    fun `valid first delivery updates projection and records event`() {
        val processed = InMemoryProcessedEventRepository()
        val projections = InMemoryProjectionRepository()
        val service = ProjectPractitionerService(processed, projections)
        val event = practitionerEvent()

        service.project(event)

        assertThat(projections.projections[event.aggregateId]?.aggregateVersion).isEqualTo(1)
        assertThat(processed.events).containsKey(event.eventId)
    }
}

