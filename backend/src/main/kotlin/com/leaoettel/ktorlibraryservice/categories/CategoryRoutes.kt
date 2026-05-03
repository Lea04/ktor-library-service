package com.leaoettel.ktorlibraryservice.categories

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

fun Route.categoryRoutes(service: CategoryService) {
    route("/api/categories") {
        /** List categories with name filter and pagination */
        get {
            val page = call.parameters["page"]?.toIntOrNull()
            val size = call.parameters["size"]?.toIntOrNull()
            val name = call.parameters["name"]

            when (val result = service.getAllCategories(page, size, name)) {
                is CategoryResult.ListSuccess -> call.respond(result.categories)
                is CategoryResult.InvalidParameters -> call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_PARAMETERS", result.message))
                else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
            }
        }

        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull() ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_ID", "Invalid ID"))
            when (val result = service.getCategoryById(id)) {
                is CategoryResult.Success -> call.respond(result.category)
                is CategoryResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse("CATEGORY_NOT_FOUND", "Category not found"))
                else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
            }
        }

        authenticate("auth-jwt") {
            post {
                val request = call.receive<CreateCategoryRequest>()
                when (val result = service.createCategory(request)) {
                    is CategoryResult.Success -> call.respond(HttpStatusCode.Created, result.category)
                    is CategoryResult.AlreadyExists -> call.respond(HttpStatusCode.Conflict, ErrorResponse("CATEGORY_ALREADY_EXISTS", "Category already exists"))
                    else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
                }
            }

            put("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull() ?: return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_ID", "Invalid ID"))
                val request = call.receive<CreateCategoryRequest>()
                when (val result = service.updateCategory(id, request)) {
                    is CategoryResult.Success -> call.respond(result.category)
                    is CategoryResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse("CATEGORY_NOT_FOUND", "Category not found"))
                    is CategoryResult.AlreadyExists -> call.respond(HttpStatusCode.Conflict, ErrorResponse("CATEGORY_ALREADY_EXISTS", "Category name already exists"))
                    else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
                }
            }

            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull() ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_ID", "Invalid ID"))
                when (val result = service.deleteCategory(id)) {
                    is CategoryResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is CategoryResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse("CATEGORY_NOT_FOUND", "Category not found"))
                    is CategoryResult.CategoryInUse -> call.respond(HttpStatusCode.Conflict, ErrorResponse("CATEGORY_IN_USE", "Category is still in use by books"))
                    else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
                }
            }
        }
    }
}
