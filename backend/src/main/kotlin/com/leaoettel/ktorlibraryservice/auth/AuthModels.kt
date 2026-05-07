package com.leaoettel.ktorlibraryservice.auth

import com.leaoettel.ktorlibraryservice.shared.APIErrorResponse
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.Serializable

// --- Requests ---
@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

// --- Responses ---
@Serializable
data class LoginResponse(
    val token: String,
)


// Generic error response to not expose too much information
sealed class AuthResult {
    data class Success(val token: String) : AuthResult()

    sealed class Error : AuthResult(), APIErrorResponse {
        object InvalidCredentials : Error() {
            override val code = "INVALID_CREDENTIALS"
            override val message = "Invalid credentials"
            override val statusCode = HttpStatusCode.Unauthorized
        }
    }
}
