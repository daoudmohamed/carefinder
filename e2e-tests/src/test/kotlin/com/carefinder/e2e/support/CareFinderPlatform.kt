package com.carefinder.e2e.support

import org.assertj.core.api.Assertions.assertThat
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.elasticsearch.ElasticsearchContainer
import org.testcontainers.kafka.KafkaContainer
import org.testcontainers.utility.DockerImageName
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Path
import java.time.Duration
import java.util.concurrent.TimeUnit

class CareFinderPlatform private constructor(
    private val postgres: PostgreSQLContainer<Nothing>,
    private val kafka: KafkaContainer,
    private val elasticsearch: ElasticsearchContainer,
    private val services: List<RunningService>,
    val startupSequence: List<String>
) : AutoCloseable {
    val practitionerApiBaseUrl: String = "http://localhost:$PRACTITIONER_API_PORT"
    val indexerBaseUrl: String = "http://localhost:$PRACTITIONER_INDEXER_PORT"
    val searchApiBaseUrl: String = "http://localhost:$PRACTITIONER_SEARCH_API_PORT"

    override fun close() {
        services.asReversed().forEach { it.stop() }
        elasticsearch.stop()
        kafka.stop()
        postgres.stop()
    }

    fun diagnostics(
        service: String,
        endpoint: String,
        practitionerId: String? = null,
        lastHttpResponse: String? = null,
        lastProjectionResponse: String? = null,
        lastSearchResponse: String? = null
    ): Diagnostics =
        Diagnostics(service, endpoint, practitionerId, lastHttpResponse, lastProjectionResponse, lastSearchResponse, startupSequence)

    companion object {
        private const val PRACTITIONER_API_PORT = 18080
        private const val PRACTITIONER_INDEXER_PORT = 18081
        private const val PRACTITIONER_SEARCH_API_PORT = 18082
        private val repositoryRoot: Path = Path.of("").toAbsolutePath().let {
            if (it.fileName.toString() == "e2e-tests") it.parent else it
        }
        private val httpClient: HttpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .build()

        fun start(): CareFinderPlatform {
            val startup = mutableListOf<String>()

            val postgres = PostgreSQLContainer<Nothing>(DockerImageName.parse("postgres:16-alpine")).apply {
                withDatabaseName("carefinder")
                withUsername("carefinder")
                withPassword("carefinder")
                start()
            }
            startup += "PostgreSQL"

            val kafka = KafkaContainer(DockerImageName.parse("apache/kafka-native:3.8.0")).apply {
                start()
            }
            startup += "Kafka"

            val elasticsearch = ElasticsearchContainer(
                DockerImageName.parse("docker.elastic.co/elasticsearch/elasticsearch:8.15.3")
            ).apply {
                withEnv("xpack.security.enabled", "false")
                withEnv("ES_JAVA_OPTS", "-Xms512m -Xmx512m")
                withStartupTimeout(Duration.ofMinutes(5))
                start()
            }
            startup += "Elasticsearch"

            val elasticsearchUrl = "http://${elasticsearch.httpHostAddress}"
            createIndex(elasticsearchUrl, "practitioners", PRACTITIONERS_INDEX_MAPPING)
            createIndex(elasticsearchUrl, "processed-practitioner-events", PROCESSED_EVENTS_INDEX_MAPPING)

            val api = startService(
                name = "practitioner-api",
                jar = repositoryRoot.resolve("apps/practitioner-api/build/quarkus-app/quarkus-run.jar"),
                port = PRACTITIONER_API_PORT,
                properties = mapOf(
                    "quarkus.http.port" to PRACTITIONER_API_PORT.toString(),
                    "quarkus.datasource.jdbc.url" to postgres.jdbcUrl,
                    "quarkus.datasource.username" to postgres.username,
                    "quarkus.datasource.password" to postgres.password,
                    "mp.messaging.outgoing.practitioner-created-out.bootstrap.servers" to kafka.bootstrapServers
                )
            )
            startup += "practitioner-api"

            val indexer = startService(
                name = "practitioner-indexer",
                jar = repositoryRoot.resolve("apps/practitioner-indexer/build/quarkus-app/quarkus-run.jar"),
                port = PRACTITIONER_INDEXER_PORT,
                properties = mapOf(
                    "quarkus.http.port" to PRACTITIONER_INDEXER_PORT.toString(),
                    "carefinder.elasticsearch.url" to elasticsearchUrl,
                    "mp.messaging.incoming.practitioner-created-in.bootstrap.servers" to kafka.bootstrapServers,
                    "mp.messaging.incoming.practitioner-created-in.auto.offset.reset" to "earliest"
                )
            )
            startup += "practitioner-indexer"

            val searchApi = startService(
                name = "practitioner-search-api",
                jar = repositoryRoot.resolve("apps/practitioner-search-api/build/quarkus-app/quarkus-run.jar"),
                port = PRACTITIONER_SEARCH_API_PORT,
                properties = mapOf(
                    "quarkus.http.port" to PRACTITIONER_SEARCH_API_PORT.toString(),
                    "carefinder.elasticsearch.url" to elasticsearchUrl
                )
            )
            startup += "practitioner-search-api"

            return CareFinderPlatform(postgres, kafka, elasticsearch, listOf(api, indexer, searchApi), startup)
        }

        private fun startService(name: String, jar: Path, port: Int, properties: Map<String, String>): RunningService {
            require(jar.toFile().exists()) { "Missing packaged service jar for $name at $jar" }
            val command = buildList {
                add("java")
                properties.forEach { (key, value) -> add("-D$key=$value") }
                add("-jar")
                add(jar.toString())
            }
            val process = ProcessBuilder(command)
                .redirectErrorStream(true)
                .start()
            val service = RunningService(name, process)
            waitForReadiness(name, "http://localhost:$port/q/health/ready", service)
            return service
        }

        private fun waitForReadiness(name: String, url: String, service: RunningService) {
            AwaitilitySupport.untilAsserted {
                assertThat(service.isAlive())
                    .withFailMessage("Service $name exited before readiness. Logs:\n${service.logs()}")
                    .isTrue()
                val status = runCatching {
                    val request = HttpRequest.newBuilder(URI.create(url)).GET().build()
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString()).statusCode()
                }.getOrDefault(0)
                assertThat(status)
                    .withFailMessage("Service $name not ready at $url. Last status=$status\nLogs:\n${service.logs()}")
                    .isEqualTo(200)
            }
        }

        private fun createIndex(baseUrl: String, index: String, mapping: String) {
            val request = HttpRequest.newBuilder(URI.create("$baseUrl/$index"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(mapping))
                .build()
            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
            require(response.statusCode() in setOf(200, 201, 400)) {
                "Could not create Elasticsearch index $index: ${response.body()}"
            }
        }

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

        private val PROCESSED_EVENTS_INDEX_MAPPING = """
            {
              "mappings": {
                "properties": {
                  "eventId": { "type": "keyword" },
                  "aggregateId": { "type": "keyword" },
                  "aggregateVersion": { "type": "long" },
                  "eventType": { "type": "keyword" },
                  "processedAt": { "type": "date" }
                }
              }
            }
        """.trimIndent()
    }
}

class RunningService(private val name: String, private val process: Process) {
    private val output = mutableListOf<String>()

    init {
        Thread {
            BufferedReader(InputStreamReader(process.inputStream)).useLines { lines ->
                lines.forEach { line ->
                    synchronized(output) {
                        output += "[$name] $line"
                        if (output.size > 300) output.removeAt(0)
                    }
                }
            }
        }.apply {
            isDaemon = true
            start()
        }
    }

    fun isAlive(): Boolean = process.isAlive

    fun logs(): String = synchronized(output) { output.takeLast(80).joinToString("\n") }

    fun stop() {
        if (!process.isAlive) return
        process.destroy()
        if (!process.waitFor(10, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            process.waitFor(10, TimeUnit.SECONDS)
        }
    }
}
