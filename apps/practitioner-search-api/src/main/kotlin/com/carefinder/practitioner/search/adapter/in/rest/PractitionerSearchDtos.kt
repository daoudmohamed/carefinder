package com.carefinder.practitioner.search.adapter.`in`.rest

import com.carefinder.practitioner.search.domain.model.PageResult
import com.carefinder.practitioner.search.domain.model.PractitionerSearchResult
import java.util.UUID

data class PractitionerSearchResultResponse(
    val practitionerId: UUID,
    val displayName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean
) {
    companion object {
        fun from(result: PractitionerSearchResult): PractitionerSearchResultResponse =
            PractitionerSearchResultResponse(
                result.practitionerId,
                result.displayName,
                result.specialty,
                result.city,
                result.teleconsultationEnabled
            )
    }
}

data class SearchResponse(
    val items: List<PractitionerSearchResultResponse>,
    val limit: Int,
    val offset: Int,
    val hasMore: Boolean
) {
    companion object {
        fun from(result: PageResult<PractitionerSearchResult>): SearchResponse =
            SearchResponse(result.items.map { PractitionerSearchResultResponse.from(it) }, result.limit, result.offset, result.hasMore)
    }
}

data class ErrorResponse(val code: String, val message: String)

