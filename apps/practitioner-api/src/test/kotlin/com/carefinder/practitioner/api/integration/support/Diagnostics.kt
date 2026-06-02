package com.carefinder.practitioner.api.integration.support

data class Diagnostics(
    val service: String,
    val endpoint: String? = null,
    val practitionerId: String? = null,
    val eventId: String? = null,
    val aggregateVersion: Long? = null,
    val lastHttpResponse: String? = null,
    val infrastructureState: String? = null
) {
    fun render(): String =
        listOf(
            "service=$service",
            "endpoint=$endpoint",
            "practitionerId=$practitionerId",
            "eventId=$eventId",
            "aggregateVersion=$aggregateVersion",
            "lastHttpResponse=$lastHttpResponse",
            "infrastructureState=$infrastructureState"
        ).joinToString(separator = "\n")
}
