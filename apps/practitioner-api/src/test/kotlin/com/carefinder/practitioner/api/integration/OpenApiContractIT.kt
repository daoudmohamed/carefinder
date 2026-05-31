package com.carefinder.practitioner.api.integration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

class OpenApiContractIT {
    @Test
    fun `practitioner api contract is available as test fixture`() {
        assertThat(Files.exists(Path.of("src/test/resources/contracts/practitioner-api.openapi.yaml"))).isTrue()
    }
}

