package com.leaoettel.ktorlibraryservice.customers

import com.leaoettel.ktorlibraryservice.shared.APIErrorResponse
import com.leaoettel.ktorlibraryservice.shared.ErrorResponse
import com.leaoettel.ktorlibraryservice.shared.respondError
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
                    is CustomerWriteResult.Success -> call.respond(HttpStatusCode.Created, result.customer)
                    is CustomerWriteResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is CustomerWriteResult.Error -> call.respondError(result)
                }
            }

            /** List customers with filters (email, name) and pagination */
            get {
                val page = call.parameters["page"]?.toIntOrNull()
                val size = call.parameters["size"]?.toIntOrNull()
                val email = call.parameters["email"]
                val name = call.parameters["name"]

                when (val result = customerService.getAllCustomers(page, size, email, name)) {
                    is CustomerReadResult.ListSuccess -> call.respond(result.customers)
                    is CustomerReadResult.Success -> call.respond(result.customer)
                    is CustomerReadResult.Error -> call.respondError(result)
                }
            }

            get("/{id}") {
                val requestId =
                    call.parameters["id"]?.toIntOrNull() ?: run {
                        call.respondError(ErrorResponse("INVALID_ID", "ID must be a number", HttpStatusCode.BadRequest))
                        return@get
                    }

                when (val result = customerService.getCustomerById(requestId)) {
                    is CustomerReadResult.Success -> call.respond(result.customer)
                    is CustomerReadResult.ListSuccess -> call.respond(result.customers)
                    is CustomerReadResult.Error -> call.respondError(result)
                }
            }

            put("/{id}") {
                val requestId =
                    call.parameters["id"]?.toIntOrNull() ?: run {
                        call.respondError(ErrorResponse("INVALID_ID", "ID must be a number", HttpStatusCode.BadRequest))
                        return@put
                    }

                val request = call.receive<UpdateCustomerRequest>()
                when (val result = customerService.updateCustomer(requestId, request)) {
                    is CustomerWriteResult.Success -> call.respond(result.customer)
                    is CustomerWriteResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is CustomerWriteResult.Error -> call.respondError(result)
                }
            }

            delete("/{id}") {
                val requestId =
                    call.parameters["id"]?.toIntOrNull() ?: run {
                        call.respondError(ErrorResponse("INVALID_ID", "ID must be a number", HttpStatusCode.BadRequest))
                        return@delete
                    }

                when (val result = customerService.deleteCustomerByID(requestId)) {
                    is CustomerWriteResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is CustomerWriteResult.Success -> call.respond(result.customer)
                    is CustomerWriteResult.Error -> call.respondError(result)
                }
            }
        }
    }
}
