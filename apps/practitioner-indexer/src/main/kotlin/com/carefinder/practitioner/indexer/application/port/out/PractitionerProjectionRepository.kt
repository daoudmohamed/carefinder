package com.carefinder.practitioner.indexer.application.port.out

import com.carefinder.practitioner.indexer.domain.model.PractitionerProjection
import java.util.UUID

interface PractitionerProjectionRepository {
    fun findByPractitionerId(practitionerId: UUID): PractitionerProjection?
    fun upsert(projection: PractitionerProjection)
}

