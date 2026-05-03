package com.leaoettel.ktorlibraryservice.categories

class CategoryService(private val repository: CategoryRepository) {
    suspend fun getAllCategories(
        page: Int? = null,
        size: Int? = null,
        name: String? = null,
    ): CategoryResult {
        if (page != null && page < 1) {
            return CategoryResult.InvalidParameters("Page must be greater than or equal to 1")
        }
        if (size != null && (size < 1 || size > 100)) {
            return CategoryResult.InvalidParameters("Size must be between 1 and 100")
        }
        // Normalize search input
        val normalizedName = name?.trim()
        val categories = repository.findAll(page, size, normalizedName).map { it.toCategoryResponse() }
        return CategoryResult.ListSuccess(categories)
    }

    suspend fun getCategoryById(id: Int): CategoryResult {
        val category = repository.findById(id) ?: return CategoryResult.NotFound
        return CategoryResult.Success(category.toCategoryResponse())
    }

    suspend fun createCategory(request: CreateCategoryRequest): CategoryResult {
        // Duplicate check (case-insensitive)
        val normalizedName = request.name.trim()
        val existing = repository.findAll(name = normalizedName).find { it.name.equals(normalizedName, ignoreCase = true) }
        if (existing != null) return CategoryResult.AlreadyExists

        val entity = request.copy(name = normalizedName).toCategoryEntity()
        val id = repository.create(entity)
        return CategoryResult.Success(entity.copy(id = id).toCategoryResponse())
    }

    suspend fun updateCategory(
        id: Int,
        request: CreateCategoryRequest,
    ): CategoryResult {
        val normalizedName = request.name.trim()

        // Check if name is taken by another category
        val existing = repository.findAll(name = normalizedName).find { it.name.equals(normalizedName, ignoreCase = true) && it.id != id }
        if (existing != null) return CategoryResult.AlreadyExists

        val entity = request.copy(name = normalizedName).toCategoryEntity()
        return if (repository.update(id, entity)) {
            CategoryResult.Success(entity.copy(id = id).toCategoryResponse())
        } else {
            CategoryResult.NotFound
        }
    }

    suspend fun deleteCategory(id: Int): CategoryResult {
        val category = repository.findById(id) ?: return CategoryResult.NotFound
        // Prevent deletion if books are still linked to this category
        if (category.bookCount > 0) {
            return CategoryResult.CategoryInUse
        }
        return if (repository.delete(id)) {
            CategoryResult.Deleted
        } else {
            CategoryResult.NotFound
        }
    }
}
