package com.leaoettel.ktorlibraryservice.books

import com.leaoettel.ktorlibraryservice.shared.APIErrorResponse
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.Serializable

// --- Responses ---
@Serializable
data class BookResponse(
    val id: Int,
    val title: String,
    val author: String,
    val publisher: String?,
    val publishingYear: Int?,
    val categoryId: Int,
)

// --- Requests ---
@Serializable
data class CreateBookRequest(
    val title: String,
    val author: String,
    val publisher: String?,
    val publishingYear: Int?,
    val categoryId: Int,
)

// --- Results ---
sealed class BookReadResult {
    data class Success(val book: BookResponse) : BookReadResult()
    data class ListSuccess(val books: List<BookResponse>) : BookReadResult()

    sealed class Error : BookReadResult(), APIErrorResponse {
        data class InvalidParameters(override val message: String) : Error() {
            override val code = "INVALID_PARAMETERS"
            override val statusCode = HttpStatusCode.BadRequest
        }

        object NotFound : Error() {
            override val code = "BOOK_NOT_FOUND"
            override val message = "Book not found"
            override val statusCode = HttpStatusCode.NotFound
        }
    }
}

sealed class BookWriteResult {
    data class Success(val book: BookResponse) : BookWriteResult()
    object Deleted : BookWriteResult()

    sealed class Error : BookWriteResult(), APIErrorResponse {
        object NotFound : Error() {
            override val code = "BOOK_NOT_FOUND"
            override val message = "Book not found"
            override val statusCode = HttpStatusCode.NotFound
        }

        object CategoryNotFound : Error() {
            override val code = "CATEGORY_NOT_FOUND"
            override val message = "Category not found"
            override val statusCode = HttpStatusCode.BadRequest
        }

        object AlreadyExists : Error() {
            override val code = "BOOK_ALREADY_EXISTS"
            override val message = "Book already exists"
            override val statusCode = HttpStatusCode.Conflict
        }
    }
}
