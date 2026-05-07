package com.leaoettel.ktorlibraryservice.auth

import at.favre.lib.crypto.bcrypt.BCrypt
import com.leaoettel.ktorlibraryservice.customers.CustomerRepository

class AuthService(
    private val customerRepository: CustomerRepository,
    private val jwtService: JWTService,
) {
    suspend fun login(request: LoginRequest): AuthResult {
        // Normalize email for login (lowercase & trim)
        val normalizedEmail = request.email.lowercase().trim()
        val customer = customerRepository.findCustomerByEmail(normalizedEmail) ?: return AuthResult.Error.InvalidCredentials

        // Verify password (plain-text against BCrypt hash from DB)
        val result = BCrypt.verifyer().verify(request.password.toCharArray(), customer.password)

        return if (result.verified) {
            val token = jwtService.generateToken(customer.email)
            AuthResult.Success(token)
        } else {
            AuthResult.Error.InvalidCredentials
        }
    }
}
