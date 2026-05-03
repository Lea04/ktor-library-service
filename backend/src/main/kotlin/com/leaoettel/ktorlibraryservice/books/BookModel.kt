package com.leaoettel.ktorlibraryservice.books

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
sealed class BookResult {
    data class Success(val book: BookResponse) : BookResult()

    data class ListSuccess(val books: List<BookResponse>) : BookResult()

    data class InvalidParameters(val message: String) : BookResult()

    object Deleted : BookResult()

    object NotFound : BookResult()

    object CategoryNotFound : BookResult()

    object AlreadyExists : BookResult()
}
