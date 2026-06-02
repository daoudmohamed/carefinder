package com.carefinder.practitioner.api.integration

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.kafka.KafkaContainer
import org.testcontainers.utility.DockerImageName

class PractitionerApiTestResource : QuarkusTestResourceLifecycleManager {
    private lateinit var postgres: PostgreSQLContainer<Nothing>
    private lateinit var kafka: KafkaContainer

    override fun start(): MutableMap<String, String> {
        postgres = PostgreSQLContainer<Nothing>(DockerImageName.parse("postgres:16-alpine")).apply {
            withDatabaseName("carefinder")
            withUsername("carefinder")
            withPassword("carefinder")
            start()
        }
        kafka = KafkaContainer(DockerImageName.parse("apache/kafka-native:3.8.0")).apply {
            start()
        }

        return mutableMapOf(
            "quarkus.datasource.jdbc.url" to postgres.jdbcUrl,
            "quarkus.datasource.username" to postgres.username,
            "quarkus.datasource.password" to postgres.password,
            "mp.messaging.outgoing.practitioner-created-out.bootstrap.servers" to kafka.bootstrapServers,
            "carefinder.test.kafka.bootstrap-servers" to kafka.bootstrapServers
        )
    }

    override fun stop() {
        if (::kafka.isInitialized) kafka.stop()
        if (::postgres.isInitialized) postgres.stop()
    }
}
