package com.carefinder.practitioner.api.application.port.`in`

import com.carefinder.practitioner.api.domain.model.Practitioner
import java.util.UUID

interface GetPractitionerUseCase {
    fun getById(practitionerId: UUID): Practitioner?
}

