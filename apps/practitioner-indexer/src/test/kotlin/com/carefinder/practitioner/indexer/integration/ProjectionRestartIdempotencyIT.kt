package com.carefinder.practitioner.indexer.integration

import com.carefinder.practitioner.indexer.application.service.ProjectPractitionerService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ProjectionRestartIdempotencyIT {
    @Test
    fun `duplicate remains safe after service recreation`() {
        val processed = InMemoryProcessedEventRepository()
        val projections = InMemoryProjectionRepository()
        val event = practitionerEvent()

        ProjectPractitionerService(processed, projections).project(event)
        ProjectPractitionerService(processed, projections).project(event)

        assertThat(projections.writes).isEqualTo(1)
    }
}

