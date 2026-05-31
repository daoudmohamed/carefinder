package com.carefinder.practitioner.api.adapter.`in`.rest.admin

import com.carefinder.practitioner.api.application.port.`in`.RegisterPractitionerCommand
import com.carefinder.practitioner.api.application.port.`in`.RegisterPractitionerResult
import com.carefinder.practitioner.api.domain.model.Practitioner
import java.util.UUID

data class RegisterPractitionerRequest(
    val practitionerId: UUID,
    val npi: String,
    val firstName: String,
    val lastName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean
) {
    fun toCommand(): RegisterPractitionerCommand =
        RegisterPractitionerCommand(
            practitionerId = practitionerId,
            npi = npi,
            firstName = firstName,
            lastName = lastName,
            specialty = specialty,
            city = city,
            teleconsultationEnabled = teleconsultationEnabled
        )
}

data class PractitionerRegistrationResponse(
    val practitionerId: UUID,
    val npi: String,
    val persisted: Boolean,
    val eventAccepted: Boolean
) {
    companion object {
        fun from(result: RegisterPractitionerResult): PractitionerRegistrationResponse =
            PractitionerRegistrationResponse(result.practitionerId, result.npi, result.persisted, result.eventAccepted)
    }
}

data class PractitionerResponse(
    val practitionerId: UUID,
    val npi: String,
    val firstName: String,
    val lastName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean
) {
    companion object {
        fun from(practitioner: Practitioner): PractitionerResponse =
            PractitionerResponse(
                practitionerId = practitioner.practitionerId,
                npi = practitioner.npi,
                firstName = practitioner.firstName,
                lastName = practitioner.lastName,
                specialty = practitioner.specialty,
                city = practitioner.city,
                teleconsultationEnabled = practitioner.teleconsultationEnabled
            )
    }
}

data class ErrorResponse(val code: String, val message: String)

