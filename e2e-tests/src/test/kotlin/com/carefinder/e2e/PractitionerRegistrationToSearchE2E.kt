package com.carefinder.e2e

import com.carefinder.e2e.support.AwaitilitySupport
import com.carefinder.e2e.support.CareFinderHttpClient
import com.carefinder.e2e.support.CareFinderPlatform
import com.carefinder.e2e.support.TestData
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class PractitionerRegistrationToSearchE2E {
    @Test
    fun `registered practitioner becomes searchable through the running platform`() {
        CareFinderPlatform.start().use { platform ->
            val client = CareFinderHttpClient(platform)
            val request = TestData.registrationRequest()
            val registrationResponse = client.registerPractitioner(request)

            registrationResponse.then().statusCode(201)
            val practitionerId = registrationResponse.jsonPath().getString("practitionerId")
            assertThat(practitionerId).isEqualTo(request["practitionerId"])

            var lastProjectionResponse = ""
            AwaitilitySupport.untilAsserted {
                val projectionResponse = client.projectionStatus(practitionerId)
                lastProjectionResponse = projectionResponse.asString()
                assertThat(projectionResponse.statusCode())
                    .withFailMessage {
                        platform.diagnostics(
                            service = "practitioner-search-api",
                            endpoint = "GET /admin/projections/practitioners/{id}",
                            practitionerId = practitionerId,
                            lastHttpResponse = registrationResponse.asString(),
                            lastProjectionResponse = lastProjectionResponse
                        ).render()
                    }
                    .isEqualTo(200)
                assertThat(projectionResponse.jsonPath().getString("practitionerId")).isEqualTo(practitionerId)
                assertThat(projectionResponse.jsonPath().getLong("aggregateVersion")).isEqualTo(1)
            }

            val searchResponse = client.search("CARDIOLOGY", "PARIS")
            searchResponse.then().statusCode(200)

            val resultIds = searchResponse.jsonPath().getList<String>("items.practitionerId")
            assertThat(resultIds)
                .withFailMessage {
                    platform.diagnostics(
                        service = "practitioner-search-api",
                        endpoint = "GET /practitioners/search?specialty=CARDIOLOGY&city=PARIS",
                        practitionerId = practitionerId,
                        lastHttpResponse = registrationResponse.asString(),
                        lastProjectionResponse = lastProjectionResponse,
                        lastSearchResponse = searchResponse.asString()
                    ).render()
                }
                .contains(practitionerId)
        }
    }
}
