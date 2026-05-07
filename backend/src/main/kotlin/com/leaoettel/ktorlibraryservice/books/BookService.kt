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
    ): BookReadResult {
        if (page != null && page < 1) {
            return BookReadResult.Error.InvalidParameters("Page must be greater than or equal to 1")
        }
        if (size != null && (size < 1 || size > 100)) {
            return BookReadResult.Error.InvalidParameters("Size must be between 1 and 100")
        }
        // Normalize inputs for clean search and display
        val normalizedTitle = title?.trim()
        val normalizedAuthor = author?.trim()
        val books = repository.findAll(page, size, normalizedTitle, normalizedAuthor).map { it.toBookResponseModel() }
        return BookReadResult.ListSuccess(books)
    }

    suspend fun getBookById(id: Int): BookReadResult {
        val book = repository.findById(id)?.toBookResponseModel()
        return if (book != null) BookReadResult.Success(book) else BookReadResult.Error.NotFound
    }

    suspend fun createBook(request: CreateBookRequest): BookWriteResult {
        categoryRepository.findById(request.categoryId) ?: return BookWriteResult.Error.CategoryNotFound
        // Normalize inputs (remove trailing spaces)
        val normalizedRequest =
            request.copy(
                title = request.title.trim(),
                author = request.author.trim(),
                publisher = request.publisher?.trim(),
            )
        val entity = normalizedRequest.toBookEntity()
        val saved = repository.save(entity)
        return BookWriteResult.Success(saved.toBookResponseModel())
    }

    suspend fun updateBook(
        id: Int,
        request: CreateBookRequest,
    ): BookWriteResult {
        repository.findById(id) ?: return BookWriteResult.Error.NotFound
        categoryRepository.findById(request.categoryId) ?: return BookWriteResult.Error.CategoryNotFound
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
        return if (updated != null) BookWriteResult.Success(updated) else BookWriteResult.Error.NotFound
    }

    suspend fun deleteBook(id: Int): BookWriteResult {
        return if (repository.delete(id)) BookWriteResult.Deleted else BookWriteResult.Error.NotFound
    }
}
