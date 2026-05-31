package com.carefinder.practitioner.api.integration

import com.carefinder.practitioner.api.domain.model.Practitioner
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.UUID

class PractitionerPersistenceIT {
    @Test
    fun `practitioner model contains unique identifiers required for persistence`() {
        val practitioner = Practitioner.register(UUID.randomUUID(), "1234567890", "Ada", "Lovelace", "Cardiology", "Tunis", true)

        assertThat(practitioner.practitionerId).isNotNull
        assertThat(practitioner.npi).isEqualTo("1234567890")
    }
}

