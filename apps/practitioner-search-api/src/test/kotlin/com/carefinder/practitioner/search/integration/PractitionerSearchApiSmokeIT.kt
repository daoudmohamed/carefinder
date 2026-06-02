package com.carefinder.practitioner.search.integration

import io.quarkus.test.junit.QuarkusIntegrationTest
import io.restassured.RestAssured.given
import org.junit.jupiter.api.Test

@QuarkusIntegrationTest
class PractitionerSearchApiSmokeIT {
    @Test
    fun `packaged practitioner search api exposes readiness health`() {
        given()
            .`when`()
            .get("/q/health/ready")
            .then()
            .statusCode(200)
    }
}
