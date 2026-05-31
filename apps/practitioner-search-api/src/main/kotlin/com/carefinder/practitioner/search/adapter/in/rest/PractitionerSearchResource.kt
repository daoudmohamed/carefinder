package com.carefinder.practitioner.search.adapter.`in`.rest

import com.carefinder.practitioner.search.application.port.`in`.SearchPractitionersUseCase
import com.carefinder.practitioner.search.domain.model.PageRequest
import com.carefinder.practitioner.search.domain.model.SearchCriteria
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType

@Path("/practitioners/search")
@Produces(MediaType.APPLICATION_JSON)
class PractitionerSearchResource(
    private val searchPractitionersUseCase: SearchPractitionersUseCase
) {
    @GET
    fun search(
        @QueryParam("specialty") specialty: String?,
        @QueryParam("city") city: String?,
        @QueryParam("limit") limit: Int?,
        @QueryParam("offset") offset: Int?
    ): SearchResponse {
        val result = searchPractitionersUseCase.search(
            SearchCriteria(specialty, city),
            PageRequest(limit ?: 20, offset ?: 0)
        )
        return SearchResponse.from(result)
    }
}

