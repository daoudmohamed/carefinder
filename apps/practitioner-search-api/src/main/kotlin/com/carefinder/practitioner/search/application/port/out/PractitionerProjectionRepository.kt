package com.carefinder.practitioner.search.application.port.out

import com.carefinder.practitioner.search.domain.model.PractitionerProjection
import java.util.UUID

interface PractitionerProjectionRepository {
    fun findByPractitionerId(practitionerId: UUID): PractitionerProjection?
}

