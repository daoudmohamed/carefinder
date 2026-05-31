package com.carefinder.practitioner.indexer.integration

import com.fasterxml.jackson.databind.ObjectMapper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

class PractitionerCreatedSchemaCompatibilityIT {
    @Test
    fun `schema contains required envelope and payload fields`() {
        val schema = ObjectMapper().readTree(Files.readString(Path.of("src/test/resources/contracts/practitioner-created-event.schema.json")))

        assertThat(schema["required"].map { it.asText() }).contains("eventId", "aggregateId", "aggregateVersion", "payload")
        assertThat(schema["properties"]["payload"]["required"].map { it.asText() }).contains("practitionerId", "teleconsultationEnabled")
    }
}

