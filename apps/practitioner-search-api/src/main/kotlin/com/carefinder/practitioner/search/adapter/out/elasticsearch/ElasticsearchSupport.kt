package com.carefinder.practitioner.search.adapter.out.elasticsearch

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.config.inject.ConfigProperty
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

@ApplicationScoped
class ElasticsearchSupport(
    @ConfigProperty(name = "carefinder.elasticsearch.url", defaultValue = "http://localhost:9200")
    private val elasticsearchUrl: String,
    private val objectMapper: ObjectMapper
) {
    private val client = HttpClient.newHttpClient()

    fun <T> get(index: String, id: String, type: Class<T>): T? {
        val response = send("GET", "/$index/_doc/$id")
        if (response.statusCode() == 404) return null
        require(response.statusCode() in 200..299) { "Elasticsearch get failed: ${response.body()}" }
        val body: Map<*, *> = objectMapper.readValue(response.body(), Map::class.java)
        val source = body["_source"] ?: return null
        return objectMapper.convertValue(source, type)
    }

    fun search(body: String): String {
        val response = send("GET", "/practitioners/_search", body)
        require(response.statusCode() in 200..299) { "Elasticsearch search failed: ${response.body()}" }
        return response.body()
    }

    fun send(method: String, path: String, body: String? = null): HttpResponse<String> {
        val builder = HttpRequest.newBuilder(URI.create(elasticsearchUrl.trimEnd('/') + path))
            .header("Content-Type", "application/json")
        val request = when (body) {
            null -> builder.method(method, HttpRequest.BodyPublishers.noBody()).build()
            else -> builder.method(method, HttpRequest.BodyPublishers.ofString(body)).build()
        }
        return client.send(request, HttpResponse.BodyHandlers.ofString())
    }
}
