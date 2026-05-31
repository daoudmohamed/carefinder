package com.carefinder.practitioner.api.integration

import com.carefinder.practitioner.api.domain.model.EventEnvelope
import com.carefinder.practitioner.api.domain.model.Practitioner
import com.carefinder.practitioner.api.domain.model.PractitionerCreatedPayload
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class PractitionerCreatedProducerIT {
    private val objectMapper: ObjectMapper = jacksonObjectMapper().findAndRegisterModules()

    @Test
    fun `emitted event matches envelope and shared schema fields`() {
        val practitioner = Practitioner.register(UUID.randomUUID(), "1234567890", "Ada", "Lovelace", "Cardiology", "Tunis", true)
        val event = EventEnvelope(
            eventId = UUID.randomUUID(),
            eventType = "PractitionerCreated",
            aggregateId = practitioner.practitionerId,
            aggregateVersion = 1,
            occurredAt = Instant.now(),
            schemaVersion = 1,
            payload = PractitionerCreatedPayload.from(practitioner)
        )

        val json = objectMapper.writeValueAsString(event)
        val tree = objectMapper.readTree(json)

        assertThat(tree["aggregateId"].asText()).isEqualTo(practitioner.practitionerId.toString())
        assertThat(tree["payload"]["practitionerId"].asText()).isEqualTo(practitioner.practitionerId.toString())
        assertThat(tree["payload"].has("teleconsultationEnabled")).isTrue()
    }
}

