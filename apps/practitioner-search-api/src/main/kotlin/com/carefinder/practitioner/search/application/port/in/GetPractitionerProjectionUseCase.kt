package com.carefinder.practitioner.search.application.port.`in`

import com.carefinder.practitioner.search.domain.model.PractitionerProjection
import java.util.UUID

interface GetPractitionerProjectionUseCase {
    fun getById(practitionerId: UUID): PractitionerProjection?
}

