package com.pki.routes

import com.pki.dto.ChangePasswordRequest
import com.pki.dto.LoginRequest
import com.pki.dto.MessageResponse
import com.pki.dto.UpdateProfileRequest
import com.pki.security.currentUserId
import com.pki.services.AuthService
import com.pki.services.ProfileService
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import com.pki.dto.RegisterRequest
import io.ktor.http.HttpStatusCode

fun Route.authRoutes(authService: AuthService, profileService: ProfileService) {
    post("/auth/login") {
        val request = call.receive<LoginRequest>()
        call.respond(authService.login(request))
    }

    post("/auth/register") {
        val request = call.receive<RegisterRequest>()
        call.respond(HttpStatusCode.Created, profileService.register(request))
    }

    authenticate("auth-jwt") {
        get("/me") {
            call.respond(authService.getUser(call.currentUserId()))
        }

        put("/me/profile") {
            val request = call.receive<UpdateProfileRequest>()
            call.respond(profileService.updateProfile(call.currentUserId(), request))
        }

        post("/me/password") {
            val request = call.receive<ChangePasswordRequest>()
            profileService.changePassword(call.currentUserId(), request)
            call.respond(MessageResponse("Lozinka je promenjena."))
        }
    }
}