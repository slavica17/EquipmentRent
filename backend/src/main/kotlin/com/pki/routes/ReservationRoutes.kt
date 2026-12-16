package com.pki.routes

import com.pki.dto.ReservationRequest
import com.pki.dto.ReturnRequest
import com.pki.errors.ValidationException
import com.pki.model.Role
import com.pki.security.currentUserId
import com.pki.security.requireRole
import com.pki.services.ReservationService
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import com.pki.dto.ReservationState

fun Route.reservationRoutes(service: ReservationService) {
    authenticate("auth-jwt") {
        route("/reservations") {

            // Korisnik pravi rezervaciju
            post {
                call.requireRole(Role.USER)
                val request = call.receive<ReservationRequest>()
                call.respond(HttpStatusCode.Created, service.create(call.currentUserId(), request))
            }

            // Moje rezervacije i istorija
            get("/mine") {
                call.requireRole(Role.USER)
                call.respond(service.listForUser(call.currentUserId()))
            }

            // Zauzeti termini jedne opreme: /api/reservations/busy?equipmentId=1
            get("/busy") {
                val id = call.request.queryParameters["equipmentId"]?.toIntOrNull()
                    ?: throw ValidationException("Nedostaje equipmentId.")
                call.respond(service.busySlots(id))
            }

            // Admin: lista, npr. /api/reservations?equipmentId=1&status=ACTIVE
            get {
                call.requireRole(Role.ADMIN)
                val equipmentId = call.request.queryParameters["equipmentId"]?.toIntOrNull()
                val status = call.request.queryParameters["status"]?.let {
                    runCatching { ReservationState.valueOf(it) }.getOrNull()
                        ?: throw ValidationException("Nepoznat status.")
                }
                call.respond(service.listAll(equipmentId, status))
            }

            // Admin: detalji, npr. /api/reservations/2
            get("/{id}") {
                call.requireRole(Role.ADMIN)
                val id = call.parameters["id"]?.toIntOrNull() ?: throw ValidationException("Neispravan id.")
                call.respond(service.getForAdmin(id))
            }

            // Preuzimanje: POST /api/reservations/{id}/pickup
            post("/{id}/pickup") {
                call.requireRole(Role.USER)
                val id = call.parameters["id"]?.toIntOrNull() ?: throw ValidationException("Neispravan id.")
                call.respond(service.pickUp(call.currentUserId(), id))
            }

            // Vraćanje: POST /api/reservations/{id}/return   telo: {"photos": ["returns/abc.png"]}
            post("/{id}/return") {
                call.requireRole(Role.USER)
                val id = call.parameters["id"]?.toIntOrNull() ?: throw ValidationException("Neispravan id.")
                val request = call.receive<ReturnRequest>()
                call.respond(service.giveBack(call.currentUserId(), id, request.photos))
            }

        }
    }
}