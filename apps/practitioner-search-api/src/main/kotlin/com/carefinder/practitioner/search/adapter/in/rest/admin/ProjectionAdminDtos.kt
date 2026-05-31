package com.carefinder.practitioner.search.adapter.`in`.rest.admin

import com.carefinder.practitioner.search.domain.model.PractitionerProjection
import java.time.Instant
import java.util.UUID

data class ProjectionResponse(
    val practitionerId: UUID,
    val displayName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean,
    val aggregateVersion: Long,
    val projectedAt: Instant?
) {
    companion object {
        fun from(projection: PractitionerProjection): ProjectionResponse =
            ProjectionResponse(
                projection.practitionerId,
                projection.displayName,
                projection.specialty,
                projection.city,
                projection.teleconsultationEnabled,
                projection.aggregateVersion,
                projection.projectedAt
            )
    }
}

