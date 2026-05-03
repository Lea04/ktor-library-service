package com.leaoettel.ktorlibraryservice.categories

fun CategoryEntity.toCategoryResponse(): CategoryResponse {
    return CategoryResponse(
        id = this.id ?: 0,
        name = this.name,
        description = this.description,
        bookCount = this.bookCount,
    )
}

fun CreateCategoryRequest.toCategoryEntity(): CategoryEntity {
    return CategoryEntity(
        id = null,
        name = this.name,
        description = this.description,
    )
}
