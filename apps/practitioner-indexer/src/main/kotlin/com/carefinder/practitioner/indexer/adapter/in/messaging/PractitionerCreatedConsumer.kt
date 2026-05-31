package com.carefinder.practitioner.indexer.adapter.`in`.messaging

import com.carefinder.practitioner.indexer.application.port.`in`.ProjectPractitionerUseCase
import com.carefinder.practitioner.indexer.domain.model.EventEnvelope
import com.carefinder.practitioner.indexer.domain.model.PractitionerCreatedPayload
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.reactive.messaging.Incoming

@ApplicationScoped
class PractitionerCreatedConsumer(
    private val objectMapper: ObjectMapper,
    private val projectPractitionerUseCase: ProjectPractitionerUseCase
) {
    private val eventType = object : TypeReference<EventEnvelope<PractitionerCreatedPayload>>() {}

    @Incoming("practitioner-created-in")
    fun consume(payload: String) {
        val event = objectMapper.readValue(payload, eventType)
        validate(event)
        projectPractitionerUseCase.project(event)
    }

    fun deserialize(payload: String): EventEnvelope<PractitionerCreatedPayload> {
        val event = objectMapper.readValue(payload, eventType)
        validate(event)
        return event
    }

    private fun validate(event: EventEnvelope<PractitionerCreatedPayload>) {
        require(event.eventType == "PractitionerCreated") { "Invalid eventType" }
        require(event.schemaVersion == 1) { "Unsupported schemaVersion" }
        require(event.aggregateId == event.payload.practitionerId) { "aggregateId must match practitionerId" }
    }
}

