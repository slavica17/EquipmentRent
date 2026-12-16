package com.pki.routes

import com.pki.dto.IssueDecisionRequest
import com.pki.errors.ValidationException
import com.pki.model.Role
import com.pki.security.requireRole
import com.pki.services.IssueService
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.issueRoutes(service: IssueService) {
    authenticate("auth-jwt") {
        route("/issues") {

            get {
                call.requireRole(Role.ADMIN)
                call.respond(service.listAll())
            }

            get("/{id}") {
                call.requireRole(Role.ADMIN)
                val id = call.parameters["id"]?.toIntOrNull() ?: throw ValidationException("Neispravan id.")
                call.respond(service.get(id))
            }

            post("/{id}/decision") {
                call.requireRole(Role.ADMIN)
                val id = call.parameters["id"]?.toIntOrNull() ?: throw ValidationException("Neispravan id.")
                val request = call.receive<IssueDecisionRequest>()
                call.respond(service.decide(id, request.decision))
            }
        }
    }
}