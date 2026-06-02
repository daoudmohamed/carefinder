package com.carefinder.practitioner.search.integration.support

data class Diagnostics(
    val service: String = "practitioner-search-api",
    val endpoint: String? = null,
    val queryParameters: Map<String, String?> = emptyMap(),
    val fixtureId: String? = null,
    val lastHttpResponse: String? = null,
    val lastElasticsearchState: String? = null
) {
    fun render(): String =
        listOf(
            "service=$service",
            "endpoint=$endpoint",
            "queryParameters=$queryParameters",
            "fixtureId=$fixtureId",
            "lastHttpResponse=$lastHttpResponse",
            "lastElasticsearchState=$lastElasticsearchState"
        ).joinToString(separator = "\n")
}
