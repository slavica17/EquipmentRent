package com.pki

import com.pki.routes.authRoutes
import com.pki.services.AuthService
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String)

fun Application.configureRouting(authService: AuthService) {
    routing {
        route("/api") {
            get("/health") {
                call.respond(HealthResponse("ok"))
            }
            authRoutes(authService)
        }
    }
}