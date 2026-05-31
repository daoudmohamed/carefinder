package com.carefinder.practitioner.api.application.service

import com.carefinder.practitioner.api.application.port.`in`.GetPractitionerUseCase
import com.carefinder.practitioner.api.application.port.out.PractitionerRepository
import com.carefinder.practitioner.api.domain.model.Practitioner
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class GetPractitionerService(
    private val practitionerRepository: PractitionerRepository
) : GetPractitionerUseCase {
    override fun getById(practitionerId: UUID): Practitioner? =
        practitionerRepository.findByPractitionerId(practitionerId)
}

