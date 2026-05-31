package com.carefinder.practitioner.api.application.port.out

import com.carefinder.practitioner.api.domain.model.Practitioner
import java.util.UUID

interface PractitionerRepository {
    fun existsByPractitionerId(practitionerId: UUID): Boolean
    fun existsByNpi(npi: String): Boolean
    fun save(practitioner: Practitioner): Practitioner
    fun findByPractitionerId(practitionerId: UUID): Practitioner?
}

