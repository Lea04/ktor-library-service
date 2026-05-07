package com.leaoettel.ktorlibraryservice.shared

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.respond
import kotlinx.serialization.Serializable

interface APIErrorResponse {
    val code: String
    val message: String
    val statusCode: HttpStatusCode
}

@Serializable
data class ErrorResponse(
    override val code: String,
    override val message: String,
    @kotlinx.serialization.Transient
    override val statusCode: HttpStatusCode = HttpStatusCode.InternalServerError
) : APIErrorResponse

suspend fun ApplicationCall.respondError(error: APIErrorResponse) {
    this.respond(error.statusCode, ErrorResponse(error.code, error.message))
}
