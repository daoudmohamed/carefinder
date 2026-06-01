package com.carefinder.practitioner.search.integration.support

import com.carefinder.practitioner.search.domain.model.PractitionerProjection
import com.fasterxml.jackson.databind.ObjectMapper
import org.eclipse.microprofile.config.ConfigProvider
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

class ElasticsearchFixtures(private val objectMapper: ObjectMapper) {
    private val client = HttpClient.newHttpClient()
    private val baseUrl = ConfigProvider.getConfig()
        .getValue("carefinder.test.elasticsearch.url", String::class.java)
        .trimEnd('/')

    fun index(projection: PractitionerProjection) {
        val request = HttpRequest.newBuilder(URI.create("$baseUrl/practitioners/_doc/${projection.practitionerId}"))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(projection)))
            .build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        require(response.statusCode() in 200..299) { "Elasticsearch fixture index failed: ${response.body()}" }
    }

    fun refresh() {
        val request = HttpRequest.newBuilder(URI.create("$baseUrl/practitioners/_refresh"))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        require(response.statusCode() in 200..299) { "Elasticsearch refresh failed: ${response.body()}" }
    }

    fun clear() {
        val request = HttpRequest.newBuilder(URI.create("$baseUrl/practitioners/_delete_by_query?refresh=true"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString("""{"query":{"match_all":{}}}"""))
            .build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        require(response.statusCode() in 200..299) { "Elasticsearch fixture cleanup failed: ${response.body()}" }
    }

    fun indexAndRefresh(vararg projections: PractitionerProjection) {
        clear()
        projections.forEach { index(it) }
        refresh()
    }
}
