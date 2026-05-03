package com.leaoettel.ktorlibraryservice.categories

import com.leaoettel.ktorlibraryservice.books.BooksTable
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.andWhere
import org.jetbrains.exposed.sql.count
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.lowerCase
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.update

class CategoryRepository {
    private fun ResultRow.toCategoryEntity() =
        CategoryEntity(
            id = this[CategoriesTable.id].value,
            name = this[CategoriesTable.name],
            description = this[CategoriesTable.description],
            bookCount = this[BooksTable.id.count()],
        )

    suspend fun findAll(
        page: Int? = null,
        size: Int? = null,
        name: String? = null,
    ): List<CategoryEntity> =
        newSuspendedTransaction(Dispatchers.IO) {
            val query =
                (CategoriesTable leftJoin BooksTable)
                    .select(CategoriesTable.id, CategoriesTable.name, CategoriesTable.description, BooksTable.id.count())

            name?.let { query.andWhere { CategoriesTable.name.lowerCase() like "%${it.lowercase().trim()}%" } }

            query.groupBy(CategoriesTable.id, CategoriesTable.name, CategoriesTable.description)

            if (page != null && size != null) {
                val offset = ((page - 1) * size).toLong()
                query.limit(size, offset = offset)
            }

            query.map { it.toCategoryEntity() }
        }

    suspend fun findById(id: Int): CategoryEntity? =
        newSuspendedTransaction(Dispatchers.IO) {
            (CategoriesTable leftJoin BooksTable)
                .select(CategoriesTable.id, CategoriesTable.name, CategoriesTable.description, BooksTable.id.count())
                .where { CategoriesTable.id eq id }
                .groupBy(CategoriesTable.id, CategoriesTable.name, CategoriesTable.description)
                .map { it.toCategoryEntity() }
                .singleOrNull()
        }

    suspend fun create(category: CategoryEntity): Int =
        newSuspendedTransaction(Dispatchers.IO) {
            CategoriesTable.insertAndGetId {
                it[name] = category.name
                it[description] = category.description
            }.value
        }

    suspend fun update(
        id: Int,
        category: CategoryEntity,
    ): Boolean =
        newSuspendedTransaction(Dispatchers.IO) {
            CategoriesTable.update({ CategoriesTable.id eq id }) {
                it[name] = category.name
                it[description] = category.description
            } > 0
        }

    suspend fun delete(id: Int): Boolean =
        newSuspendedTransaction(Dispatchers.IO) {
            CategoriesTable.deleteWhere { CategoriesTable.id eq id } > 0
        }
}
