package com.leaoettel.ktorlibraryservice.plugins

import at.favre.lib.crypto.bcrypt.BCrypt
import com.leaoettel.ktorlibraryservice.books.BooksTable
import com.leaoettel.ktorlibraryservice.categories.CategoriesTable
import com.leaoettel.ktorlibraryservice.customers.CustomersTable
import io.ktor.server.application.Application
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

fun Application.configureDatabases() {
    val driverClassName = environment.config.property("storage.driverClassName").getString()
    val jdbcUrl = environment.config.property("storage.jdbcUrl").getString()
    val user = environment.config.property("storage.username").getString()
    val password = environment.config.property("storage.password").getString()

    val database =
        Database.connect(
            url = jdbcUrl,
            driver = driverClassName,
            user = user,
            password = password,
        )

    // Create tables on startup
    transaction(database) {
        SchemaUtils.create(CustomersTable, CategoriesTable, BooksTable)

        // Initial admin user, if no user exists yet
        if (CustomersTable.selectAll().empty()) {
            CustomersTable.insert {
                it[CustomersTable.name] = "Admin"
                it[CustomersTable.email] = "admin@library.com"
                // IMPORTANT: Password must be stored as a hash!
                it[CustomersTable.password] = BCrypt.withDefaults().hashToString(12, "admin".toCharArray())
            }
            println("Initial admin user has been created.")
        }
    }
}
