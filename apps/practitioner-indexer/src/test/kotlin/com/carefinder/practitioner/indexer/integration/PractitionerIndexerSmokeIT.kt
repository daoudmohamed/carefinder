package com.carefinder.practitioner.indexer.integration

import io.quarkus.test.junit.QuarkusIntegrationTest
import io.restassured.RestAssured.given
import org.junit.jupiter.api.Test

@QuarkusIntegrationTest
class PractitionerIndexerSmokeIT {
    @Test
    fun `packaged practitioner indexer exposes readiness health`() {
        given()
            .`when`()
            .get("/q/health/ready")
            .then()
            .statusCode(200)
    }
}
