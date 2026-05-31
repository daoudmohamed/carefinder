package com.carefinder.practitioner.api.adapter.out.persistence

import com.carefinder.practitioner.api.domain.model.Practitioner
import io.quarkus.hibernate.orm.panache.kotlin.PanacheCompanion
import io.quarkus.hibernate.orm.panache.kotlin.PanacheEntityBase
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "practitioners")
class PractitionerEntity : PanacheEntityBase {
    @Id
    @Column(name = "practitioner_id", nullable = false)
    lateinit var practitionerId: UUID

    @Column(nullable = false, unique = true)
    lateinit var npi: String

    @Column(name = "first_name", nullable = false)
    lateinit var firstName: String

    @Column(name = "last_name", nullable = false)
    lateinit var lastName: String

    @Column(nullable = false)
    lateinit var specialty: String

    @Column(nullable = false)
    lateinit var city: String

    @Column(name = "teleconsultation_enabled", nullable = false)
    var teleconsultationEnabled: Boolean = false

    @Column(name = "aggregate_version", nullable = false)
    var aggregateVersion: Long = 1

    @Column(name = "created_at", nullable = false)
    lateinit var createdAt: Instant

    fun toDomain(): Practitioner =
        Practitioner(
            practitionerId = practitionerId,
            npi = npi,
            firstName = firstName,
            lastName = lastName,
            specialty = specialty,
            city = city,
            teleconsultationEnabled = teleconsultationEnabled,
            aggregateVersion = aggregateVersion,
            createdAt = createdAt
        )

    companion object : PanacheCompanion<PractitionerEntity> {
        fun fromDomain(practitioner: Practitioner): PractitionerEntity =
            PractitionerEntity().apply {
                practitionerId = practitioner.practitionerId
                npi = practitioner.npi
                firstName = practitioner.firstName
                lastName = practitioner.lastName
                specialty = practitioner.specialty
                city = practitioner.city
                teleconsultationEnabled = practitioner.teleconsultationEnabled
                aggregateVersion = practitioner.aggregateVersion
                createdAt = practitioner.createdAt
            }
    }
}

