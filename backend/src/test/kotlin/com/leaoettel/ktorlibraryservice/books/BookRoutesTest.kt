package com.leaoettel.ktorlibraryservice.books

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
import kotlin.test.assertTrue

class BookRoutesTest {
    @Test
    fun testAllBookRoutesRequireAuth() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val responses =
                listOf(
                    client.post("/api/books"),
                    client.put("/api/books/1"),
                    client.delete("/api/books/1"),
                )

            responses.forEach { response ->
                assertEquals(HttpStatusCode.Unauthorized, response.status)
            }
        }

    @Test
    fun testGetAllBooks() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()
            val category = client.createCategory(token, "Cat 1")

            // Create some books
            for (i in 1..5) {
                client.post("/api/books") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateBookRequest("Book $i", "Author $i", "Publisher $i", 2000 + i, category.id))
                }
            }

            val response = client.get("/api/books")
            assertEquals(HttpStatusCode.OK, response.status)
            val books = response.body<List<BookResponse>>()

            // Check if our created books are in the list
            for (i in 1..5) {
                assertTrue(books.any { it.title == "Book $i" }, "Book $i should be in the list")
            }
        }

    @Test
    fun testGetBooksWithPagination() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()
            val category = client.createCategory(token, "Cat 2")

            // Create 10 books
            for (i in 1..10) {
                client.post("/api/books") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateBookRequest("Paginated Book $i", "Author $i", "Publisher $i", 2000 + i, category.id))
                }
            }

            // Page 1, size 3
            val response1 = client.get("/api/books?page=1&size=3")
            assertEquals(HttpStatusCode.OK, response1.status)
            val books1 = response1.body<List<BookResponse>>()
            assertTrue(books1.size <= 3, "Page size should not exceed 3")

            // Page 2, size 3
            val response2 = client.get("/api/books?page=2&size=3")
            assertEquals(HttpStatusCode.OK, response2.status)
            val books2 = response2.body<List<BookResponse>>()
            assertTrue(books2.size <= 3, "Page size should not exceed 3")

            // Ensure Page 1 and Page 2 contain different books
            val ids1 = books1.map { it.id }.toSet()
            val ids2 = books2.map { it.id }.toSet()
            assertTrue(ids1.intersect(ids2).isEmpty(), "Page 1 and Page 2 should have different books")
        }

    @Test
    fun testGetBooksInvalidPagination() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val response = client.get("/api/books?page=0&size=10")
            assertEquals(HttpStatusCode.BadRequest, response.status)
        }

    @Test
    fun testGetBooksWithFiltering() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()
            val category = client.createCategory(token, "Cat Filtering")

            client.post("/api/books") {
                header(HttpHeaders.Authorization, "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(CreateBookRequest("Unique Title", "Target Author", "Publisher", 2024, category.id))
            }
            client.post("/api/books") {
                header(HttpHeaders.Authorization, "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(CreateBookRequest("Another Book", "Someone Else", "Publisher", 2024, category.id))
            }

            // Filter by title (case-insensitive)
            val responseTitle = client.get("/api/books?title=unique")
            val booksTitle = responseTitle.body<List<BookResponse>>()
            assertEquals(1, booksTitle.size)
            assertEquals("Unique Title", booksTitle[0].title)

            // Filter by author (case-insensitive)
            val responseAuthor = client.get("/api/books?author=target")
            val booksAuthor = responseAuthor.body<List<BookResponse>>()
            assertEquals(1, booksAuthor.size)
            assertEquals("Target Author", booksAuthor[0].author)
        }

    @Test
    fun testCreateBookWithNormalization() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()
            val category = client.createCategory(token, "Cat Norm")

            val response =
                client.post("/api/books") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateBookRequest("  Trimmed Title  ", "  Trimmed Author  ", "  Trimmed Publisher  ", 2024, category.id))
                }

            assertEquals(HttpStatusCode.Created, response.status)
            val created = response.body<BookResponse>()
            assertEquals("Trimmed Title", created.title)
            assertEquals("Trimmed Author", created.author)
            assertEquals("Trimmed Publisher", created.publisher)
        }

    @Test
    fun testCreateBookValidationError() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()
            val category = client.createCategory(token, "Cat Valid")

            val response =
                client.post("/api/books") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateBookRequest("", "Author", "Publisher", 2024, category.id))
                }

            assertEquals(HttpStatusCode.BadRequest, response.status)
            val error = response.body<ErrorResponse>()
            assertEquals("VALIDATION_ERROR", error.code)
            assertTrue(error.message.contains("Title cannot be blank"))
        }

    @Test
    fun testGetBookById() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()
            val category = client.createCategory(token, "Cat 3")

            val createResponse =
                client.post("/api/books") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateBookRequest("Specific Book", "Author", "Publisher", 2024, category.id))
                }
            val createdBook = createResponse.body<BookResponse>()

            val response = client.get("/api/books/${createdBook.id}")
            assertEquals(HttpStatusCode.OK, response.status)
            val fetchedBook = response.body<BookResponse>()
            assertEquals("Specific Book", fetchedBook.title)
        }

    @Test
    fun testGetBookNotFound() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val response = client.get("/api/books/9999")
            assertEquals(HttpStatusCode.NotFound, response.status)
        }

    @Test
    fun testUpdateBook() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()
            val category = client.createCategory(token, "Cat 4")

            val createResponse =
                client.post("/api/books") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateBookRequest("Original Title", "Author", "Publisher", 2024, category.id))
                }
            val createdBook = createResponse.body<BookResponse>()

            val updateResponse =
                client.put("/api/books/${createdBook.id}") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateBookRequest("Updated Title", "Author", "Publisher", 2024, category.id))
                }
            assertEquals(HttpStatusCode.OK, updateResponse.status)
            val updatedBook = updateResponse.body<BookResponse>()
            assertEquals("Updated Title", updatedBook.title)
        }

    @Test
    fun testDeleteBook() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()
            val category = client.createCategory(token, "Cat 5")

            val createResponse =
                client.post("/api/books") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateBookRequest("To Be Deleted", "Author", "Publisher", 2024, category.id))
                }
            val createdBook = createResponse.body<BookResponse>()

            val deleteResponse =
                client.delete("/api/books/${createdBook.id}") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            assertEquals(HttpStatusCode.NoContent, deleteResponse.status)

            val getResponse = client.get("/api/books/${createdBook.id}")
            assertEquals(HttpStatusCode.NotFound, getResponse.status)
        }

    @Test
    fun testCreateBookWithNonExistentCategory() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.post("/api/books") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateBookRequest("Title", "Author", "Publisher", 2024, 9999))
                }

            assertEquals(HttpStatusCode.BadRequest, response.status)
        }

    @Test
    fun testCreateBookWithInvalidToken() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val response =
                client.post("/api/books") {
                    header(HttpHeaders.Authorization, "Bearer invalid-token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateBookRequest("Title", "Author", "Publisher", 2024, 1))
                }

            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
}
