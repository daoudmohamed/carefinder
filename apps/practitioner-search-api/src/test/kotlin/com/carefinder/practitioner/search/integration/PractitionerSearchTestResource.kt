package com.carefinder.practitioner.search.integration

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager
import org.testcontainers.elasticsearch.ElasticsearchContainer
import org.testcontainers.utility.DockerImageName
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

class PractitionerSearchTestResource : QuarkusTestResourceLifecycleManager {
    private lateinit var elasticsearch: ElasticsearchContainer

    override fun start(): MutableMap<String, String> {
        elasticsearch = ElasticsearchContainer(
            DockerImageName.parse("docker.elastic.co/elasticsearch/elasticsearch:8.15.3")
        ).apply {
            withEnv("xpack.security.enabled", "false")
            withEnv("ES_JAVA_OPTS", "-Xms512m -Xmx512m")
            withStartupTimeout(Duration.ofMinutes(5))
            start()
        }

        createPractitionersIndex()
        val elasticsearchUrl = "http://${elasticsearch.httpHostAddress}"
        return mutableMapOf(
            "carefinder.elasticsearch.url" to elasticsearchUrl,
            "carefinder.test.elasticsearch.url" to elasticsearchUrl
        )
    }

    override fun stop() {
        if (::elasticsearch.isInitialized) elasticsearch.stop()
    }

    private fun createPractitionersIndex() {
        val request = HttpRequest.newBuilder(URI.create("http://${elasticsearch.httpHostAddress}/practitioners"))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(PRACTITIONERS_INDEX_MAPPING))
            .build()
        val response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
        require(response.statusCode() in setOf(200, 201, 400)) {
            "Could not create Elasticsearch practitioners index: ${response.body()}"
        }
    }

    private companion object {
        private val PRACTITIONERS_INDEX_MAPPING = """
            {
              "mappings": {
                "properties": {
                  "practitionerId": { "type": "keyword" },
                  "displayName": { "type": "keyword", "normalizer": "lowercase" },
                  "specialty": { "type": "keyword", "normalizer": "lowercase" },
                  "city": { "type": "keyword", "normalizer": "lowercase" },
                  "teleconsultationEnabled": { "type": "boolean" },
                  "aggregateVersion": { "type": "long" },
                  "lastEventId": { "type": "keyword" },
                  "projectedAt": { "type": "date" }
                }
              },
              "settings": {
                "analysis": {
                  "normalizer": {
                    "lowercase": {
                      "type": "custom",
                      "filter": ["lowercase"]
                    }
                  }
                }
              }
            }
        """.trimIndent()
    }
}
