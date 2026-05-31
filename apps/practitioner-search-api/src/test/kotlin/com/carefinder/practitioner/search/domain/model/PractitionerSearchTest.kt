package com.carefinder.practitioner.search.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class PractitionerSearchTest {
    @Test
    fun `requires at least one filter and valid pagination`() {
        assertThatThrownBy { SearchCriteria(null, null) }.isInstanceOf(IllegalArgumentException::class.java)
        assertThatThrownBy { PageRequest(0, 0) }.isInstanceOf(IllegalArgumentException::class.java)
        assertThat(PageRequest(10, 5).limit).isEqualTo(10)
    }

    @Test
    fun `projection converts to search result`() {
        val projection = PractitionerProjection(
            practitionerId = java.util.UUID.randomUUID(),
            displayName = "Ada Lovelace",
            specialty = "Cardiology",
            city = "Tunis",
            teleconsultationEnabled = true,
            aggregateVersion = 1
        )

        assertThat(projection.toSearchResult().displayName).isEqualTo("Ada Lovelace")
    }
}

