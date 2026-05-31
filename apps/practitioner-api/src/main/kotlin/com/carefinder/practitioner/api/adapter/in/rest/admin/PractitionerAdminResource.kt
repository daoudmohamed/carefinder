package com.carefinder.practitioner.api.adapter.`in`.rest.admin

import com.carefinder.practitioner.api.application.port.`in`.GetPractitionerUseCase
import com.carefinder.practitioner.api.application.port.`in`.RegisterPractitionerUseCase
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.net.URI
import java.util.UUID

@Path("/admin/practitioners")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
class PractitionerAdminResource(
    private val registerPractitionerUseCase: RegisterPractitionerUseCase,
    private val getPractitionerUseCase: GetPractitionerUseCase
) {
    @POST
    fun register(request: RegisterPractitionerRequest): Response {
        val result = registerPractitionerUseCase.register(request.toCommand())
        return Response.created(URI.create("/admin/practitioners/${result.practitionerId}"))
            .entity(PractitionerRegistrationResponse.from(result))
            .build()
    }

    @GET
    @Path("/{id}")
    fun getById(@PathParam("id") id: UUID): Response {
        val practitioner = getPractitionerUseCase.getById(id) ?: return Response.status(Response.Status.NOT_FOUND).build()
        return Response.ok(PractitionerResponse.from(practitioner)).build()
    }
}

