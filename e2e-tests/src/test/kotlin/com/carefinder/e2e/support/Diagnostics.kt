package com.carefinder.e2e.support

data class Diagnostics(
    val service: String,
    val endpoint: String,
    val practitionerId: String? = null,
    val lastHttpResponse: String? = null,
    val lastProjectionResponse: String? = null,
    val lastSearchResponse: String? = null,
    val startupSequence: List<String> = emptyList()
) {
    fun render(): String =
        listOf(
            "service=$service",
            "endpoint=$endpoint",
            "practitionerId=$practitionerId",
            "lastHttpResponse=$lastHttpResponse",
            "lastProjectionResponse=$lastProjectionResponse",
            "lastSearchResponse=$lastSearchResponse",
            "startupSequence=${startupSequence.joinToString(" -> ")}"
        ).joinToString(separator = "\n")
}
