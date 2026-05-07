package com.leaoettel.ktorlibraryservice.auth

import com.leaoettel.ktorlibraryservice.createTestClient
import com.leaoettel.ktorlibraryservice.setupTestEnvironment
import com.leaoettel.ktorlibraryservice.shared.ErrorResponse
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AuthRoutesTest {
    @Test
    fun `test login with admin credentials`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val response =
                client.post("/api/login") {
                    contentType(ContentType.Application.Json)
                    setBody(LoginRequest("admin@library.com", "admin"))
                }

            assertEquals(HttpStatusCode.OK, response.status)
            assertTrue(response.bodyAsText().contains("token"))
        }

    @Test
    fun `test login with invalid credentials`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val response =
                client.post("/api/login") {
                    contentType(ContentType.Application.Json)
                    setBody(LoginRequest("admin@library.com", "wrongpassword"))
                }

            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }

    @Test
    fun `test login with non-existent email`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val response =
                client.post("/api/login") {
                    contentType(ContentType.Application.Json)
                    setBody(LoginRequest("nobody@exists.com", "any-password"))
                }

            assertEquals(HttpStatusCode.Unauthorized, response.status)
            val error = response.body<ErrorResponse>()
            assertEquals("INVALID_CREDENTIALS", error.code)
            assertEquals("Invalid credentials", error.message)
        }

    @Test
    fun `test login with malformed email`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val response =
                client.post("/api/login") {
                    contentType(ContentType.Application.Json)
                    setBody(LoginRequest("not-an-email", "admin"))
                }

            assertEquals(HttpStatusCode.BadRequest, response.status)
        }
}
