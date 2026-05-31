package com.carefinder.practitioner.indexer.integration

import com.carefinder.practitioner.indexer.application.service.ProjectPractitionerService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.UUID

class ProjectionVersionOrderingIT {
    @Test
    fun `older aggregate version does not overwrite newer projection`() {
        val processed = InMemoryProcessedEventRepository()
        val projections = InMemoryProjectionRepository()
        val service = ProjectPractitionerService(processed, projections)
        val practitionerId = UUID.randomUUID()

        service.project(practitionerEvent(version = 2, practitionerId = practitionerId))
        service.project(practitionerEvent(version = 1, practitionerId = practitionerId))

        assertThat(projections.projections[practitionerId]?.aggregateVersion).isEqualTo(2)
    }
}

