package com.leaoettel.ktorlibraryservice

import com.leaoettel.ktorlibraryservice.plugins.configureDatabases
import com.leaoettel.ktorlibraryservice.plugins.configureHttp
import com.leaoettel.ktorlibraryservice.plugins.configureRouting
import com.leaoettel.ktorlibraryservice.plugins.configureSerialization
import com.leaoettel.ktorlibraryservice.plugins.configureStatusPages
import com.leaoettel.ktorlibraryservice.plugins.configureValidation
import io.ktor.client.request.header
import io.ktor.client.request.options
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class CorsTest {
    @Test
    fun testCorsHeadersForAllowedOrigin() = testApplication {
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
                put("cors.allowedHosts", "localhost,localhost:5173")
            }
        }
        application {
            configureDatabases()
            configureHttp()
            configureSerialization()
            configureValidation()
            configureStatusPages()
            configureRouting()
        }

        val response = client.options("/api/books") {
            header(HttpHeaders.Origin, "http://localhost")
            header(HttpHeaders.AccessControlRequestMethod, "GET")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("http://localhost", response.headers[HttpHeaders.AccessControlAllowOrigin])
    }

    @Test
    fun testCorsHeadersForDisallowedOrigin() = testApplication {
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
                put("cors.allowedHosts", "localhost:5173")
            }
        }
        application {
            configureDatabases()
            configureHttp()
            configureSerialization()
            configureValidation()
            configureStatusPages()
            configureRouting()
        }

        val response = client.options("/api/books") {
            header(HttpHeaders.Origin, "http://malicious.com")
            header(HttpHeaders.AccessControlRequestMethod, "GET")
        }

        // Ktor CORS plugin returns 403 Forbidden for disallowed origins
        assertEquals(HttpStatusCode.Forbidden, response.status)
    }
}
