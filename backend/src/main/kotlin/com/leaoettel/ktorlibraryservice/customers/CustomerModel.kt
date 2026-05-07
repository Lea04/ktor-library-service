package com.leaoettel.ktorlibraryservice.customers

import com.leaoettel.ktorlibraryservice.shared.APIErrorResponse
import io.ktor.http.HttpStatusCode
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
sealed class CustomerReadResult {
    data class Success(val customer: CustomerResponse) : CustomerReadResult()
    data class ListSuccess(val customers: List<CustomerResponse>) : CustomerReadResult()

    sealed class Error : CustomerReadResult(), APIErrorResponse {
        object NotFound : Error() {
            override val code = "CUSTOMER_NOT_FOUND"
            override val message = "Customer not found"
            override val statusCode = HttpStatusCode.NotFound
        }

        data class InvalidParameters(override val message: String) : Error() {
            override val code = "INVALID_PARAMETERS"
            override val statusCode = HttpStatusCode.BadRequest
        }
    }
}

sealed class CustomerWriteResult {
    data class Success(val customer: CustomerResponse) : CustomerWriteResult()
    object Deleted : CustomerWriteResult()

    sealed class Error : CustomerWriteResult(), APIErrorResponse {
        object NotFound : Error() {
            override val code = "CUSTOMER_NOT_FOUND"
            override val message = "Customer not found"
            override val statusCode = HttpStatusCode.NotFound
        }

        object AlreadyExists : Error() {
            override val code = "EMAIL_ALREADY_IN_USE"
            override val message = "Email already in use"
            override val statusCode = HttpStatusCode.Conflict
        }

        data class InvalidParameters(override val message: String) : Error() {
            override val code = "INVALID_PARAMETERS"
            override val statusCode = HttpStatusCode.BadRequest
        }
    }
}
