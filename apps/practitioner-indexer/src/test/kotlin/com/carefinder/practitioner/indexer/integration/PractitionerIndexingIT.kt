package com.carefinder.practitioner.indexer.integration

import com.carefinder.practitioner.indexer.integration.support.AwaitilitySupport
import com.carefinder.practitioner.indexer.integration.support.ElasticsearchAssertions
import com.carefinder.practitioner.indexer.integration.support.KafkaEventPublisher
import com.carefinder.practitioner.indexer.integration.support.PractitionerEventTestData
import com.fasterxml.jackson.databind.ObjectMapper
import io.quarkus.test.common.QuarkusTestResource
import io.quarkus.test.junit.QuarkusTest
import jakarta.inject.Inject
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@QuarkusTest
@QuarkusTestResource(PractitionerIndexerTestResource::class)
class PractitionerIndexingIT {
    @Inject
    lateinit var objectMapper: ObjectMapper

    @Test
    fun `valid Kafka event creates practitioner projection and durable processed-event record`() {
        val event = PractitionerEventTestData.practitionerCreatedEvent()
        val elasticsearch = ElasticsearchAssertions(objectMapper)

        KafkaEventPublisher(objectMapper).use { publisher ->
            publisher.publish("practitioner-created", event)
        }

        AwaitilitySupport.untilAsserted {
            elasticsearch.refresh()
            val projection = elasticsearch.practitionerProjection(event.aggregateId.toString())
            val processedEvent = elasticsearch.processedEvent(event.eventId.toString())

            assertThat(projection).isNotNull
            assertThat(projection!!["practitionerId"].asText()).isEqualTo(event.payload.practitionerId.toString())
            assertThat(projection["displayName"].asText()).isEqualTo("Ada Lovelace")
            assertThat(projection["specialty"].asText()).isEqualTo(event.payload.specialty)
            assertThat(projection["city"].asText()).isEqualTo(event.payload.city)
            assertThat(projection["teleconsultationEnabled"].asBoolean()).isEqualTo(event.payload.teleconsultationEnabled)
            assertThat(projection["aggregateVersion"].asLong()).isEqualTo(event.aggregateVersion)
            assertThat(projection["lastEventId"].asText()).isEqualTo(event.eventId.toString())

            assertThat(processedEvent).isNotNull
            assertThat(processedEvent!!["eventId"].asText()).isEqualTo(event.eventId.toString())
            assertThat(processedEvent["aggregateId"].asText()).isEqualTo(event.aggregateId.toString())
            assertThat(processedEvent["aggregateVersion"].asLong()).isEqualTo(event.aggregateVersion)
            assertThat(processedEvent["eventType"].asText()).isEqualTo("PractitionerCreated")
            assertThat(processedEvent["processedAt"].asText()).isNotBlank()
        }
    }
}
