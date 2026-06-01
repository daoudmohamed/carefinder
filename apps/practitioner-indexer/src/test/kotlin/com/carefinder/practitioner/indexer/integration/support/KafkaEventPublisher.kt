package com.carefinder.practitioner.indexer.integration.support

import com.carefinder.practitioner.indexer.domain.model.EventEnvelope
import com.carefinder.practitioner.indexer.domain.model.PractitionerCreatedPayload
import com.fasterxml.jackson.databind.ObjectMapper
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.serialization.StringSerializer
import org.eclipse.microprofile.config.ConfigProvider
import java.util.Properties

class KafkaEventPublisher(private val objectMapper: ObjectMapper) : AutoCloseable {
    private val producer = KafkaProducer<String, String>(producerProperties())

    fun publish(topic: String, event: EventEnvelope<PractitionerCreatedPayload>) {
        producer.send(
            ProducerRecord(topic, event.aggregateId.toString(), objectMapper.writeValueAsString(event))
        ).get()
        producer.flush()
    }

    fun publishRaw(topic: String, key: String, payload: String) {
        producer.send(ProducerRecord(topic, key, payload)).get()
        producer.flush()
    }

    override fun close() {
        producer.close()
    }

    private fun producerProperties(): Properties =
        Properties().apply {
            put(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                ConfigProvider.getConfig().getValue("carefinder.test.kafka.bootstrap-servers", String::class.java)
            )
            put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer::class.java.name)
            put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer::class.java.name)
        }
}
