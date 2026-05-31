package com.carefinder.practitioner.search.adapter.out.elasticsearch

import com.carefinder.practitioner.search.application.port.out.PractitionerProjectionRepository
import com.carefinder.practitioner.search.domain.model.PractitionerProjection
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class ElasticsearchPractitionerProjectionRepository(
    private val elasticsearch: ElasticsearchSupport
) : PractitionerProjectionRepository {
    override fun findByPractitionerId(practitionerId: UUID): PractitionerProjection? =
        elasticsearch.get("practitioners", practitionerId.toString(), PractitionerProjection::class.java)
}
