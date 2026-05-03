package com.leaoettel.ktorlibraryservice.auth

import com.leaoettel.ktorlibraryservice.plugins.ErrorResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.authRoutes(authService: AuthService) {
    route("api/login") {
        post {
            val request = call.receive<LoginRequest>()

            when (val result = authService.login(request)) {
                is AuthResult.Success -> {
                    call.respond(LoginResponse(result.token))
                }
                is AuthResult.InvalidCredentials -> {
                    call.respond(HttpStatusCode.Unauthorized, ErrorResponse("INVALID_CREDENTIALS", "Invalid credentials"))
                }
            }
        }
    }
}
