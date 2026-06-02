package com.carefinder.practitioner.indexer.integration

import com.carefinder.practitioner.indexer.adapter.`in`.messaging.PractitionerCreatedConsumer
import com.carefinder.practitioner.indexer.integration.support.AwaitilitySupport
import com.carefinder.practitioner.indexer.integration.support.ElasticsearchAssertions
import com.carefinder.practitioner.indexer.integration.support.KafkaEventPublisher
import com.carefinder.practitioner.indexer.integration.support.KafkaSchemaSupport
import com.carefinder.practitioner.indexer.integration.support.PractitionerEventTestData
import com.fasterxml.jackson.databind.ObjectMapper
import io.quarkus.test.common.QuarkusTestResource
import io.quarkus.test.junit.QuarkusTest
import jakarta.inject.Inject
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.util.UUID

@QuarkusTest
@QuarkusTestResource(PractitionerIndexerTestResource::class)
class PractitionerConsumerContractIT {
    @Inject
    lateinit var objectMapper: ObjectMapper

    @Inject
    lateinit var consumer: PractitionerCreatedConsumer

    @Test
    fun `valid schema event deserializes and creates projection through real Kafka`() {
        val event = PractitionerEventTestData.practitionerCreatedEvent()
        val eventJson = objectMapper.writeValueAsString(event)
        val elasticsearch = ElasticsearchAssertions(objectMapper)

        assertThat(KafkaSchemaSupport.validatePractitionerCreatedEvent(eventJson)).isEmpty()
        val deserialized = consumer.deserialize(eventJson)
        assertThat(deserialized.eventId).isEqualTo(event.eventId)
        assertThat(deserialized.aggregateId).isEqualTo(event.aggregateId)

        KafkaEventPublisher(objectMapper).use { publisher ->
            publisher.publish("practitioner-created", event)
        }

        AwaitilitySupport.untilAsserted {
            elasticsearch.refresh()
            val projection = elasticsearch.practitionerProjection(event.aggregateId.toString())
            val processedEvent = elasticsearch.processedEvent(event.eventId.toString())

            assertThat(projection).isNotNull
            assertThat(projection!!["aggregateVersion"].asLong()).isEqualTo(1)
            assertThat(processedEvent).isNotNull
        }
    }

    @Test
    fun `invalid event is rejected and does not create projection or processed-event record`() {
        val eventId = UUID.randomUUID()
        val practitionerId = UUID.randomUUID()
        val invalidEvent = """
            {
              "eventId": "$eventId",
              "eventType": "WrongEventType",
              "aggregateId": "$practitionerId",
              "aggregateVersion": 1,
              "occurredAt": "2026-06-01T00:00:00Z",
              "schemaVersion": 1,
              "payload": {
                "practitionerId": "$practitionerId",
                "firstName": "Ada",
                "lastName": "Lovelace",
                "specialty": "CARDIOLOGY",
                "city": "PARIS",
                "teleconsultationEnabled": true
              }
            }
        """.trimIndent()
        val elasticsearch = ElasticsearchAssertions(objectMapper)

        assertThat(KafkaSchemaSupport.validatePractitionerCreatedEvent(invalidEvent)).isNotEmpty

        assertThatThrownBy { consumer.deserialize(invalidEvent) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Invalid eventType")

        KafkaEventPublisher(objectMapper).use { publisher ->
            publisher.publishRaw("practitioner-created", practitionerId.toString(), invalidEvent)
        }

        AwaitilitySupport.untilAsserted {
            elasticsearch.refresh()
            assertThat(elasticsearch.practitionerProjection(practitionerId.toString())).isNull()
            assertThat(elasticsearch.processedEvent(eventId.toString())).isNull()
        }
    }
}
