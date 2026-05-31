package com.carefinder.practitioner.api.adapter.`in`.rest.admin

import com.carefinder.practitioner.api.application.service.DuplicatePractitionerException
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider

@Provider
class ApiExceptionMapper : ExceptionMapper<RuntimeException> {
    override fun toResponse(exception: RuntimeException): Response {
        val status = when (exception) {
            is DuplicatePractitionerException -> Response.Status.CONFLICT
            is IllegalArgumentException -> Response.Status.BAD_REQUEST
            else -> Response.Status.INTERNAL_SERVER_ERROR
        }
        val code = when (status) {
            Response.Status.CONFLICT -> "PRACTITIONER_CONFLICT"
            Response.Status.BAD_REQUEST -> "INVALID_PRACTITIONER"
            else -> "INTERNAL_ERROR"
        }
        return Response.status(status)
            .entity(ErrorResponse(code, exception.message ?: status.reasonPhrase))
            .build()
    }
}

