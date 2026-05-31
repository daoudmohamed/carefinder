package com.carefinder.practitioner.search.integration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

class OpenApiContractIT {
    @Test
    fun `search api contract is available as test fixture`() {
        assertThat(Files.exists(Path.of("src/test/resources/contracts/practitioner-search-api.openapi.yaml"))).isTrue()
    }
}

