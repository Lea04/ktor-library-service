package com.leaoettel.ktorlibraryservice.books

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

fun Route.bookRoutes(bookService: BookService) {
    route("/api/books") {
        /** List books with filters (title, author) and pagination */
        get {
            val page = call.parameters["page"]?.toIntOrNull()
            val size = call.parameters["size"]?.toIntOrNull()
            val title = call.parameters["title"]
            val author = call.parameters["author"]

            when (val result = bookService.getAllBooks(page, size, title, author)) {
                is BookResult.ListSuccess -> call.respond(result.books)
                is BookResult.InvalidParameters -> call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_PARAMETERS", result.message))
                else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
            }
        }

        get("/{id}") {
            val id =
                call.parameters["id"]?.toIntOrNull() ?: run {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_ID", "ID must be a number"))
                    return@get
                }

            when (val result = bookService.getBookById(id)) {
                is BookResult.Success -> call.respond(result.book)
                is BookResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse("BOOK_NOT_FOUND", "Book not found"))
                else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
            }
        }

        authenticate("auth-jwt") {
            post {
                val request = call.receive<CreateBookRequest>()
                when (val result = bookService.createBook(request)) {
                    is BookResult.Success -> call.respond(HttpStatusCode.Created, result.book)
                    is BookResult.AlreadyExists -> call.respond(HttpStatusCode.Conflict, ErrorResponse("BOOK_ALREADY_EXISTS", "Book already exists"))
                    is BookResult.CategoryNotFound -> call.respond(HttpStatusCode.BadRequest, ErrorResponse("CATEGORY_NOT_FOUND", "Category not found"))
                    else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
                }
            }
            put("/{id}") {
                val id =
                    call.parameters["id"]?.toIntOrNull() ?: run {
                        call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_ID", "ID must be a number"))
                        return@put
                    }
                val request = call.receive<CreateBookRequest>()
                when (val result = bookService.updateBook(id, request)) {
                    is BookResult.Success -> call.respond(result.book)
                    is BookResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse("BOOK_NOT_FOUND", "Book not found"))
                    is BookResult.CategoryNotFound -> call.respond(HttpStatusCode.BadRequest, ErrorResponse("CATEGORY_NOT_FOUND", "Category not found"))
                    else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
                }
            }
            delete("/{id}") {
                val id =
                    call.parameters["id"]?.toIntOrNull() ?: run {
                        call.respond(HttpStatusCode.BadRequest, ErrorResponse("INVALID_ID", "ID must be a number"))
                        return@delete
                    }
                when (bookService.deleteBook(id)) {
                    is BookResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is BookResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse("BOOK_NOT_FOUND", "Book not found"))
                    else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("INTERNAL_SERVER_ERROR", "An unexpected error occurred"))
                }
            }
        }
    }
}
