package com.leaoettel.ktorlibraryservice.auth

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

// --- Results ---
sealed class ValidationResult {
    object Valid : ValidationResult()

    data class Invalid(val reason: String) : ValidationResult()
}

// Generic error response to not expose too much information
sealed class AuthResult {
    data class Success(val token: String) : AuthResult()

    object InvalidCredentials : AuthResult()
}
