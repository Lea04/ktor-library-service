package com.leaoettel.ktorlibraryservice

import com.leaoettel.ktorlibraryservice.auth.LoginRequest
import com.leaoettel.ktorlibraryservice.auth.LoginResponse
import com.leaoettel.ktorlibraryservice.categories.CategoryResponse
import com.leaoettel.ktorlibraryservice.categories.CreateCategoryRequest
import com.leaoettel.ktorlibraryservice.customers.CreateCustomerRequest
import com.leaoettel.ktorlibraryservice.customers.CustomerResponse
import com.leaoettel.ktorlibraryservice.plugins.configureDatabases
import com.leaoettel.ktorlibraryservice.plugins.configureRouting
import com.leaoettel.ktorlibraryservice.plugins.configureSerialization
import com.leaoettel.ktorlibraryservice.plugins.configureStatusPages
import com.leaoettel.ktorlibraryservice.plugins.configureValidation
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.ApplicationTestBuilder
import kotlin.test.assertEquals

fun ApplicationTestBuilder.setupTestEnvironment() {
    environment {
        config = MapApplicationConfig().apply {
            put("jwt.secret", "secret")
            put("jwt.issuer", "http://0.0.0.0:8080")
            put("jwt.audience", "http://0.0.0.0:8080")
            put("jwt.realm", "api")
            put("storage.driverClassName", "org.h2.Driver")
            put("storage.jdbcUrl", "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1")
            put("storage.username", "sa")
            put("storage.password", "")
        }
    }
    application {
        configureDatabases()
        configureSerialization()
        configureValidation()
        configureStatusPages()
        configureRouting()
    }
}

fun ApplicationTestBuilder.createTestClient() =
    createClient {
        install(ContentNegotiation) {
            json()
        }
    }

suspend fun HttpClient.loginAndGetToken(
    email: String = "admin@library.com",
    password: String = "admin",
): String {
    val response =
        this.post("/api/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(email, password))
        }
    assertEquals(HttpStatusCode.OK, response.status, "Login failed for user $email")
    return response.body<LoginResponse>().token
}

suspend fun HttpClient.createCustomer(
    token: String,
    name: String = "Test User",
    email: String = "test@user.com",
    password: String = "password123",
): CustomerResponse {
    val response =
        this.post("/api/customers") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(CreateCustomerRequest(name, email, password))
        }
    assertEquals(HttpStatusCode.Created, response.status, "Customer creation failed for $email")
    return response.body<CustomerResponse>()
}

suspend fun HttpClient.createCategory(
    token: String,
    name: String = "Test Category",
    description: String? = "Test Description",
): CategoryResponse {
    val response =
        this.post("/api/categories") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(CreateCategoryRequest(name, description))
        }
    assertEquals(HttpStatusCode.Created, response.status, "Category creation failed for $name")
    return response.body<CategoryResponse>()
}
