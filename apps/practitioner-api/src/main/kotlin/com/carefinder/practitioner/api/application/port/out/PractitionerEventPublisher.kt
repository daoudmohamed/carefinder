package com.carefinder.practitioner.api.application.port.out

import com.carefinder.practitioner.api.domain.model.EventEnvelope
import com.carefinder.practitioner.api.domain.model.PractitionerCreatedPayload

interface PractitionerEventPublisher {
    fun publishPractitionerCreated(event: EventEnvelope<PractitionerCreatedPayload>)
}

