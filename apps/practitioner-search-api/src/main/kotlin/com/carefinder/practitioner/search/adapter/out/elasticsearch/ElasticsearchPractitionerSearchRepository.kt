package com.carefinder.practitioner.search.adapter.out.elasticsearch

import com.carefinder.practitioner.search.application.port.out.PractitionerSearchRepository
import com.carefinder.practitioner.search.domain.model.PageRequest
import com.carefinder.practitioner.search.domain.model.PageResult
import com.carefinder.practitioner.search.domain.model.PractitionerProjection
import com.carefinder.practitioner.search.domain.model.PractitionerSearchResult
import com.carefinder.practitioner.search.domain.model.SearchCriteria
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ElasticsearchPractitionerSearchRepository(
    private val elasticsearch: ElasticsearchSupport,
    private val objectMapper: ObjectMapper
) : PractitionerSearchRepository {
    override fun search(criteria: SearchCriteria, pageRequest: PageRequest): PageResult<PractitionerSearchResult> {
        val filters = mutableListOf<Map<String, Any>>()
        criteria.specialty?.takeIf { it.isNotBlank() }?.let {
            filters += mapOf("term" to mapOf("specialty" to it))
        }
        criteria.city?.takeIf { it.isNotBlank() }?.let {
            filters += mapOf("term" to mapOf("city" to it))
        }
        val body = mapOf(
            "from" to pageRequest.offset,
            "size" to pageRequest.limit + 1,
            "query" to mapOf("bool" to mapOf("filter" to filters)),
            "sort" to listOf(mapOf("displayName" to mapOf("order" to "asc")))
        )
        val response: Map<String, Any?> = objectMapper.readValue(elasticsearch.search(objectMapper.writeValueAsString(body)))
        val hits = ((response["hits"] as Map<*, *>)["hits"] as List<*>)
        val projections = hits.mapNotNull {
            val hit = it as Map<*, *>
            objectMapper.convertValue(hit["_source"], PractitionerProjection::class.java)
        }
        val items = projections.take(pageRequest.limit).map { it.toSearchResult() }
        return PageResult(items, pageRequest.limit, pageRequest.offset, projections.size > pageRequest.limit)
    }
}

