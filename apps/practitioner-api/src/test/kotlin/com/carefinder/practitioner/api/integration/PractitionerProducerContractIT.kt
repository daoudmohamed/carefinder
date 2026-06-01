package com.carefinder.practitioner.api.integration

import com.carefinder.practitioner.api.integration.support.AwaitilitySupport
import com.carefinder.practitioner.api.integration.support.Diagnostics
import com.carefinder.practitioner.api.integration.support.KafkaEventObserver
import com.carefinder.practitioner.api.integration.support.KafkaSchemaSupport
import com.carefinder.practitioner.api.integration.support.PractitionerTestData
import com.carefinder.practitioner.api.integration.support.RestAssuredSupport
import io.quarkus.test.common.QuarkusTestResource
import io.quarkus.test.junit.QuarkusTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@QuarkusTest
@QuarkusTestResource(PractitionerApiTestResource::class)
class PractitionerProducerContractIT {
    @Test
    fun `published PractitionerCreated event conforms to shared Kafka schema`() {
        val request = PractitionerTestData.registrationRequest()

        KafkaEventObserver().use { observer ->
            observer.subscribe("practitioner-created")

            val response = RestAssuredSupport.postJson("/admin/practitioners", request)
            response.then().statusCode(201)

            var observedEventJson: String? = null
            AwaitilitySupport.untilAsserted {
                observedEventJson = observer.pollForAggregate(request.practitionerId.toString())?.value
                assertThat(observedEventJson)
                    .withFailMessage {
                        Diagnostics(
                            service = "practitioner-api",
                            endpoint = "POST /admin/practitioners",
                            practitionerId = request.practitionerId.toString(),
                            lastHttpResponse = response.asString(),
                            infrastructureState = "No Kafka record observed for producer contract validation"
                        ).render()
                    }
                    .isNotNull()
            }

            val validationErrors = KafkaSchemaSupport.validatePractitionerCreatedEvent(observedEventJson!!)
            assertThat(validationErrors).isEmpty()
        }
    }

    @Test
    fun `producer contract validation rejects missing envelope and payload fields`() {
        val invalidEvent = """
            {
              "eventType": "PractitionerCreated",
              "aggregateId": "05bcdb87-5039-4d24-8caa-c7f2ff6861ef",
              "aggregateVersion": 1,
              "schemaVersion": 1,
              "payload": {
                "practitionerId": "05bcdb87-5039-4d24-8caa-c7f2ff6861ef",
                "firstName": "Ada",
                "specialty": "CARDIOLOGY",
                "city": "PARIS"
              }
            }
        """.trimIndent()

        val validationErrors = KafkaSchemaSupport.validatePractitionerCreatedEvent(invalidEvent)

        assertThat(validationErrors)
            .anySatisfy { assertThat(it).contains("eventId") }
            .anySatisfy { assertThat(it).contains("occurredAt") }
            .anySatisfy { assertThat(it).contains("lastName") }
            .anySatisfy { assertThat(it).contains("teleconsultationEnabled") }
    }
}
