package com.carefinder.practitioner.api.integration

import com.carefinder.practitioner.api.integration.support.AwaitilitySupport
import com.carefinder.practitioner.api.integration.support.Diagnostics
import com.carefinder.practitioner.api.integration.support.KafkaEventObserver
import com.carefinder.practitioner.api.integration.support.ObservedKafkaEvent
import com.carefinder.practitioner.api.integration.support.PractitionerTestData
import com.carefinder.practitioner.api.integration.support.RestAssuredSupport
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import io.quarkus.test.common.QuarkusTestResource
import io.quarkus.test.junit.QuarkusTest
import jakarta.inject.Inject
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@QuarkusTest
@QuarkusTestResource(PractitionerApiTestResource::class)
class PractitionerEventPublicationIT {
    @Inject
    lateinit var objectMapper: ObjectMapper

    @Test
    fun `registering a practitioner publishes PractitionerCreated event to Kafka`() {
        val request = PractitionerTestData.registrationRequest()

        KafkaEventObserver().use { observer ->
            observer.subscribe("practitioner-created")

            val response = RestAssuredSupport.postJson("/admin/practitioners", request)
            response.then().statusCode(201)

            var observedEvent: ObservedKafkaEvent? = null
            AwaitilitySupport.untilAsserted {
                observedEvent = observer.pollForAggregate(request.practitionerId.toString())
                assertThat(observedEvent)
                    .withFailMessage {
                        Diagnostics(
                            service = "practitioner-api",
                            endpoint = "POST /admin/practitioners",
                            practitionerId = request.practitionerId.toString(),
                            lastHttpResponse = response.asString(),
                            infrastructureState = "No Kafka record observed on practitioner-created yet"
                        ).render()
                    }
                    .isNotNull()
            }

            assertThat(observedEvent!!.topic).isEqualTo("practitioner-created")
            assertThat(observedEvent!!.key).isEqualTo(request.practitionerId.toString())
            val event = objectMapper.readTree(observedEvent!!.value)
            assertPractitionerCreatedEvent(event, request)
        }
    }

    private fun assertPractitionerCreatedEvent(
        event: JsonNode,
        request: com.carefinder.practitioner.api.adapter.`in`.rest.admin.RegisterPractitionerRequest
    ) {
        assertThat(event["eventId"].asText()).isNotBlank()
        assertThat(event["eventType"].asText()).isEqualTo("PractitionerCreated")
        assertThat(event["aggregateId"].asText()).isEqualTo(request.practitionerId.toString())
        assertThat(event["aggregateVersion"].asLong()).isEqualTo(1)
        assertThat(event["occurredAt"].asText()).isNotBlank()
        assertThat(event["schemaVersion"].asInt()).isEqualTo(1)
        assertThat(event["payload"]["practitionerId"].asText()).isEqualTo(request.practitionerId.toString())
        assertThat(event["payload"]["firstName"].asText()).isEqualTo(request.firstName)
        assertThat(event["payload"]["lastName"].asText()).isEqualTo(request.lastName)
        assertThat(event["payload"]["specialty"].asText()).isEqualTo(request.specialty)
        assertThat(event["payload"]["city"].asText()).isEqualTo(request.city)
        assertThat(event["payload"]["teleconsultationEnabled"].asBoolean()).isEqualTo(request.teleconsultationEnabled)
    }
}
