package com.carefinder.practitioner.indexer.application.port.`in`

import com.carefinder.practitioner.indexer.domain.model.EventEnvelope
import com.carefinder.practitioner.indexer.domain.model.PractitionerCreatedPayload

interface ProjectPractitionerUseCase {
    fun project(event: EventEnvelope<PractitionerCreatedPayload>)
}

