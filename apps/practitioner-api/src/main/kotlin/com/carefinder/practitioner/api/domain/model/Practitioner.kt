package com.carefinder.practitioner.api.domain.model

import java.time.Instant
import java.util.UUID

data class Practitioner(
    val practitionerId: UUID,
    val npi: String,
    val firstName: String,
    val lastName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean,
    val aggregateVersion: Long = 1,
    val createdAt: Instant = Instant.now()
) {
    val displayName: String = "${firstName.trim()} ${lastName.trim()}"

    companion object {
        fun register(
            practitionerId: UUID,
            npi: String,
            firstName: String,
            lastName: String,
            specialty: String,
            city: String,
            teleconsultationEnabled: Boolean,
            now: Instant = Instant.now()
        ): Practitioner {
            require(npi.matches(Regex("^[0-9]{10}$"))) { "NPI must be exactly 10 digits" }
            require(firstName.isNotBlank()) { "firstName is required" }
            require(lastName.isNotBlank()) { "lastName is required" }
            require(specialty.isNotBlank()) { "specialty is required" }
            require(city.isNotBlank()) { "city is required" }

            return Practitioner(
                practitionerId = practitionerId,
                npi = npi,
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                specialty = specialty.trim(),
                city = city.trim(),
                teleconsultationEnabled = teleconsultationEnabled,
                createdAt = now
            )
        }
    }
}

