package com.carefinder.practitioner.api.integration.support

import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import io.restassured.response.Response

object RestAssuredSupport {
    fun postJson(path: String, body: Any): Response =
        given()
            .contentType(ContentType.JSON)
            .body(body)
            .`when`()
            .post(path)

    fun getJson(path: String): Response =
        given()
            .accept(ContentType.JSON)
            .`when`()
            .get(path)
}
