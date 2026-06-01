package com.carefinder.practitioner.api.integration.support

import com.carefinder.practitioner.api.adapter.`in`.rest.admin.RegisterPractitionerRequest
import java.util.UUID
import kotlin.math.abs

object PractitionerTestData {
    fun practitionerId(): UUID = UUID.randomUUID()

    fun npi(): String =
        abs(UUID.randomUUID().mostSignificantBits)
            .toString()
            .padStart(10, '0')
            .take(10)

    fun registrationRequest(
        practitionerId: UUID = practitionerId(),
        npi: String = npi(),
        firstName: String = "Ada",
        lastName: String = "Lovelace",
        specialty: String = "CARDIOLOGY",
        city: String = "PARIS",
        teleconsultationEnabled: Boolean = true
    ): RegisterPractitionerRequest =
        RegisterPractitionerRequest(
            practitionerId = practitionerId,
            npi = npi,
            firstName = firstName,
            lastName = lastName,
            specialty = specialty,
            city = city,
            teleconsultationEnabled = teleconsultationEnabled
        )
}
