package com.carefinder.practitioner.api.integration.support

import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.common.serialization.StringDeserializer
import org.eclipse.microprofile.config.ConfigProvider
import java.time.Duration
import java.util.Properties
import java.util.UUID

class KafkaEventObserver : AutoCloseable {
    private val consumer: KafkaConsumer<String, String> = KafkaConsumer(consumerProperties())

    fun subscribe(topic: String) {
        consumer.subscribe(listOf(topic))
    }

    fun pollForAggregate(aggregateId: String): ObservedKafkaEvent? {
        val records = consumer.poll(Duration.ofMillis(250))
        return records
            .asSequence()
            .filter { it.key() == aggregateId || it.value().contains("\"aggregateId\":\"$aggregateId\"") }
            .map {
                ObservedKafkaEvent(
                    topic = it.topic(),
                    partition = it.partition(),
                    offset = it.offset(),
                    key = it.key(),
                    value = it.value()
                )
            }
            .firstOrNull()
    }

    override fun close() {
        consumer.close()
    }

    private fun consumerProperties(): Properties =
        Properties().apply {
            put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                ConfigProvider.getConfig().getValue("carefinder.test.kafka.bootstrap-servers", String::class.java)
            )
            put(ConsumerConfig.GROUP_ID_CONFIG, "practitioner-api-it-${UUID.randomUUID()}")
            put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer::class.java.name)
            put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer::class.java.name)
            put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest")
            put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false")
        }
}

data class ObservedKafkaEvent(
    val topic: String,
    val partition: Int,
    val offset: Long,
    val key: String?,
    val value: String
)
