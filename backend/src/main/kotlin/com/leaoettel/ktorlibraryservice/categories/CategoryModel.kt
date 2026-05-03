package com.leaoettel.ktorlibraryservice.categories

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
sealed class CategoryResult {
    data class Success(val category: CategoryResponse) : CategoryResult()

    data class ListSuccess(val categories: List<CategoryResponse>) : CategoryResult()

    object Deleted : CategoryResult()

    object NotFound : CategoryResult()

    object AlreadyExists : CategoryResult()

    object CategoryInUse : CategoryResult()

    data class InvalidParameters(val message: String) : CategoryResult()
}
