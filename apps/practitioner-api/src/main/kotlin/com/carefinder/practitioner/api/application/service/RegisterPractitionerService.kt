package com.carefinder.practitioner.api.application.service

import com.carefinder.practitioner.api.application.port.`in`.RegisterPractitionerCommand
import com.carefinder.practitioner.api.application.port.`in`.RegisterPractitionerResult
import com.carefinder.practitioner.api.application.port.`in`.RegisterPractitionerUseCase
import com.carefinder.practitioner.api.application.port.out.PractitionerEventPublisher
import com.carefinder.practitioner.api.application.port.out.PractitionerRepository
import com.carefinder.practitioner.api.domain.model.EventEnvelope
import com.carefinder.practitioner.api.domain.model.Practitioner
import com.carefinder.practitioner.api.domain.model.PractitionerCreatedPayload
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Instant
import java.util.UUID

class DuplicatePractitionerException(message: String) : RuntimeException(message)

@ApplicationScoped
class RegisterPractitionerService(
    private val practitionerRepository: PractitionerRepository,
    private val eventPublisher: PractitionerEventPublisher
) : RegisterPractitionerUseCase {
    @Transactional
    override fun register(command: RegisterPractitionerCommand): RegisterPractitionerResult {
        if (practitionerRepository.existsByPractitionerId(command.practitionerId)) {
            throw DuplicatePractitionerException("Practitioner identifier already registered")
        }
        if (practitionerRepository.existsByNpi(command.npi)) {
            throw DuplicatePractitionerException("Practitioner NPI already registered")
        }

        val practitioner = Practitioner.register(
            practitionerId = command.practitionerId,
            npi = command.npi,
            firstName = command.firstName,
            lastName = command.lastName,
            specialty = command.specialty,
            city = command.city,
            teleconsultationEnabled = command.teleconsultationEnabled
        )
        val saved = practitionerRepository.save(practitioner)
        val event = EventEnvelope(
            eventId = UUID.randomUUID(),
            eventType = "PractitionerCreated",
            aggregateId = saved.practitionerId,
            aggregateVersion = saved.aggregateVersion,
            occurredAt = Instant.now(),
            schemaVersion = 1,
            payload = PractitionerCreatedPayload.from(saved)
        )
        eventPublisher.publishPractitionerCreated(event)
        return RegisterPractitionerResult(saved.practitionerId, saved.npi, persisted = true, eventAccepted = true)
    }
}

