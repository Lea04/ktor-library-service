package com.leaoettel.ktorlibraryservice.categories

import org.jetbrains.exposed.dao.id.IntIdTable

object CategoriesTable : IntIdTable("categories") {
    val name = varchar("name", 255).uniqueIndex()
    val description = varchar("description", 500).nullable()
}

data class CategoryEntity(
    val id: Int? = null,
    // Set by database
    val name: String,
    val description: String? = null,
    val bookCount: Long = 0,
)
