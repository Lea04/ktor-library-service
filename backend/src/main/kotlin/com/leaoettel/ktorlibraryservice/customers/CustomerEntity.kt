package com.leaoettel.ktorlibraryservice.customers

import org.jetbrains.exposed.dao.id.IntIdTable

object CustomersTable : IntIdTable("customers") {
    val name = varchar("name", 255)
    val email = varchar("email", 255).uniqueIndex()
    val password = varchar("password", 255)
}

data class CustomerEntity(
    val id: Int? = null,
    // Set by database
    val name: String,
    val email: String,
    var password: String,
)
