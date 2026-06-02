package com.carefinder.e2e.support

import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import io.restassured.response.Response

class CareFinderHttpClient(private val platform: CareFinderPlatform) {
    fun registerPractitioner(request: Map<String, Any>): Response =
        given()
            .baseUri(platform.practitionerApiBaseUrl)
            .contentType(ContentType.JSON)
            .body(request)
            .`when`()
            .post("/admin/practitioners")

    fun projectionStatus(practitionerId: String): Response =
        given()
            .baseUri(platform.searchApiBaseUrl)
            .accept(ContentType.JSON)
            .`when`()
            .get("/admin/projections/practitioners/{id}", practitionerId)

    fun search(specialty: String, city: String): Response =
        given()
            .baseUri(platform.searchApiBaseUrl)
            .accept(ContentType.JSON)
            .queryParam("specialty", specialty)
            .queryParam("city", city)
            .`when`()
            .get("/practitioners/search")
}
