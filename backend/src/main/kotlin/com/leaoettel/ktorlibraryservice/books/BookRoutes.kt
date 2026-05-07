package com.leaoettel.ktorlibraryservice.books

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

fun Route.bookRoutes(bookService: BookService) {
    route("/api/books") {
        /** List books with filters (title, author) and pagination */
        get {
            val page = call.parameters["page"]?.toIntOrNull()
            val size = call.parameters["size"]?.toIntOrNull()
            val title = call.parameters["title"]
            val author = call.parameters["author"]

            when (val result = bookService.getAllBooks(page, size, title, author)) {
                is BookReadResult.ListSuccess -> call.respond(result.books)
                is BookReadResult.Success -> call.respond(result.book)
                is BookReadResult.Error -> call.respondError(result)
            }
        }

        get("/{id}") {
            val id =
                call.parameters["id"]?.toIntOrNull() ?: run {
                    call.respondError(ErrorResponse("INVALID_ID", "ID must be a number", HttpStatusCode.BadRequest))
                    return@get
                }

            when (val result = bookService.getBookById(id)) {
                is BookReadResult.Success -> call.respond(result.book)
                is BookReadResult.ListSuccess -> call.respond(result.books)
                is BookReadResult.Error -> call.respondError(result)
            }
        }

        authenticate("auth-jwt") {
            post {
                val request = call.receive<CreateBookRequest>()
                when (val result = bookService.createBook(request)) {
                    is BookWriteResult.Success -> call.respond(HttpStatusCode.Created, result.book)
                    is BookWriteResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is BookWriteResult.Error -> call.respondError(result)
                }
            }
            put("/{id}") {
                val id =
                    call.parameters["id"]?.toIntOrNull() ?: run {
                        call.respondError(ErrorResponse("INVALID_ID", "ID must be a number", HttpStatusCode.BadRequest))
                        return@put
                    }
                val request = call.receive<CreateBookRequest>()
                when (val result = bookService.updateBook(id, request)) {
                    is BookWriteResult.Success -> call.respond(result.book)
                    is BookWriteResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is BookWriteResult.Error -> call.respondError(result)
                }
            }
            delete("/{id}") {
                val id =
                    call.parameters["id"]?.toIntOrNull() ?: run {
                        call.respondError(ErrorResponse("INVALID_ID", "ID must be a number", HttpStatusCode.BadRequest))
                        return@delete
                    }
                when (val result = bookService.deleteBook(id)) {
                    is BookWriteResult.Deleted -> call.respond(HttpStatusCode.NoContent)
                    is BookWriteResult.Success -> call.respond(result.book)
                    is BookWriteResult.Error -> call.respondError(result)
                }
            }
        }
    }
}
