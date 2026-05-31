package com.carefinder.practitioner.search.application.service

import com.carefinder.practitioner.search.application.port.`in`.GetPractitionerProjectionUseCase
import com.carefinder.practitioner.search.application.port.out.PractitionerProjectionRepository
import com.carefinder.practitioner.search.domain.model.PractitionerProjection
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class GetPractitionerProjectionService(
    private val practitionerProjectionRepository: PractitionerProjectionRepository
) : GetPractitionerProjectionUseCase {
    override fun getById(practitionerId: UUID): PractitionerProjection? =
        practitionerProjectionRepository.findByPractitionerId(practitionerId)
}

