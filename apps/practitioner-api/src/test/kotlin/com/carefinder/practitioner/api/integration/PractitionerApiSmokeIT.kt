package com.carefinder.practitioner.api.integration

import io.quarkus.test.junit.QuarkusIntegrationTest
import io.restassured.RestAssured.given
import org.junit.jupiter.api.Test

@QuarkusIntegrationTest
class PractitionerApiSmokeIT {
    @Test
    fun `packaged practitioner api exposes readiness health`() {
        given()
            .`when`()
            .get("/q/health/ready")
            .then()
            .statusCode(200)
    }
}
