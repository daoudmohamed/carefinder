package com.carefinder.practitioner.search.adapter.`in`.rest

import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider

@Provider
class SearchExceptionMapper : ExceptionMapper<RuntimeException> {
    override fun toResponse(exception: RuntimeException): Response {
        val status = if (exception is IllegalArgumentException) Response.Status.BAD_REQUEST else Response.Status.INTERNAL_SERVER_ERROR
        val code = if (status == Response.Status.BAD_REQUEST) "INVALID_SEARCH" else "INTERNAL_ERROR"
        return Response.status(status)
            .entity(ErrorResponse(code, exception.message ?: status.reasonPhrase))
            .build()
    }
}

