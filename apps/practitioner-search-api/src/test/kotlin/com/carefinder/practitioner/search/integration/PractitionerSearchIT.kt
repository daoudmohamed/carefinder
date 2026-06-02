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

@QuarkusTest
@QuarkusTestResource(PractitionerSearchTestResource::class)
class PractitionerSearchIT {
    @Inject
    lateinit var objectMapper: ObjectMapper

    @Test
    fun `search by specialty returns only matching practitioners`() {
        val matching = ProjectionTestData.practitionerProjection(displayName = "Ada Cardio", specialty = "CARDIOLOGY", city = "PARIS")
        val nonMatching = ProjectionTestData.practitionerProjection(displayName = "Grace Neuro", specialty = "NEUROLOGY", city = "PARIS")
        ElasticsearchFixtures(objectMapper).indexAndRefresh(matching, nonMatching)

        val response = RestAssuredSupport.search(specialty = "CARDIOLOGY")

        response.then().statusCode(200)
        val specialties = response.jsonPath().getList<String>("items.specialty")
        val ids = response.jsonPath().getList<String>("items.practitionerId")
        assertThat(specialties).contains("CARDIOLOGY").allMatch { it == "CARDIOLOGY" }
        assertThat(ids).contains(matching.practitionerId.toString())
        assertThat(ids).doesNotContain(nonMatching.practitionerId.toString())
    }

    @Test
    fun `search by city returns only matching practitioners`() {
        val matching = ProjectionTestData.practitionerProjection(displayName = "Ada Paris", specialty = "CARDIOLOGY", city = "PARIS")
        val nonMatching = ProjectionTestData.practitionerProjection(displayName = "Grace Lyon", specialty = "CARDIOLOGY", city = "LYON")
        ElasticsearchFixtures(objectMapper).indexAndRefresh(matching, nonMatching)

        val response = RestAssuredSupport.search(city = "PARIS")

        response.then().statusCode(200)
        val cities = response.jsonPath().getList<String>("items.city")
        val ids = response.jsonPath().getList<String>("items.practitionerId")
        assertThat(cities).contains("PARIS").allMatch { it == "PARIS" }
        assertThat(ids).contains(matching.practitionerId.toString())
        assertThat(ids).doesNotContain(nonMatching.practitionerId.toString())
    }

    @Test
    fun `search by specialty and city returns only practitioners matching both filters`() {
        val matching = ProjectionTestData.practitionerProjection(displayName = "Ada Paris Cardio", specialty = "CARDIOLOGY", city = "PARIS")
        val wrongCity = ProjectionTestData.practitionerProjection(displayName = "Grace Lyon Cardio", specialty = "CARDIOLOGY", city = "LYON")
        val wrongSpecialty = ProjectionTestData.practitionerProjection(displayName = "Linus Paris Derm", specialty = "DERMATOLOGY", city = "PARIS")
        ElasticsearchFixtures(objectMapper).indexAndRefresh(matching, wrongCity, wrongSpecialty)

        val response = RestAssuredSupport.search(specialty = "CARDIOLOGY", city = "PARIS")

        response.then().statusCode(200)
        val ids = response.jsonPath().getList<String>("items.practitionerId")
        val specialties = response.jsonPath().getList<String>("items.specialty")
        val cities = response.jsonPath().getList<String>("items.city")
        assertThat(ids).contains(matching.practitionerId.toString())
        assertThat(ids).doesNotContain(wrongCity.practitionerId.toString(), wrongSpecialty.practitionerId.toString())
        assertThat(specialties).allMatch { it == "CARDIOLOGY" }
        assertThat(cities).allMatch { it == "PARIS" }
    }
}
