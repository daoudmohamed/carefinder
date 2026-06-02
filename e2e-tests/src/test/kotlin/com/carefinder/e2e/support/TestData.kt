package com.carefinder.e2e.support

import java.util.UUID
import kotlin.math.abs

object TestData {
    fun registrationRequest(): Map<String, Any> {
        val practitionerId = UUID.randomUUID()
        return mapOf(
            "practitionerId" to practitionerId.toString(),
            "npi" to abs(UUID.randomUUID().mostSignificantBits).toString().padStart(10, '0').take(10),
            "firstName" to "Ada",
            "lastName" to "Lovelace",
            "specialty" to "CARDIOLOGY",
            "city" to "PARIS",
            "teleconsultationEnabled" to true
        )
    }
}
