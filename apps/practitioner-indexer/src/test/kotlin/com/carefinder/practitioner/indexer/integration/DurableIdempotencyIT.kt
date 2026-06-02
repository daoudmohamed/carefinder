package com.carefinder.practitioner.indexer.integration

import com.carefinder.practitioner.indexer.integration.support.AwaitilitySupport
import com.carefinder.practitioner.indexer.integration.support.ElasticsearchAssertions
import com.carefinder.practitioner.indexer.integration.support.KafkaEventPublisher
import com.carefinder.practitioner.indexer.integration.support.PractitionerEventTestData
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import io.quarkus.test.common.QuarkusTestResource
import io.quarkus.test.junit.QuarkusTest
import jakarta.inject.Inject
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@QuarkusTest
@QuarkusTestResource(PractitionerIndexerTestResource::class)
class DurableIdempotencyIT {
    @Inject
    lateinit var objectMapper: ObjectMapper

    @Test
    fun `duplicate delivery does not corrupt projection or duplicate processed-event record`() {
        val event = PractitionerEventTestData.practitionerCreatedEvent()
        val elasticsearch = ElasticsearchAssertions(objectMapper)

        KafkaEventPublisher(objectMapper).use { publisher ->
            publisher.publish("practitioner-created", event)
            val initialProjection = awaitProjectionAndProcessedEvent(elasticsearch, event.aggregateId.toString(), event.eventId.toString())

            publisher.publish("practitioner-created", event)

            AwaitilitySupport.untilAsserted {
                elasticsearch.refresh()
                val projection = elasticsearch.practitionerProjection(event.aggregateId.toString())
                val processedEvent = elasticsearch.processedEvent(event.eventId.toString())

                assertThat(projection).isNotNull
                assertThat(projection!!.toString()).isEqualTo(initialProjection.toString())
                assertThat(processedEvent).isNotNull
                assertThat(processedEvent!!["eventId"].asText()).isEqualTo(event.eventId.toString())
            }
        }
    }

    @Test
    fun `durable processed-event record keeps duplicate delivery safe after process state is discarded`() {
        val event = PractitionerEventTestData.practitionerCreatedEvent()
        val duplicateWithChangedPayload = event.copy(
            payload = event.payload.copy(
                firstName = "Grace",
                lastName = "Hopper",
                specialty = "NEUROLOGY",
                city = "LYON",
                teleconsultationEnabled = false
            )
        )
        val elasticsearch = ElasticsearchAssertions(objectMapper)

        KafkaEventPublisher(objectMapper).use { publisher ->
            publisher.publish("practitioner-created", event)
            val initialProjection = awaitProjectionAndProcessedEvent(elasticsearch, event.aggregateId.toString(), event.eventId.toString())

            publisher.publish("practitioner-created", duplicateWithChangedPayload)

            AwaitilitySupport.untilAsserted {
                elasticsearch.refresh()
                val projection = elasticsearch.practitionerProjection(event.aggregateId.toString())
                val processedEvent = elasticsearch.processedEvent(event.eventId.toString())

                assertThat(processedEvent).isNotNull
                assertThat(projection).isNotNull
                assertThat(projection!!.toString()).isEqualTo(initialProjection.toString())
                assertThat(projection["displayName"].asText()).isEqualTo("Ada Lovelace")
                assertThat(projection["specialty"].asText()).isEqualTo("CARDIOLOGY")
            }
        }
    }

    private fun awaitProjectionAndProcessedEvent(
        elasticsearch: ElasticsearchAssertions,
        practitionerId: String,
        eventId: String
    ): JsonNode {
        var projection: JsonNode? = null
        AwaitilitySupport.untilAsserted {
            elasticsearch.refresh()
            projection = elasticsearch.practitionerProjection(practitionerId)
            assertThat(projection).isNotNull
            assertThat(elasticsearch.processedEvent(eventId)).isNotNull
        }
        return projection!!
    }
}
