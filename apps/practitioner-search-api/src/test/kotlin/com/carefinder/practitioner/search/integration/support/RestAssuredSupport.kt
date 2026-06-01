package com.carefinder.practitioner.search.integration.support

import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import io.restassured.response.Response

object RestAssuredSupport {
    fun search(specialty: String? = null, city: String? = null, limit: Int? = null, offset: Int? = null): Response {
        val request = given().accept(ContentType.JSON)
        specialty?.let { request.queryParam("specialty", it) }
        city?.let { request.queryParam("city", it) }
        limit?.let { request.queryParam("limit", it) }
        offset?.let { request.queryParam("offset", it) }

        return request.`when`().get("/practitioners/search")
    }

    fun projectionStatus(practitionerId: String): Response =
        given()
            .accept(ContentType.JSON)
            .`when`()
            .get("/admin/projections/practitioners/{id}", practitionerId)
}
