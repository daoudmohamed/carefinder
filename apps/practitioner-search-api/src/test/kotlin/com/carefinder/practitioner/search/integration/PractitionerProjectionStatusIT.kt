package com.carefinder.practitioner.search.integration

import com.carefinder.practitioner.search.integration.support.ElasticsearchFixtures
import com.carefinder.practitioner.search.integration.support.ProjectionTestData
import com.carefinder.practitioner.search.integration.support.RestAssuredSupport
import com.fasterxml.jackson.databind.ObjectMapper
import io.quarkus.test.common.QuarkusTestResource
import io.quarkus.test.junit.QuarkusTest
import jakarta.inject.Inject
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.UUID

@QuarkusTest
@QuarkusTestResource(PractitionerSearchTestResource::class)
class PractitionerProjectionStatusIT {
    @Inject
    lateinit var objectMapper: ObjectMapper

    @Test
    fun `projection status returns known Elasticsearch projection`() {
        val projection = ProjectionTestData.practitionerProjection(
            displayName = "Ada Lovelace",
            specialty = "CARDIOLOGY",
            city = "PARIS",
            aggregateVersion = 7
        )
        ElasticsearchFixtures(objectMapper).indexAndRefresh(projection)

        val response = RestAssuredSupport.projectionStatus(projection.practitionerId.toString())

        response.then().statusCode(200)
        assertThat(response.jsonPath().getString("practitionerId")).isEqualTo(projection.practitionerId.toString())
        assertThat(response.jsonPath().getString("displayName")).isEqualTo("Ada Lovelace")
        assertThat(response.jsonPath().getString("specialty")).isEqualTo("CARDIOLOGY")
        assertThat(response.jsonPath().getString("city")).isEqualTo("PARIS")
        assertThat(response.jsonPath().getBoolean("teleconsultationEnabled")).isEqualTo(projection.teleconsultationEnabled)
        assertThat(response.jsonPath().getLong("aggregateVersion")).isEqualTo(7)
    }

    @Test
    fun `projection status returns not found for unknown projection`() {
        val response = RestAssuredSupport.projectionStatus(UUID.randomUUID().toString())

        response.then().statusCode(404)
    }
}
