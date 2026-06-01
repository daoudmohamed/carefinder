package com.carefinder.practitioner.indexer.integration

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager
import org.testcontainers.elasticsearch.ElasticsearchContainer
import org.testcontainers.kafka.KafkaContainer
import org.testcontainers.utility.DockerImageName
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

class PractitionerIndexerTestResource : QuarkusTestResourceLifecycleManager {
    private lateinit var kafka: KafkaContainer
    private lateinit var elasticsearch: ElasticsearchContainer

    override fun start(): MutableMap<String, String> {
        kafka = KafkaContainer(DockerImageName.parse("apache/kafka-native:3.8.0")).apply {
            start()
        }
        elasticsearch = ElasticsearchContainer(
            DockerImageName.parse("docker.elastic.co/elasticsearch/elasticsearch:8.15.3")
        ).apply {
            withEnv("xpack.security.enabled", "false")
            withEnv("ES_JAVA_OPTS", "-Xms512m -Xmx512m")
            withStartupTimeout(Duration.ofMinutes(5))
            start()
        }

        createIndex("practitioners", "elasticsearch/practitioners-index.json")
        createIndex("processed-practitioner-events", "elasticsearch/processed-practitioner-events-index.json")

        val elasticsearchUrl = "http://${elasticsearch.httpHostAddress}"

        return mutableMapOf(
            "mp.messaging.incoming.practitioner-created-in.bootstrap.servers" to kafka.bootstrapServers,
            "mp.messaging.incoming.practitioner-created-in.failure-strategy" to "ignore",
            "carefinder.test.kafka.bootstrap-servers" to kafka.bootstrapServers,
            "carefinder.elasticsearch.url" to elasticsearchUrl,
            "carefinder.test.elasticsearch.url" to elasticsearchUrl,
            "quarkus.kafka.devservices.enabled" to "false"
        )
    }

    override fun stop() {
        if (::elasticsearch.isInitialized) elasticsearch.stop()
        if (::kafka.isInitialized) kafka.stop()
    }

    private fun createIndex(index: String, resourcePath: String) {
        val mapping = Thread.currentThread().contextClassLoader
            .getResource(resourcePath)
            ?.readText()
            ?: error("Missing Elasticsearch mapping resource $resourcePath")
        val request = HttpRequest.newBuilder(URI.create("http://${elasticsearch.httpHostAddress}/$index"))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(mapping))
            .build()
        val response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
        require(response.statusCode() in setOf(200, 201, 400)) {
            "Could not create Elasticsearch index $index: ${response.body()}"
        }
    }
}
