package com.leaoettel.ktorlibraryservice.plugins

import com.leaoettel.ktorlibraryservice.shared.ErrorResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.requestvalidation.RequestValidationException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<RequestValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("VALIDATION_ERROR", cause.reasons.joinToString()))
        }
        exception<Throwable> { call, cause ->
            // In a real app, you would log here (e.g., SLF4J)
            // println("Unexpected error: ${cause.localizedMessage}")
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse("INTERNAL_SERVER_ERROR", "An internal server error occurred.")
            )
        }
    }
}
