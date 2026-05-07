package com.leaoettel.ktorlibraryservice.categories

import com.leaoettel.ktorlibraryservice.books.CreateBookRequest
import com.leaoettel.ktorlibraryservice.createCategory
import com.leaoettel.ktorlibraryservice.createTestClient
import com.leaoettel.ktorlibraryservice.loginAndGetToken
import com.leaoettel.ktorlibraryservice.setupTestEnvironment
import com.leaoettel.ktorlibraryservice.shared.ErrorResponse
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CategoryRoutesTest {
    @Test
    fun `test protected category routes require auth`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val responses =
                listOf(
                    client.post("/api/categories"),
                    client.put("/api/categories/1"),
                    client.delete("/api/categories/1"),
                )

            responses.forEach { response ->
                assertEquals(HttpStatusCode.Unauthorized, response.status)
            }
        }

    @Test
    fun `test create category success`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val created = client.createCategory(token, "Fantasy", "Magic and stuff")

            assertEquals("Fantasy", created.name)
            assertEquals("Magic and stuff", created.description)
        }

    @Test
    fun `test get all categories`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            // Create a category first to ensure the list is not empty and contains known data
            val created = client.createCategory(token, "Test Get All", "Description")

            val response = client.get("/api/categories")
            assertEquals(HttpStatusCode.OK, response.status)

            val categories = response.body<List<CategoryResponse>>()
            // Use any { ... } for robust testing
            assertTrue(categories.any { it.id == created.id && it.name == "Test Get All" }, "Created category should be in the list")
        }

    @Test
    fun `test get category by id success`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val created = client.createCategory(token, "Science Fiction", "SF Books")

            val response = client.get("/api/categories/${created.id}")
            assertEquals(HttpStatusCode.OK, response.status)
            val fetched = response.body<CategoryResponse>()
            assertEquals(created.name, fetched.name)
        }

    @Test
    fun `test get category by id not found`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val response = client.get("/api/categories/999")
            assertEquals(HttpStatusCode.NotFound, response.status)
        }

    @Test
    fun `test get category with invalid id format`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val response = client.get("/api/categories/abc")
            assertEquals(HttpStatusCode.BadRequest, response.status)
            val error = response.body<ErrorResponse>()
            assertEquals("INVALID_ID", error.code)
            assertEquals("Invalid ID", error.message)
        }

    @Test
    fun `test get all categories with pagination`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            for (i in 1..10) {
                client.createCategory(token, "Category $i")
            }

            val response = client.get("/api/categories?page=1&size=5")
            assertEquals(HttpStatusCode.OK, response.status)
            val categories = response.body<List<CategoryResponse>>()
            assertEquals(5, categories.size)
        }

    @Test
    fun `test get all categories with filtering`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            client.createCategory(token, "Unique Category Name")
            client.createCategory(token, "Sci-Fi")

            // Filter categories by name (Case-insensitive test)
            val response = client.get("/api/categories?name=unique")
            assertEquals(HttpStatusCode.OK, response.status)
            val categories = response.body<List<CategoryResponse>>()
            assertTrue(categories.any { it.name == "Unique Category Name" })
            assertFalse(categories.any { it.name == "Sci-Fi" })
        }

    @Test
    fun `test categories pagination validation`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val response = client.get("/api/categories?page=0&size=10")
            assertEquals(HttpStatusCode.BadRequest, response.status)
            val error1 = response.body<ErrorResponse>()
            assertEquals("INVALID_PARAMETERS", error1.code)
            assertEquals("Page must be greater than or equal to 1", error1.message)

            val response2 = client.get("/api/categories?page=1&size=101")
            assertEquals(HttpStatusCode.BadRequest, response2.status)
            val error2 = response2.body<ErrorResponse>()
            assertEquals("INVALID_PARAMETERS", error2.code)
            assertEquals("Size must be between 1 and 100", error2.message)
        }

    @Test
    fun `test create category with normalization`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.post("/api/categories") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateCategoryRequest("  Normalized Category  "))
                }

            assertEquals(HttpStatusCode.Created, response.status)
            val created = response.body<CategoryResponse>()
            assertEquals("Normalized Category", created.name)
        }

    @Test
    fun `test create category validation error`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.post("/api/categories") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateCategoryRequest(""))
                }

            assertEquals(HttpStatusCode.BadRequest, response.status)
            val error = response.body<ErrorResponse>()
            assertEquals("VALIDATION_ERROR", error.code)
            assertTrue(error.message.contains("Category name cannot be blank"))
        }

    @Test
    fun `test create category already exists`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            client.createCategory(token, "Duplicate")

            val response =
                client.post("/api/categories") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateCategoryRequest("Duplicate"))
                }

            assertEquals(HttpStatusCode.Conflict, response.status)
            val error = response.body<ErrorResponse>()
            assertEquals("CATEGORY_ALREADY_EXISTS", error.code)
            assertEquals("Category already exists", error.message)
        }

    @Test
    fun `test update category success`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val created = client.createCategory(token, "Old Name")

            val response =
                client.put("/api/categories/${created.id}") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateCategoryRequest("New Name", "Updated description"))
                }

            assertEquals(HttpStatusCode.OK, response.status)
            val updated = response.body<CategoryResponse>()
            assertEquals("New Name", updated.name)
            assertEquals("Updated description", updated.description)
        }

    @Test
    fun `test update category not found`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.put("/api/categories/999") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateCategoryRequest("Doesn't matter"))
                }

            assertEquals(HttpStatusCode.NotFound, response.status)
        }

    @Test
    fun `test delete category success`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val created = client.createCategory(token, "To be deleted")

            val response =
                client.delete("/api/categories/${created.id}") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            assertEquals(HttpStatusCode.NoContent, response.status)

            val checkResponse = client.get("/api/categories/${created.id}")
            assertEquals(HttpStatusCode.NotFound, checkResponse.status)
        }

    @Test
    fun `test delete category not found`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.delete("/api/categories/999") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }

            assertEquals(HttpStatusCode.NotFound, response.status)
        }

    @Test
    fun `test delete category in use should fail`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val category = client.createCategory(token, "In Use")

            // Add a book to this category
            client.post("/api/books") {
                header(HttpHeaders.Authorization, "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(
                    CreateBookRequest(
                        title = "Test Book",
                        author = "Author",
                        publisher = "Publisher",
                        publishingYear = 2024,
                        categoryId = category.id,
                    ),
                )
            }

            // Try to delete category
            val response =
                client.delete("/api/categories/${category.id}") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }

            assertEquals(HttpStatusCode.Conflict, response.status)
            val error = response.body<ErrorResponse>()
            assertEquals("CATEGORY_IN_USE", error.code)
            assertEquals("Category is still in use by books", error.message)
        }
}
