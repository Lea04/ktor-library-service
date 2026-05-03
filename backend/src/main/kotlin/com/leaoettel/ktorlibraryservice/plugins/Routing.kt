package com.leaoettel.ktorlibraryservice.plugins

import com.leaoettel.ktorlibraryservice.auth.AuthService
import com.leaoettel.ktorlibraryservice.auth.JWTService
import com.leaoettel.ktorlibraryservice.auth.authRoutes
import com.leaoettel.ktorlibraryservice.books.BookRepository
import com.leaoettel.ktorlibraryservice.books.BookService
import com.leaoettel.ktorlibraryservice.books.bookRoutes
import com.leaoettel.ktorlibraryservice.categories.CategoryRepository
import com.leaoettel.ktorlibraryservice.categories.CategoryService
import com.leaoettel.ktorlibraryservice.categories.categoryRoutes
import com.leaoettel.ktorlibraryservice.customers.CustomerRepository
import com.leaoettel.ktorlibraryservice.customers.CustomerService
import com.leaoettel.ktorlibraryservice.customers.customerRoutes
import io.ktor.server.application.Application
import io.ktor.server.routing.routing

fun Application.configureRouting() {
    configureSecurity()
    configureDatabases()
    configureSwagger()
    // Instantiate Services and Repositories
    val customerRepository = CustomerRepository()
    val customerService = CustomerService(customerRepository)

    val categoryRepository = CategoryRepository()
    val bookService = BookService(BookRepository(), categoryRepository)

    val categoryService = CategoryService(categoryRepository)

    val jwtService = JWTService(environment)
    val authService = AuthService(customerRepository, jwtService)

    routing {
        // Register feature routes
        bookRoutes(bookService)
        customerRoutes(customerService)
        categoryRoutes(categoryService)
        authRoutes(authService)
    }
}
