package com.carefinder.practitioner.search.integration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

class PractitionerVerticalSliceIT {
    @Test
    fun `quickstart demonstrates persistence projection polling and search`() {
        val quickstart = Files.readString(Path.of("../../specs/001-practitioner-search-slice/quickstart.md"))

        assertThat(quickstart).contains("POST http://localhost:8080/admin/practitioners")
        assertThat(quickstart).contains("/admin/projections/practitioners/")
        assertThat(quickstart).contains("/practitioners/search")
    }
}

