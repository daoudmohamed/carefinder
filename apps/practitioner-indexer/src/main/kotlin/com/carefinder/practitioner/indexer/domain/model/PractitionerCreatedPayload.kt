package com.carefinder.practitioner.indexer.domain.model

import java.util.UUID

data class PractitionerCreatedPayload(
    val practitionerId: UUID,
    val firstName: String,
    val lastName: String,
    val specialty: String,
    val city: String,
    val teleconsultationEnabled: Boolean
)

