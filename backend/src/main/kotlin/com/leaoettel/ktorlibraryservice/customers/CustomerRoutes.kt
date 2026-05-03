package com.leaoettel.ktorlibraryservice.customers

import com.leaoettel.ktorlibraryservice.plugins.ErrorResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.customerRoutes(customerService: CustomerService) {
    authenticate("auth-jwt") {
        route("api/customers") {
            post {
                val request = call.receive<CreateCustomerRequest>()
                when (val result = customerService.createCustomer(request)) {
                    is CustomerResult.Success -> call.respond(HttpStatusCode.Created, result.customer)
                    is CustomerResult.AlreadyExists -> call.respond(HttpStatusCode.Conflict, ErrorResponse("EMAIL_ALREADY_IN_USE", "Email already in use"))
                    else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
                }
            }

            /** List customers with filters (email, name) and pagination */
            get {
                val page = call.parameters["page"]?.toIntOrNull()
                val size = call.parameters["size"]?.toIntOrNull()
                val email = call.parameters["email"]
                val name = call.parameters["name"]

                when (val result = customerService.getAllCustomers(page, size, email, name)) {
                    is CustomerResult.ListSuccess -> call.respond(result.customers)
                    is CustomerResult.InvalidParameters -> call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_PARAMETERS", result.message))
                    else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
                }
            }

            get("/{id}") {
                val requestId =
                    call.parameters["id"]?.toIntOrNull() ?: run {
                        call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_ID", "ID must be a number"))
                        return@get
                    }

                when (val result = customerService.getCustomerById(requestId)) {
                    is CustomerResult.Success -> call.respond(result.customer)
                    is CustomerResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse("CUSTOMER_NOT_FOUND", "Customer not found"))
                    is CustomerResult.InvalidCredentials -> call.respond(HttpStatusCode.Unauthorized, ErrorResponse("UNAUTHORIZED", "Unauthorized"))
                    else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
                }
            }

            put("/{id}") {
                val requestId =
                    call.parameters["id"]?.toIntOrNull() ?: run {
                        call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_ID", "ID must be a number"))
                        return@put
                    }

                val request = call.receive<UpdateCustomerRequest>()
                when (val result = customerService.updateCustomer(requestId, request)) {
                    is CustomerResult.Success -> call.respond(result.customer)
                    is CustomerResult.AlreadyExists -> call.respond(HttpStatusCode.Conflict, ErrorResponse("EMAIL_ALREADY_IN_USE", "Email already in use"))
                    is CustomerResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse("CUSTOMER_NOT_FOUND", "Customer not found"))
                    is CustomerResult.InvalidCredentials -> call.respond(HttpStatusCode.Unauthorized, ErrorResponse("UNAUTHORIZED", "Unauthorized"))
                    else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
                }
            }

            delete("/{id}") {
                val requestId =
                    call.parameters["id"]?.toIntOrNull() ?: run {
                        call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_ID", "ID must be a number"))
                        return@delete
                    }

                when (customerService.deleteCustomerByID(requestId)) {
                    is CustomerResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is CustomerResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse("CUSTOMER_NOT_FOUND", "Customer not found"))
                    else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
                }
            }
        }
    }
}
