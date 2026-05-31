package com.carefinder.practitioner.api.integration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

class PractitionerAdminResourceIT {
    @Test
    fun `openapi contract exposes admin registration and lookup`() {
        val contract = Files.readString(Path.of("src/test/resources/contracts/practitioner-api.openapi.yaml"))

        assertThat(contract).contains("/admin/practitioners")
        assertThat(contract).contains("/admin/practitioners/{id}")
        assertThat(contract).contains("teleconsultationEnabled")
    }
}
