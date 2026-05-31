package com.carefinder.practitioner.api.adapter.out.persistence

import com.carefinder.practitioner.api.application.port.out.PractitionerRepository
import com.carefinder.practitioner.api.domain.model.Practitioner
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class PanachePractitionerRepository : PractitionerRepository {
    override fun existsByPractitionerId(practitionerId: UUID): Boolean =
        PractitionerEntity.count("practitionerId", practitionerId) > 0

    override fun existsByNpi(npi: String): Boolean =
        PractitionerEntity.count("npi", npi) > 0

    override fun save(practitioner: Practitioner): Practitioner {
        val entity = PractitionerEntity.fromDomain(practitioner)
        entity.persist()
        return entity.toDomain()
    }

    override fun findByPractitionerId(practitionerId: UUID): Practitioner? =
        PractitionerEntity.find("practitionerId", practitionerId).firstResult()?.toDomain()
}
