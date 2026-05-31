package com.carefinder.practitioner.search.adapter.`in`.rest.admin

import com.carefinder.practitioner.search.application.port.`in`.GetPractitionerProjectionUseCase
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/admin/projections/practitioners")
@Produces(MediaType.APPLICATION_JSON)
class ProjectionAdminResource(
    private val getPractitionerProjectionUseCase: GetPractitionerProjectionUseCase
) {
    @GET
    @Path("/{id}")
    fun getById(@PathParam("id") id: UUID): Response {
        val projection = getPractitionerProjectionUseCase.getById(id) ?: return Response.status(Response.Status.NOT_FOUND).build()
        return Response.ok(ProjectionResponse.from(projection)).build()
    }
}

