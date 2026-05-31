package com.carefinder.practitioner.api.domain.model

import java.util.UUID

data class PractitionerCreatedPayload(
    val practitionerId: UUID,
    val firstName: String,
    val lastName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean
) {
    companion object {
        fun from(practitioner: Practitioner): PractitionerCreatedPayload =
            PractitionerCreatedPayload(
                practitionerId = practitioner.practitionerId,
                firstName = practitioner.firstName,
                lastName = practitioner.lastName,
                specialty = practitioner.specialty,
                city = practitioner.city,
                teleconsultationEnabled = practitioner.teleconsultationEnabled
            )
    }
}

