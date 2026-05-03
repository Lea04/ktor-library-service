package com.leaoettel.ktorlibraryservice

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
            config = MapApplicationConfig(
                "jwt.secret" to "secret",
                "jwt.issuer" to "http://0.0.0.0:8080",
                "jwt.audience" to "http://0.0.0.0:8080",
                "jwt.realm" to "api",
                "storage.driverClassName" to "org.h2.Driver",
                "storage.jdbcUrl" to "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
                "storage.username" to "sa",
                "storage.password" to "",
                "cors.allowedHosts" to "localhost,localhost:5173"
            )
        }
        application {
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
            config = MapApplicationConfig(
                "jwt.secret" to "secret",
                "jwt.issuer" to "http://0.0.0.0:8080",
                "jwt.audience" to "http://0.0.0.0:8080",
                "jwt.realm" to "api",
                "storage.driverClassName" to "org.h2.Driver",
                "storage.jdbcUrl" to "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
                "storage.username" to "sa",
                "storage.password" to "",
                "cors.allowedHosts" to "localhost:5173"
            )
        }
        application {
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
