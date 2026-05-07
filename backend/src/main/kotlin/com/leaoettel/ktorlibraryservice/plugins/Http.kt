package com.leaoettel.ktorlibraryservice.plugins

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.cors.routing.CORS

fun Application.configureHttp() {
    val allowedHosts = environment.config.propertyOrNull("cors.allowedHosts")?.getList() ?: emptyList()


    install(CORS) {
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Patch)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.AccessControlAllowOrigin)
        allowNonSimpleContentTypes = true

        // Allow common headers used by Swagger UI and browsers
        allowHeader("X-Requested-With")
        allowHeader("Accept")
        allowHeader("Origin")

        if (allowedHosts.isEmpty()) {
            anyHost()
        } else {
            allowedHosts.forEach { host ->
                val cleanedHost = host.removePrefix("http://").removePrefix("https://")
                allowHost(cleanedHost, schemes = listOf("http", "https"))
            }
        }

        // Credentials handling if needed
        allowCredentials = true
    }
}
