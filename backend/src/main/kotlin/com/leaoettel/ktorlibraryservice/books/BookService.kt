package com.leaoettel.ktorlibraryservice.books

import com.leaoettel.ktorlibraryservice.categories.CategoryRepository

class BookService(
    private val repository: BookRepository,
    private val categoryRepository: CategoryRepository,
) {
    suspend fun getAllBooks(
        page: Int? = null,
        size: Int? = null,
        title: String? = null,
        author: String? = null,
    ): BookResult {
        if (page != null && page < 1) {
            return BookResult.InvalidParameters("Page must be greater than or equal to 1")
        }
        if (size != null && (size < 1 || size > 100)) {
            return BookResult.InvalidParameters("Size must be between 1 and 100")
        }
        // Normalize inputs for clean search and display
        val normalizedTitle = title?.trim()
        val normalizedAuthor = author?.trim()
        val books = repository.findAll(page, size, normalizedTitle, normalizedAuthor).map { it.toBookResponseModel() }
        return BookResult.ListSuccess(books)
    }

    suspend fun getBookById(id: Int): BookResult {
        val book = repository.findById(id)?.toBookResponseModel()
        return if (book != null) BookResult.Success(book) else BookResult.NotFound
    }

    suspend fun createBook(request: CreateBookRequest): BookResult {
        categoryRepository.findById(request.categoryId) ?: return BookResult.CategoryNotFound
        // Normalize inputs (remove trailing spaces)
        val normalizedRequest =
            request.copy(
                title = request.title.trim(),
                author = request.author.trim(),
                publisher = request.publisher?.trim(),
            )
        val entity = normalizedRequest.toBookEntity()
        val saved = repository.save(entity)
        return BookResult.Success(saved.toBookResponseModel())
    }

    suspend fun updateBook(
        id: Int,
        request: CreateBookRequest,
    ): BookResult {
        repository.findById(id) ?: return BookResult.NotFound
        categoryRepository.findById(request.categoryId) ?: return BookResult.CategoryNotFound
        // Normalize inputs (remove trailing spaces)
        val normalizedRequest =
            request.copy(
                title = request.title.trim(),
                author = request.author.trim(),
                publisher = request.publisher?.trim(),
            )
        val entityToUpdate = normalizedRequest.toBookEntity().copy(id = id)
        repository.update(id, entityToUpdate)
        val updated = repository.findById(id)?.toBookResponseModel()
        return if (updated != null) BookResult.Success(updated) else BookResult.NotFound
    }

    suspend fun deleteBook(id: Int): BookResult {
        return if (repository.delete(id)) BookResult.Deleted else BookResult.NotFound
    }
}
