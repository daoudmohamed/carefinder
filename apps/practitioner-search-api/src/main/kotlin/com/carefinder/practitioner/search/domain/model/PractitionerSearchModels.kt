package com.carefinder.practitioner.search.domain.model

import java.time.Instant
import java.util.UUID

data class SearchCriteria(
    val specialty: String?,
    val city: String?
) {
    init {
        require(!specialty.isNullOrBlank() || !city.isNullOrBlank()) { "specialty or city is required" }
    }
}

data class PageRequest(val limit: Int = 20, val offset: Int = 0) {
    init {
        require(limit in 1..100) { "limit must be between 1 and 100" }
        require(offset >= 0) { "offset must be greater than or equal to 0" }
    }
}

data class PageResult<T>(
    val items: List<T>,
    val limit: Int,
    val offset: Int,
    val hasMore: Boolean
)

data class PractitionerSearchResult(
    val practitionerId: UUID,
    val displayName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean
)

data class PractitionerProjection(
    val practitionerId: UUID,
    val displayName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean,
    val aggregateVersion: Long,
    val lastEventId: UUID? = null,
    val projectedAt: Instant? = null
) {
    fun toSearchResult(): PractitionerSearchResult =
        PractitionerSearchResult(practitionerId, displayName, specialty, city, teleconsultationEnabled)
}

