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
import java.util.UUID

@QuarkusTest
@QuarkusTestResource(PractitionerIndexerTestResource::class)
class AggregateVersionProtectionIT {
    @Inject
    lateinit var objectMapper: ObjectMapper

    @Test
    fun `older aggregate version cannot overwrite newer projection`() {
        val practitionerId = UUID.randomUUID()
        val newerEvent = PractitionerEventTestData.practitionerCreatedEvent(
            practitionerId = practitionerId,
            aggregateVersion = 2,
            firstName = "Grace",
            lastName = "Hopper",
            specialty = "NEUROLOGY",
            city = "LYON",
            teleconsultationEnabled = false
        )
        val staleEvent = PractitionerEventTestData.practitionerCreatedEvent(
            practitionerId = practitionerId,
            aggregateVersion = 1,
            firstName = "Ada",
            lastName = "Lovelace",
            specialty = "CARDIOLOGY",
            city = "PARIS",
            teleconsultationEnabled = true
        )
        val elasticsearch = ElasticsearchAssertions(objectMapper)

        KafkaEventPublisher(objectMapper).use { publisher ->
            publisher.publish("practitioner-created", newerEvent)
            AwaitilitySupport.untilAsserted {
                elasticsearch.refresh()
                val projection = elasticsearch.practitionerProjection(practitionerId.toString())
                assertThat(projection).isNotNull
                assertThat(projection!!["aggregateVersion"].asLong()).isEqualTo(2)
                assertThat(projection["displayName"].asText()).isEqualTo("Grace Hopper")
            }

            publisher.publish("practitioner-created", staleEvent)

            AwaitilitySupport.untilAsserted {
                elasticsearch.refresh()
                val projection = elasticsearch.practitionerProjection(practitionerId.toString())
                val staleProcessedEvent = elasticsearch.processedEvent(staleEvent.eventId.toString())

                assertThat(staleProcessedEvent).isNotNull
                assertThat(projection).isNotNull
                assertThat(projection!!["aggregateVersion"].asLong()).isEqualTo(2)
                assertThat(projection["lastEventId"].asText()).isEqualTo(newerEvent.eventId.toString())
                assertThat(projection["displayName"].asText()).isEqualTo("Grace Hopper")
                assertThat(projection["specialty"].asText()).isEqualTo("NEUROLOGY")
                assertThat(projection["city"].asText()).isEqualTo("LYON")
                assertThat(projection["teleconsultationEnabled"].asBoolean()).isFalse()
            }
        }
    }
}
