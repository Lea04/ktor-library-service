package com.leaoettel.ktorlibraryservice.categories

class CategoryService(private val repository: CategoryRepository) {
    suspend fun getAllCategories(
        page: Int? = null,
        size: Int? = null,
        name: String? = null,
    ): CategoryReadResult {
        if (page != null && page < 1) {
            return CategoryReadResult.Error.InvalidParameters("Page must be greater than or equal to 1")
        }
        if (size != null && (size < 1 || size > 100)) {
            return CategoryReadResult.Error.InvalidParameters("Size must be between 1 and 100")
        }
        // Normalize search input
        val normalizedName = name?.trim()
        val categories = repository.findAll(page, size, normalizedName).map { it.toCategoryResponse() }
        return CategoryReadResult.ListSuccess(categories)
    }

    suspend fun getCategoryById(id: Int): CategoryReadResult {
        val category = repository.findById(id) ?: return CategoryReadResult.Error.NotFound
        return CategoryReadResult.Success(category.toCategoryResponse())
    }

    suspend fun createCategory(request: CreateCategoryRequest): CategoryWriteResult {
        // Duplicate check (case-insensitive)
        val normalizedName = request.name.trim()
        val existing = repository.findAll(name = normalizedName).find { it.name.equals(normalizedName, ignoreCase = true) }
        if (existing != null) return CategoryWriteResult.Error.AlreadyExists

        val entity = request.copy(name = normalizedName).toCategoryEntity()
        val id = repository.create(entity)
        return CategoryWriteResult.Success(entity.copy(id = id).toCategoryResponse())
    }

    suspend fun updateCategory(
        id: Int,
        request: CreateCategoryRequest,
    ): CategoryWriteResult {
        val normalizedName = request.name.trim()

        // Check if name is taken by another category
        val existing = repository.findAll(name = normalizedName).find { it.name.equals(normalizedName, ignoreCase = true) && it.id != id }
        if (existing != null) return CategoryWriteResult.Error.AlreadyExists

        val entity = request.copy(name = normalizedName).toCategoryEntity()
        return if (repository.update(id, entity)) {
            CategoryWriteResult.Success(entity.copy(id = id).toCategoryResponse())
        } else {
            CategoryWriteResult.Error.NotFound
        }
    }

    suspend fun deleteCategory(id: Int): CategoryWriteResult {
        val category = repository.findById(id) ?: return CategoryWriteResult.Error.NotFound
        // Prevent deletion if books are still linked to this category
        if (category.bookCount > 0) {
            return CategoryWriteResult.Error.CategoryInUse
        }
        return if (repository.delete(id)) {
            CategoryWriteResult.Deleted
        } else {
            CategoryWriteResult.Error.NotFound
        }
    }
}
