package com.leaoettel.ktorlibraryservice.customers

import kotlinx.serialization.Serializable

// --- Requests ---
@Serializable
data class CreateCustomerRequest(
    val name: String,
    val email: String,
    val password: String,
)

@Serializable
data class UpdateCustomerRequest(
    val name: String? = null,
    val email: String?,
    val password: String? = null,
)

// --- Responses ---
@Serializable
data class CustomerResponse(
    val id: Int,
    val name: String,
    val email: String,
)

// --- Results ---
sealed class CustomerResult {
    data class Success(val customer: CustomerResponse) : CustomerResult()

    data class ListSuccess(val customers: List<CustomerResponse>) : CustomerResult()

    object Deleted : CustomerResult()

    object NotFound : CustomerResult()

    object InvalidCredentials : CustomerResult()

    object AlreadyExists : CustomerResult()

    data class InvalidParameters(val message: String) : CustomerResult()
}
