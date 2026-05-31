package com.carefinder.practitioner.api.application.port.`in`

import java.util.UUID

data class RegisterPractitionerCommand(
    val practitionerId: UUID,
    val npi: String,
    val firstName: String,
    val lastName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean
)

data class RegisterPractitionerResult(
    val practitionerId: UUID,
    val npi: String,
    val persisted: Boolean,
    val eventAccepted: Boolean
)

interface RegisterPractitionerUseCase {
    fun register(command: RegisterPractitionerCommand): RegisterPractitionerResult
}

