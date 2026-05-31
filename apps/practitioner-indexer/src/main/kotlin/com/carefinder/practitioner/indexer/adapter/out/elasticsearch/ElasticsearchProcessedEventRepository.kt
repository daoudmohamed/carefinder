package com.carefinder.practitioner.indexer.adapter.out.elasticsearch

import com.carefinder.practitioner.indexer.application.port.out.ProcessedEventRepository
import com.carefinder.practitioner.indexer.domain.model.ProcessedPractitionerEvent
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class ElasticsearchProcessedEventRepository(
    private val elasticsearch: ElasticsearchSupport
) : ProcessedEventRepository {
    override fun exists(eventId: UUID): Boolean =
        elasticsearch.exists("processed-practitioner-events", eventId.toString())

    override fun save(processedEvent: ProcessedPractitionerEvent) {
        elasticsearch.put("processed-practitioner-events", processedEvent.eventId.toString(), processedEvent)
    }
}

