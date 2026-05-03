package com.leaoettel.ktorlibraryservice.books

fun BookEntity.toBookResponseModel(): BookResponse {
    return BookResponse(
        id = this.id ?: 0,
        title = this.title,
        author = this.author,
        publisher = this.publisher,
        publishingYear = this.publishingYear,
        categoryId = this.categoryId,
    )
}

fun CreateBookRequest.toBookEntity(): BookEntity {
    return BookEntity(
        id = null,
        title = this.title,
        author = this.author,
        publisher = this.publisher,
        publishingYear = this.publishingYear,
        categoryId = this.categoryId,
    )
}
