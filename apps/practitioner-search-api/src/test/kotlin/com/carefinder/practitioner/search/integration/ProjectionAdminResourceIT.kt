package com.carefinder.practitioner.search.integration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

class ProjectionAdminResourceIT {
    @Test
    fun `openapi exposes projection admin endpoint`() {
        val contract = Files.readString(Path.of("src/test/resources/contracts/practitioner-search-api.openapi.yaml"))

        assertThat(contract).contains("/admin/projections/practitioners/{id}")
        assertThat(contract).contains("aggregateVersion")
    }
}

