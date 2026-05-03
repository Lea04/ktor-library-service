package com.leaoettel.ktorlibraryservice.books

import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.andWhere
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.lowerCase
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.update

class BookRepository {
    private fun ResultRow.toBookEntity() =
        BookEntity(
            id = this[BooksTable.id].value,
            title = this[BooksTable.title],
            author = this[BooksTable.author],
            publisher = this[BooksTable.publisher],
            publishingYear = this[BooksTable.publishingYear],
            categoryId = this[BooksTable.categoryId].value,
        )

    suspend fun findAll(
        page: Int? = null,
        size: Int? = null,
        title: String? = null,
        author: String? = null,
    ): List<BookEntity> =
        newSuspendedTransaction(Dispatchers.IO) {
            val query = BooksTable.selectAll()

            title?.let { query.andWhere { BooksTable.title.lowerCase() like "%${it.lowercase().trim()}%" } }
            author?.let { query.andWhere { BooksTable.author.lowerCase() like "%${it.lowercase().trim()}%" } }

            if (page != null && size != null) {
                val offset = ((page - 1) * size).toLong()
                query.limit(size, offset = offset)
            }

            query.map { it.toBookEntity() }
        }

    suspend fun findById(id: Int): BookEntity? =
        newSuspendedTransaction(Dispatchers.IO) {
            BooksTable.selectAll().where { BooksTable.id eq id }
                .map { it.toBookEntity() }.singleOrNull()
        }

    suspend fun save(entity: BookEntity): BookEntity =
        newSuspendedTransaction(Dispatchers.IO) {
            val id =
                BooksTable.insertAndGetId {
                    it[title] = entity.title
                    it[author] = entity.author
                    it[publisher] = entity.publisher
                    it[publishingYear] = entity.publishingYear
                    it[categoryId] = entity.categoryId
                }
            entity.copy(id = id.value)
        }

    suspend fun update(
        id: Int,
        entity: BookEntity,
    ): Boolean =
        newSuspendedTransaction(Dispatchers.IO) {
            BooksTable.update({ BooksTable.id eq id }) {
                it[title] = entity.title
                it[author] = entity.author
                it[publisher] = entity.publisher
                it[publishingYear] = entity.publishingYear
                it[categoryId] = entity.categoryId
            } > 0
        }

    suspend fun delete(id: Int): Boolean =
        newSuspendedTransaction(Dispatchers.IO) {
            BooksTable.deleteWhere { BooksTable.id eq id } > 0
        }
}
