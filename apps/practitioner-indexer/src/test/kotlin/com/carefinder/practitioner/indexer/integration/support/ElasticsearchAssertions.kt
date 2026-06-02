package com.carefinder.practitioner.indexer.integration.support

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.eclipse.microprofile.config.ConfigProvider
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

class ElasticsearchAssertions(private val objectMapper: ObjectMapper) {
    private val client = HttpClient.newHttpClient()
    private val baseUrl = ConfigProvider.getConfig()
        .getValue("carefinder.test.elasticsearch.url", String::class.java)
        .trimEnd('/')

    fun practitionerProjection(practitionerId: String): JsonNode? =
        documentSource("practitioners", practitionerId)

    fun processedEvent(eventId: String): JsonNode? =
        documentSource("processed-practitioner-events", eventId)

    fun refresh() {
        val response = send("POST", "/practitioners,processed-practitioner-events/_refresh")
        require(response.statusCode() in 200..299) { "Elasticsearch refresh failed: ${response.body()}" }
    }

    private fun documentSource(index: String, id: String): JsonNode? {
        val response = send("GET", "/$index/_doc/$id")
        if (response.statusCode() == 404) return null
        require(response.statusCode() in 200..299) { "Elasticsearch get failed: ${response.body()}" }
        return objectMapper.readTree(response.body())["_source"]
    }

    private fun send(method: String, path: String): HttpResponse<String> {
        val request = HttpRequest.newBuilder(URI.create(baseUrl + path))
            .header("Content-Type", "application/json")
            .method(method, HttpRequest.BodyPublishers.noBody())
            .build()
        return client.send(request, HttpResponse.BodyHandlers.ofString())
    }
}
