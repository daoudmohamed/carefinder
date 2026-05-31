package com.carefinder.practitioner.indexer.adapter.out.elasticsearch

import com.carefinder.practitioner.indexer.application.port.out.PractitionerProjectionRepository
import com.carefinder.practitioner.indexer.domain.model.PractitionerProjection
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class ElasticsearchPractitionerProjectionRepository(
    private val elasticsearch: ElasticsearchSupport
) : PractitionerProjectionRepository {
    override fun findByPractitionerId(practitionerId: UUID): PractitionerProjection? =
        elasticsearch.get("practitioners", practitionerId.toString(), PractitionerProjection::class.java)

    override fun upsert(projection: PractitionerProjection) {
        elasticsearch.put("practitioners", projection.practitionerId.toString(), projection)
    }
}
