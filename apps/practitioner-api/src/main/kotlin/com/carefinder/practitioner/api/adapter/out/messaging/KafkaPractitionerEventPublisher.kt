package com.carefinder.practitioner.api.adapter.out.messaging

import com.carefinder.practitioner.api.application.port.out.PractitionerEventPublisher
import com.carefinder.practitioner.api.domain.model.EventEnvelope
import com.carefinder.practitioner.api.domain.model.PractitionerCreatedPayload
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.reactive.messaging.Channel
import org.eclipse.microprofile.reactive.messaging.Emitter
import org.eclipse.microprofile.reactive.messaging.Message
import org.eclipse.microprofile.reactive.messaging.Metadata
import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata

@ApplicationScoped
class KafkaPractitionerEventPublisher(
    @Channel("practitioner-created-out")
    private val emitter: Emitter<String>,
    private val objectMapper: ObjectMapper
) : PractitionerEventPublisher {
    override fun publishPractitionerCreated(event: EventEnvelope<PractitionerCreatedPayload>) {
        val metadata = OutgoingKafkaRecordMetadata.builder<String>()
            .withKey(event.aggregateId.toString())
            .build()
        emitter.send(Message.of(objectMapper.writeValueAsString(event), Metadata.of(metadata)))
    }
}

