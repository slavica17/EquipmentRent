package com.pki.routes

import com.pki.dto.LoginRequest
import com.pki.security.currentUserId
import com.pki.services.AuthService
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes(authService: AuthService) {
    post("/auth/login") {
        val request = call.receive<LoginRequest>()
        call.respond(authService.login(request))
    }

    authenticate("auth-jwt") {
        get("/me") {
            call.respond(authService.getUser(call.currentUserId()))
        }
    }
}