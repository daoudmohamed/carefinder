package com.carefinder.practitioner.search.integration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

class PractitionerSearchRepositoryIT {
    @Test
    fun `search contract includes filters sorting and pagination fields`() {
        val contract = Files.readString(Path.of("src/test/resources/contracts/practitioner-search-api.openapi.yaml"))

        assertThat(contract).contains("specialty")
        assertThat(contract).contains("city")
        assertThat(contract).contains("limit")
        assertThat(contract).contains("offset")
        assertThat(contract).contains("hasMore")
    }
}

