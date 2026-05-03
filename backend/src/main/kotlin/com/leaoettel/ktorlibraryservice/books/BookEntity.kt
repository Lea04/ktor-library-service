package com.leaoettel.ktorlibraryservice.books

import com.leaoettel.ktorlibraryservice.categories.CategoriesTable
import org.jetbrains.exposed.dao.id.IntIdTable

object BooksTable : IntIdTable("books") {
    val title = varchar("title", 255)
    val author = varchar("author", 255)
    val publisher = varchar("publisher", 255).nullable()
    val publishingYear = integer("publishing_year").nullable()
    val categoryId = reference("category_id", CategoriesTable)
}

/**
 * Book DB entity. Title, author, and category are required.
 * Publisher and year are optional because they may not exist.
 */
data class BookEntity(
    val id: Int? = null,
    // Set by database
    val title: String,
    val author: String,
    val publisher: String?,
    val publishingYear: Int?,
    val categoryId: Int,
)
