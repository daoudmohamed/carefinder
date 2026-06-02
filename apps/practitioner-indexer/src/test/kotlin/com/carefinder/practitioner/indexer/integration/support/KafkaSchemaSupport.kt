package com.carefinder.practitioner.indexer.integration.support

import com.networknt.schema.InputFormat
import com.networknt.schema.SchemaRegistry
import com.networknt.schema.SpecificationVersion
import java.nio.file.Files
import java.nio.file.Path

object KafkaSchemaSupport {
    private const val SCHEMA_PATH = "contracts/kafka/practitioner-created-event.schema.json"

    fun practitionerCreatedEventSchema(): String =
        Files.readString(resolveFromRepositoryRoot(SCHEMA_PATH))

    fun validatePractitionerCreatedEvent(json: String): List<String> {
        val schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
            .getSchema(practitionerCreatedEventSchema(), InputFormat.JSON)

        return schema.validate(json, InputFormat.JSON).map { it.toString() }
    }

    fun assertValidPractitionerCreatedEvent(json: String) {
        val errors = validatePractitionerCreatedEvent(json)
        check(errors.isEmpty()) {
            "PractitionerCreated event does not match $SCHEMA_PATH:\n${errors.joinToString("\n")}"
        }
    }

    private fun resolveFromRepositoryRoot(relativePath: String): Path {
        var current = Path.of("").toAbsolutePath()
        while (current.parent != null) {
            val candidate = current.resolve(relativePath)
            if (Files.exists(candidate)) return candidate
            current = current.parent
        }
        error("Could not locate $relativePath from ${Path.of("").toAbsolutePath()}")
    }
}
