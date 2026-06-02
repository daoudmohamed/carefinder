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
class PractitionerSearchPaginationIT {
    @Inject
    lateinit var objectMapper: ObjectMapper

    @Test
    fun `first page returns requested page size and indicates more matching results`() {
        val projections = listOf(
            ProjectionTestData.practitionerProjection(displayName = "Ada Alpha", specialty = "CARDIOLOGY", city = "PARIS"),
            ProjectionTestData.practitionerProjection(displayName = "Ada Beta", specialty = "CARDIOLOGY", city = "PARIS"),
            ProjectionTestData.practitionerProjection(displayName = "Ada Gamma", specialty = "CARDIOLOGY", city = "PARIS")
        )
        ElasticsearchFixtures(objectMapper).indexAndRefresh(*projections.toTypedArray())

        val response = RestAssuredSupport.search(specialty = "CARDIOLOGY", city = "PARIS", limit = 2, offset = 0)

        response.then().statusCode(200)
        assertThat(response.jsonPath().getList<Any>("items")).hasSize(2)
        assertThat(response.jsonPath().getInt("limit")).isEqualTo(2)
        assertThat(response.jsonPath().getInt("offset")).isEqualTo(0)
        assertThat(response.jsonPath().getBoolean("hasMore")).isTrue()
        assertThat(response.jsonPath().getList<String>("items.displayName")).containsExactly("Ada Alpha", "Ada Beta")
    }

    @Test
    fun `second page excludes first page items and exposes page metadata`() {
        val projections = listOf(
            ProjectionTestData.practitionerProjection(displayName = "Page Alpha", specialty = "CARDIOLOGY", city = "PARIS"),
            ProjectionTestData.practitionerProjection(displayName = "Page Beta", specialty = "CARDIOLOGY", city = "PARIS"),
            ProjectionTestData.practitionerProjection(displayName = "Page Gamma", specialty = "CARDIOLOGY", city = "PARIS")
        )
        ElasticsearchFixtures(objectMapper).indexAndRefresh(*projections.toTypedArray())

        val firstPage = RestAssuredSupport.search(specialty = "CARDIOLOGY", city = "PARIS", limit = 2, offset = 0)
        val secondPage = RestAssuredSupport.search(specialty = "CARDIOLOGY", city = "PARIS", limit = 2, offset = 2)

        firstPage.then().statusCode(200)
        secondPage.then().statusCode(200)
        val firstPageIds = firstPage.jsonPath().getList<String>("items.practitionerId")
        val secondPageIds = secondPage.jsonPath().getList<String>("items.practitionerId")

        assertThat(secondPage.jsonPath().getInt("limit")).isEqualTo(2)
        assertThat(secondPage.jsonPath().getInt("offset")).isEqualTo(2)
        assertThat(secondPage.jsonPath().getList<Any>("items")).isNotEmpty
        assertThat(secondPageIds).doesNotContainAnyElementsOf(firstPageIds)
    }
}
