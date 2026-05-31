package com.carefinder.practitioner.indexer.integration

import com.carefinder.practitioner.indexer.adapter.`in`.messaging.PractitionerCreatedConsumer
import com.carefinder.practitioner.indexer.application.port.`in`.ProjectPractitionerUseCase
import com.carefinder.practitioner.indexer.domain.model.EventEnvelope
import com.carefinder.practitioner.indexer.domain.model.PractitionerCreatedPayload
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class InvalidPractitionerCreatedEventIT {
    @Test
    fun `rejects invalid event`() {
        val consumer = PractitionerCreatedConsumer(
            jacksonObjectMapper().findAndRegisterModules(),
            object : ProjectPractitionerUseCase {
                override fun project(event: EventEnvelope<PractitionerCreatedPayload>) = Unit
            }
        )

        assertThatThrownBy { consumer.deserialize("""{"eventType":"Wrong"}""") }
            .isInstanceOf(Exception::class.java)
    }
}
