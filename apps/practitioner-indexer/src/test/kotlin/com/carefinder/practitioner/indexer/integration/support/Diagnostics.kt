package com.carefinder.practitioner.indexer.integration.support

data class Diagnostics(
    val service: String = "practitioner-indexer",
    val kafkaTopic: String? = null,
    val elasticsearchIndex: String? = null,
    val expectedDocument: String? = null,
    val eventId: String? = null,
    val aggregateVersion: Long? = null,
    val lastElasticsearchState: String? = null
) {
    fun render(): String =
        listOf(
            "service=$service",
            "kafkaTopic=$kafkaTopic",
            "elasticsearchIndex=$elasticsearchIndex",
            "expectedDocument=$expectedDocument",
            "eventId=$eventId",
            "aggregateVersion=$aggregateVersion",
            "lastElasticsearchState=$lastElasticsearchState"
        ).joinToString(separator = "\n")
}
