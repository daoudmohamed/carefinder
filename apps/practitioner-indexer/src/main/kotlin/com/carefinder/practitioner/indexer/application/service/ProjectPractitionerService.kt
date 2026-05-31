package com.carefinder.practitioner.indexer.application.service

import com.carefinder.practitioner.indexer.application.port.`in`.ProjectPractitionerUseCase
import com.carefinder.practitioner.indexer.application.port.out.PractitionerProjectionRepository
import com.carefinder.practitioner.indexer.application.port.out.ProcessedEventRepository
import com.carefinder.practitioner.indexer.domain.model.EventEnvelope
import com.carefinder.practitioner.indexer.domain.model.PractitionerCreatedPayload
import com.carefinder.practitioner.indexer.domain.model.PractitionerProjection
import com.carefinder.practitioner.indexer.domain.model.ProcessedPractitionerEvent
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ProjectPractitionerService(
    private val processedEventRepository: ProcessedEventRepository,
    private val practitionerProjectionRepository: PractitionerProjectionRepository
) : ProjectPractitionerUseCase {
    override fun project(event: EventEnvelope<PractitionerCreatedPayload>) {
        require(event.eventType == "PractitionerCreated") { "Unsupported eventType ${event.eventType}" }
        require(event.aggregateId == event.payload.practitionerId) { "aggregateId must match practitionerId" }

        if (processedEventRepository.exists(event.eventId)) {
            return
        }

        val current = practitionerProjectionRepository.findByPractitionerId(event.payload.practitionerId)
        if (current == null || event.aggregateVersion > current.aggregateVersion) {
            practitionerProjectionRepository.upsert(PractitionerProjection.fromEvent(event))
        }

        processedEventRepository.save(ProcessedPractitionerEvent.from(event))
    }
}

