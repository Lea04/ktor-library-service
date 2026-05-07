package com.leaoettel.ktorlibraryservice.categories

import com.leaoettel.ktorlibraryservice.shared.APIErrorResponse
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.Serializable

// --- Responses ---
@Serializable
data class CategoryResponse(
    val id: Int,
    val name: String,
    val description: String? = null,
    val bookCount: Long = 0,
)

// --- Requests ---
@Serializable
data class CreateCategoryRequest(
    val name: String,
    val description: String? = null,
)

// --- Results ---
sealed class CategoryReadResult {
    data class Success(val category: CategoryResponse) : CategoryReadResult()
    data class ListSuccess(val categories: List<CategoryResponse>) : CategoryReadResult()

    sealed class Error : CategoryReadResult(), APIErrorResponse {
        data class InvalidParameters(override val message: String) : Error() {
            override val code = "INVALID_PARAMETERS"
            override val statusCode = HttpStatusCode.BadRequest
        }

        object NotFound : Error() {
            override val code = "CATEGORY_NOT_FOUND"
            override val message = "Category not found"
            override val statusCode = HttpStatusCode.NotFound
        }
    }
}

sealed class CategoryWriteResult {
    data class Success(val category: CategoryResponse) : CategoryWriteResult()
    object Deleted : CategoryWriteResult()

    sealed class Error : CategoryWriteResult(), APIErrorResponse {
        object NotFound : Error() {
            override val code = "CATEGORY_NOT_FOUND"
            override val message = "Category not found"
            override val statusCode = HttpStatusCode.NotFound
        }

        object AlreadyExists : Error() {
            override val code = "CATEGORY_ALREADY_EXISTS"
            override val message = "Category already exists"
            override val statusCode = HttpStatusCode.Conflict
        }

        object CategoryInUse : Error() {
            override val code = "CATEGORY_IN_USE"
            override val message = "Category is still in use by books"
            override val statusCode = HttpStatusCode.Conflict
        }

        data class InvalidParameters(override val message: String) : Error() {
            override val code = "INVALID_PARAMETERS"
            override val statusCode = HttpStatusCode.BadRequest
        }
    }
}
