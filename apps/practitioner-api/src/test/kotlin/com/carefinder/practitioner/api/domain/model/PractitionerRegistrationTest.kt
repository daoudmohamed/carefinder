package com.carefinder.practitioner.api.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.util.UUID

class PractitionerRegistrationTest {
    @Test
    fun `registers valid practitioner and display name`() {
        val practitioner = Practitioner.register(
            practitionerId = UUID.randomUUID(),
            npi = "1234567890",
            firstName = " Ada ",
            lastName = " Lovelace ",
            specialty = "Cardiology",
            city = "Tunis",
            teleconsultationEnabled = true
        )

        assertThat(practitioner.displayName).isEqualTo("Ada Lovelace")
        assertThat(practitioner.aggregateVersion).isEqualTo(1)
    }

    @Test
    fun `rejects invalid npi and required fields`() {
        assertThatThrownBy {
            Practitioner.register(UUID.randomUUID(), "abc", "Ada", "Lovelace", "Cardiology", "Tunis", true)
        }.isInstanceOf(IllegalArgumentException::class.java)

        assertThatThrownBy {
            Practitioner.register(UUID.randomUUID(), "1234567890", "", "Lovelace", "Cardiology", "Tunis", true)
        }.isInstanceOf(IllegalArgumentException::class.java)
    }
}

