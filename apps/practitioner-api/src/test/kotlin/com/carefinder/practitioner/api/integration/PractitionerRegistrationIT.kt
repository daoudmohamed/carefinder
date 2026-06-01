package com.carefinder.practitioner.api.integration

import com.carefinder.practitioner.api.integration.support.PractitionerTestData
import com.carefinder.practitioner.api.integration.support.RestAssuredSupport
import io.quarkus.test.common.QuarkusTestResource
import io.quarkus.test.junit.QuarkusTest
import jakarta.inject.Inject
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.UUID
import javax.sql.DataSource

@QuarkusTest
@QuarkusTestResource(PractitionerApiTestResource::class)
class PractitionerRegistrationIT {
    @Inject
    lateinit var dataSource: DataSource

    @Test
    fun `registering a practitioner returns created response and persists source record`() {
        val request = PractitionerTestData.registrationRequest()

        val response = RestAssuredSupport.postJson("/admin/practitioners", request)

        response.then().statusCode(201)
        val practitionerId = UUID.fromString(response.jsonPath().getString("practitionerId"))
        assertThat(practitionerId).isEqualTo(request.practitionerId)
        assertThat(response.jsonPath().getString("npi")).isEqualTo(request.npi)
        assertThat(response.jsonPath().getBoolean("persisted")).isTrue()
        assertThat(response.jsonPath().getBoolean("eventAccepted")).isTrue()

        val persisted = findPersistedPractitioner(request.practitionerId)
        assertThat(persisted).isEqualTo(
            PersistedPractitioner(
                practitionerId = request.practitionerId,
                npi = request.npi,
                firstName = request.firstName,
                lastName = request.lastName,
                specialty = request.specialty,
                city = request.city,
                teleconsultationEnabled = request.teleconsultationEnabled,
                aggregateVersion = 1
            )
        )
    }

    private fun findPersistedPractitioner(practitionerId: UUID): PersistedPractitioner? =
        dataSource.connection.use { connection ->
            connection.prepareStatement(
                """
                SELECT practitioner_id, npi, first_name, last_name, specialty, city,
                       teleconsultation_enabled, aggregate_version
                FROM practitioners
                WHERE practitioner_id = ?
                """.trimIndent()
            ).use { statement ->
                statement.setObject(1, practitionerId)
                statement.executeQuery().use { resultSet ->
                    if (!resultSet.next()) return null
                    PersistedPractitioner(
                        practitionerId = resultSet.getObject("practitioner_id", UUID::class.java),
                        npi = resultSet.getString("npi"),
                        firstName = resultSet.getString("first_name"),
                        lastName = resultSet.getString("last_name"),
                        specialty = resultSet.getString("specialty"),
                        city = resultSet.getString("city"),
                        teleconsultationEnabled = resultSet.getBoolean("teleconsultation_enabled"),
                        aggregateVersion = resultSet.getLong("aggregate_version")
                    )
                }
            }
        }
}

private data class PersistedPractitioner(
    val practitionerId: UUID,
    val npi: String,
    val firstName: String,
    val lastName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean,
    val aggregateVersion: Long
)
