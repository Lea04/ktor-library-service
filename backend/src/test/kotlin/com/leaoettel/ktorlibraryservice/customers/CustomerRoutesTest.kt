package com.leaoettel.ktorlibraryservice.customers

import com.leaoettel.ktorlibraryservice.auth.LoginRequest
import com.leaoettel.ktorlibraryservice.createCustomer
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

class CustomerRoutesTest {
    @Test
    fun `test all customer routes require auth`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()

            val responses =
                listOf(
                    client.get("/api/customers"),
                    client.post("/api/customers"),
                    client.get("/api/customers/1"),
                    client.put("/api/customers/1"),
                    client.delete("/api/customers/1"),
                )

            responses.forEach { response ->
                assertEquals(HttpStatusCode.Unauthorized, response.status)
            }
        }

    @Test
    fun `test get all customers`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.get("/api/customers") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }

            assertEquals(HttpStatusCode.OK, response.status, "GET /api/customers should return OK")

            val customers = response.body<List<CustomerResponse>>()
            // Check for specific content instead of exact size
            assertTrue(customers.any { it.email == "admin@library.com" && it.name == "Admin" }, "Admin user should be in the list")

            // Create another customer and check if list grows
            client.createCustomer(token, name = "List User", email = "list@user.com")
            val response2 =
                client.get("/api/customers") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            val customers2 = response2.body<List<CustomerResponse>>()
            assertTrue(customers2.any { it.email == "list@user.com" }, "Newly created user should be in the list")
        }

    @Test
    fun `test get customer by id success`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.get("/api/customers/1") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }

            assertEquals(HttpStatusCode.OK, response.status, "Admin customer should be found by ID 1")
            val customer = response.body<CustomerResponse>()
            assertEquals(CustomerResponse(1, "Admin", "admin@library.com"), customer, "Customer data should match")
        }

    @Test
    fun `test get customer by id not found`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.get("/api/customers/999") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }

            assertEquals(HttpStatusCode.NotFound, response.status, "Customer with ID 999 should not exist")
        }

    @Test
    fun `test create customer success`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.post("/api/customers") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateCustomerRequest("New User", "new@user.com", "password"))
                }

            assertEquals(HttpStatusCode.Created, response.status, "New customer should be created")
            val created = response.body<CustomerResponse>()
            assertEquals(created, CustomerResponse(2, "New User", "new@user.com"), "Customer data should match")
        }

    @Test
    fun `test get all customers with pagination`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            // Create 10 more customers (11 total with admin)
            for (i in 1..10) {
                client.createCustomer(token, name = "User $i", email = "user$i@test.com")
            }

            // Page 1, size 5
            val response1 =
                client.get("/api/customers?page=1&size=5") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            val customers1 = response1.body<List<CustomerResponse>>()
            assertEquals(5, customers1.size)

            // Page 2, size 5
            val response2 =
                client.get("/api/customers?page=2&size=5") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            val customers2 = response2.body<List<CustomerResponse>>()
            assertEquals(5, customers2.size)

            // Different users
            val ids1 = customers1.map { it.id }.toSet()
            val ids2 = customers2.map { it.id }.toSet()
            assertTrue(ids1.intersect(ids2).isEmpty(), "Pages should have different customers")
        }

    @Test
    fun `test get all customers with filtering`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            client.createCustomer(token, name = "Specific Name", email = "specific@test.com")
            client.createCustomer(token, name = "Other One", email = "other@test.com")

            // Filter by name (case-insensitive test)
            val responseName =
                client.get("/api/customers?name=specific") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            val filteredName = responseName.body<List<CustomerResponse>>()
            assertTrue(filteredName.all { it.name.contains("Specific") })
            assertFalse(filteredName.any { it.name == "Other One" })

            // Filter by email (case-insensitive test)
            val responseEmail =
                client.get("/api/customers?email=SPECIFIC@test.com") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            val filteredEmail = responseEmail.body<List<CustomerResponse>>()
            assertEquals(1, filteredEmail.size)
            assertEquals("specific@test.com", filteredEmail[0].email)
        }

    @Test
    fun `test customers pagination validation`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.get("/api/customers?page=0&size=10") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            assertEquals(HttpStatusCode.BadRequest, response.status)
            val error1 = response.body<ErrorResponse>()
            assertEquals("INVALID_PARAMETERS", error1.code)
            assertEquals("Page must be greater than or equal to 1", error1.message)

            val response2 =
                client.get("/api/customers?page=1&size=101") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            assertEquals(HttpStatusCode.BadRequest, response2.status)
            val error2 = response2.body<ErrorResponse>()
            assertEquals("INVALID_PARAMETERS", error2.code)
            assertEquals("Size must be between 1 and 100", error2.message)
        }

    @Test
    fun `test create customer with normalization`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.post("/api/customers") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateCustomerRequest(" Normal User ", "NORMAL@USER.COM", "password"))
                }

            assertEquals(HttpStatusCode.Created, response.status)
            val created = response.body<CustomerResponse>()
            assertEquals("normal@user.com", created.email, "Email should be lowercase and trimmed")

            // Try to create again with different casing - should fail
            val response2 =
                client.post("/api/customers") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateCustomerRequest("Another", "normal@user.com", "password"))
                }
            assertEquals(HttpStatusCode.Conflict, response2.status)
        }

    @Test
    fun `test create customer validation error`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.post("/api/customers") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateCustomerRequest("Bad User", "invalid-email", "password"))
                }

            assertEquals(HttpStatusCode.BadRequest, response.status, "Invalid email should return BadRequest")
        }

    @Test
    fun `test create customer already exists`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            // Admin already exists with this email
            val response =
                client.post("/api/customers") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(CreateCustomerRequest("Duplicate Admin", "admin@library.com", "admin"))
                }

            assertEquals(HttpStatusCode.Conflict, response.status, "Email already in use should return Conflict")
        }

    @Test
    fun `test update customer email success`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            // Create test user
            val testUser = client.createCustomer(token, name = "Email User", email = "old@mail.com")

            // Update email to a free address
            val response =
                client.put("/api/customers/${testUser.id}") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(UpdateCustomerRequest(name = null, email = "updated@mail.com"))
                }

            assertEquals(HttpStatusCode.OK, response.status, "Updating customer email should be successful")
            val updated = response.body<CustomerResponse>()
            assertEquals(CustomerResponse(testUser.id, "Email User", "updated@mail.com"), updated, "Email should match")
        }

    @Test
    fun `test update customer email already exists fail`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            // Create test user
            val testUser = client.createCustomer(token, name = "User B", email = "user-b@test.com")

            // Attempt to update email to one that is already taken (admin)
            val response =
                client.put("/api/customers/${testUser.id}") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(UpdateCustomerRequest(name = null, email = "admin@library.com"))
                }

            assertEquals(HttpStatusCode.Conflict, response.status, "Should return 409 Conflict if email is already taken")

            // Verify database state remains unchanged
            val check =
                client.get("/api/customers/${testUser.id}") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            assertEquals("user-b@test.com", check.body<CustomerResponse>().email, "Email should NOT have changed")
        }

    @Test
    fun `test update customer with blank name should fail`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.put("/api/customers/1") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(UpdateCustomerRequest("", email = "neue-mail@test.com"))
                }
            val error = response.body<ErrorResponse>()
            assertEquals(HttpStatusCode.BadRequest, response.status, "Server should reject blank name")
            assertTrue(error.message.contains("Name cannot be blank"), "Error message should match")

            // Verify database state remains unchanged
            val checkResponse =
                client.get("/api/customers/1") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            val currentCustomer = checkResponse.body<CustomerResponse>()
            assertEquals("Admin", currentCustomer.name, "Name should still be 'Admin'")
        }

    @Test
    fun `test update customer password success`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            // Create dedicated user for password check to avoid locking out admin
            val testUser = client.createCustomer(token, name = "Pw User", email = "pw@test.com", password = "oldPassword")

            val updateResponse =
                client.put("/api/customers/${testUser.id}") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(UpdateCustomerRequest(null, null, "newPassword"))
                }
            assertEquals(HttpStatusCode.OK, updateResponse.status, "Password update should be successful")

            // Login with OLD password should fail
            val oldLoginResponse =
                client.post("/api/login") {
                    contentType(ContentType.Application.Json)
                    setBody(LoginRequest("pw@test.com", "oldPassword"))
                }
            assertEquals(HttpStatusCode.Unauthorized, oldLoginResponse.status, "Login with old password should fail")

            // Login with NEW password should succeed
            val newLoginResponse =
                client.post("/api/login") {
                    contentType(ContentType.Application.Json)
                    setBody(LoginRequest("pw@test.com", "newPassword"))
                }
            assertEquals(HttpStatusCode.OK, newLoginResponse.status, "Login with new password should succeed")
        }

    @Test
    fun `test update customer not found`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.put("/api/customers/999") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(UpdateCustomerRequest("Non-existent", "none@exist.com"))
                }

            assertEquals(HttpStatusCode.NotFound, response.status, "Updating non-existent customer should return NotFound")
        }

    @Test
    fun `test delete customer success`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val newUser = client.createCustomer(token, name = "To Delete", email = "delete@me.com")

            val deleteResponse =
                client.delete("/api/customers/${newUser.id}") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }

            assertEquals(HttpStatusCode.NoContent, deleteResponse.status, "Customer should be deleted")
        }

    @Test
    fun `test delete customer not found`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.delete("/api/customers/999") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }

            assertEquals(HttpStatusCode.NotFound, response.status, "Deleting non-existent customer should return NotFound")
        }

    @Test
    fun `test get customer by invalid id format`() =
        testApplication {
            setupTestEnvironment()
            val client = createTestClient()
            val token = client.loginAndGetToken()

            val response =
                client.get("/api/customers/abc") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }

            assertEquals(HttpStatusCode.BadRequest, response.status, "Invalid ID format should return BadRequest")
            val error = response.body<ErrorResponse>()
            assertEquals("INVALID_ID", error.code)
            assertEquals("ID must be a number", error.message, "Error message should match")
        }
}
