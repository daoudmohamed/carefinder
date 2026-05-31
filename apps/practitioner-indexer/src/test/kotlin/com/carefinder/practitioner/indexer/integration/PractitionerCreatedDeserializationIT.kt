package com.carefinder.practitioner.indexer.integration

import com.carefinder.practitioner.indexer.adapter.`in`.messaging.PractitionerCreatedConsumer
import com.carefinder.practitioner.indexer.application.port.`in`.ProjectPractitionerUseCase
import com.carefinder.practitioner.indexer.domain.model.EventEnvelope
import com.carefinder.practitioner.indexer.domain.model.PractitionerCreatedPayload
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class PractitionerCreatedDeserializationIT {
    @Test
    fun `deserializes valid event`() {
        val id = UUID.randomUUID()
        val consumer = PractitionerCreatedConsumer(
            jacksonObjectMapper().findAndRegisterModules(),
            object : ProjectPractitionerUseCase {
                override fun project(event: EventEnvelope<PractitionerCreatedPayload>) = Unit
            }
        )
        val json = jacksonObjectMapper().findAndRegisterModules().writeValueAsString(
            EventEnvelope(UUID.randomUUID(), "PractitionerCreated", id, 1, Instant.now(), 1, PractitionerCreatedPayload(id, "Ada", "Lovelace", "Cardiology", "Tunis", true))
        )

        assertThat(consumer.deserialize(json).payload.practitionerId).isEqualTo(id)
    }
}
