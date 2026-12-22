package com.pki.routes

import com.pki.errors.ValidationException
import com.pki.model.Role
import com.pki.security.currentUserId
import com.pki.security.requireRole
import com.pki.services.NotificationService
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.notificationRoutes(service: NotificationService) {
    authenticate("auth-jwt") {
        route("/notifications") {

            get {
                call.requireRole(Role.USER)
                call.respond(service.listForUser(call.currentUserId()))
            }

            post("/{id}/read") {
                call.requireRole(Role.USER)
                val id = call.parameters["id"]?.toIntOrNull() ?: throw ValidationException("Neispravan id.")
                call.respond(service.markRead(call.currentUserId(), id))
            }
        }
    }
}