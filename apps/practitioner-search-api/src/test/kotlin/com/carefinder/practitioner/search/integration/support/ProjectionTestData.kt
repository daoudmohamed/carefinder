package com.carefinder.practitioner.search.integration.support

import com.carefinder.practitioner.search.domain.model.PractitionerProjection
import java.time.Instant
import java.util.UUID

object ProjectionTestData {
    fun practitionerProjection(
        practitionerId: UUID = UUID.randomUUID(),
        displayName: String = "Ada Lovelace",
        specialty: String = "CARDIOLOGY",
        city: String = "PARIS",
        teleconsultationEnabled: Boolean = true,
        aggregateVersion: Long = 1,
        lastEventId: UUID = UUID.randomUUID()
    ): PractitionerProjection =
        PractitionerProjection(
            practitionerId = practitionerId,
            displayName = displayName,
            specialty = specialty,
            city = city,
            teleconsultationEnabled = teleconsultationEnabled,
            aggregateVersion = aggregateVersion,
            lastEventId = lastEventId,
            projectedAt = Instant.now()
        )
}
