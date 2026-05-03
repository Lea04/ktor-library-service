package com.leaoettel.ktorlibraryservice.customers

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

class CustomerRepository {
    private fun ResultRow.toCustomerEntity() =
        CustomerEntity(
            id = this[CustomersTable.id].value,
            name = this[CustomersTable.name],
            email = this[CustomersTable.email],
            password = this[CustomersTable.password],
        )

    suspend fun save(entity: CustomerEntity): CustomerEntity =
        newSuspendedTransaction(Dispatchers.IO) {
            val id =
                CustomersTable.insertAndGetId {
                    it[name] = entity.name
                    it[email] = entity.email
                    it[password] = entity.password
                }
            entity.copy(id = id.value)
        }

    suspend fun findAll(
        page: Int? = null,
        size: Int? = null,
        email: String? = null,
        name: String? = null,
    ): List<CustomerEntity> =
        newSuspendedTransaction(Dispatchers.IO) {
            val query = CustomersTable.selectAll()

            // Filter by exact email match for better data protection and precise identification
            email?.let { query.andWhere { CustomersTable.email eq it.lowercase().trim() } }
            // Filter by partial name match
            name?.let { query.andWhere { CustomersTable.name.lowerCase() like "%${it.lowercase().trim()}%" } }

            if (page != null && size != null) {
                val offset = ((page - 1) * size).toLong()
                query.limit(size, offset = offset)
            }

            query.map { it.toCustomerEntity() }
        }

    suspend fun findCustomerByEmail(email: String): CustomerEntity? =
        newSuspendedTransaction(Dispatchers.IO) {
            CustomersTable.selectAll().where { CustomersTable.email eq email }
                .map { it.toCustomerEntity() }.singleOrNull()
        }

    suspend fun findCustomerById(id: Int): CustomerEntity? =
        newSuspendedTransaction(Dispatchers.IO) {
            CustomersTable.selectAll().where { CustomersTable.id eq id }
                .map { it.toCustomerEntity() }.singleOrNull()
        }

    suspend fun update(
        id: Int,
        name: String?,
        email: String?,
        password: String?,
    ): Boolean =
        newSuspendedTransaction(Dispatchers.IO) {
            CustomersTable.update({ CustomersTable.id eq id }) {
                if (name != null) {
                    it[CustomersTable.name] = name
                }
                if (email != null) {
                    it[CustomersTable.email] = email
                }
                if (password != null) {
                    it[CustomersTable.password] = password
                }
            } > 0
        }

    suspend fun delete(id: Int): Boolean =
        newSuspendedTransaction(Dispatchers.IO) {
            CustomersTable.deleteWhere { CustomersTable.id eq id } > 0
        }
}
