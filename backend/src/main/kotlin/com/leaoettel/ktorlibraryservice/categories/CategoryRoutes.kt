package com.leaoettel.ktorlibraryservice.categories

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

fun Route.categoryRoutes(service: CategoryService) {
    route("/api/categories") {
        /** List categories with name filter and pagination */
        get {
            val page = call.parameters["page"]?.toIntOrNull()
            val size = call.parameters["size"]?.toIntOrNull()
            val name = call.parameters["name"]

            when (val result = service.getAllCategories(page, size, name)) {
                is CategoryReadResult.ListSuccess -> call.respond(result.categories)
                is CategoryReadResult.Success -> call.respond(result.category)
                is CategoryReadResult.Error -> call.respondError(result)
            }
        }

        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull() ?: return@get call.respondError(ErrorResponse("INVALID_ID", "Invalid ID", HttpStatusCode.BadRequest))
            when (val result = service.getCategoryById(id)) {
                is CategoryReadResult.Success -> call.respond(result.category)
                is CategoryReadResult.ListSuccess -> call.respond(result.categories)
                is CategoryReadResult.Error -> call.respondError(result)
            }
        }

        authenticate("auth-jwt") {
            post {
                val request = call.receive<CreateCategoryRequest>()
                when (val result = service.createCategory(request)) {
                    is CategoryWriteResult.Success -> call.respond(HttpStatusCode.Created, result.category)
                    is CategoryWriteResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is CategoryWriteResult.Error -> call.respondError(result)
                }
            }

            put("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull() ?: return@put call.respondError(ErrorResponse("INVALID_ID", "Invalid ID", HttpStatusCode.BadRequest))
                val request = call.receive<CreateCategoryRequest>()
                when (val result = service.updateCategory(id, request)) {
                    is CategoryWriteResult.Success -> call.respond(result.category)
                    is CategoryWriteResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is CategoryWriteResult.Error -> call.respondError(result)
                }
            }

            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull() ?: return@delete call.respondError(ErrorResponse("INVALID_ID", "Invalid ID", HttpStatusCode.BadRequest))
                when (val result = service.deleteCategory(id)) {
                    is CategoryWriteResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is CategoryWriteResult.Success -> call.respond(result.category)
                    is CategoryWriteResult.Error -> call.respondError(result)
                }
            }
        }
    }
}
