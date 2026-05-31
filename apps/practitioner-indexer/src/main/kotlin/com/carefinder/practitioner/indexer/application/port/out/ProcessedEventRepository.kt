package com.carefinder.practitioner.indexer.application.port.out

import com.carefinder.practitioner.indexer.domain.model.ProcessedPractitionerEvent
import java.util.UUID

interface ProcessedEventRepository {
    fun exists(eventId: UUID): Boolean
    fun save(processedEvent: ProcessedPractitionerEvent)
}

