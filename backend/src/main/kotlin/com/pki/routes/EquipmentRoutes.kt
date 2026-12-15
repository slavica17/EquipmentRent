package com.pki.routes

import com.pki.dto.EquipmentRequest
import com.pki.dto.PhotoUploadResponse
import com.pki.errors.ValidationException
import com.pki.model.Role
import com.pki.security.currentRole
import com.pki.security.requireRole
import com.pki.services.EquipmentService
import com.pki.services.PhotoService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.equipmentRoutes(equipmentService: EquipmentService, photoService: PhotoService) {
    authenticate("auth-jwt") {
        route("/equipment") {

            get {
                val onlyAvailable = call.currentRole() != Role.ADMIN
                call.respond(equipmentService.list(onlyAvailable))
            }

            get("/types") {
                call.respond(EquipmentService.TYPES)
            }

            get("/{id}") {
                call.respond(equipmentService.get(call.equipmentId()))
            }

            post {
                call.requireRole(Role.ADMIN)
                val request = call.receive<EquipmentRequest>()
                call.respond(HttpStatusCode.Created, equipmentService.create(request))
            }

            put("/{id}") {
                call.requireRole(Role.ADMIN)
                val request = call.receive<EquipmentRequest>()
                call.respond(equipmentService.update(call.equipmentId(), request))
            }

            post("/photo") {
                call.requireRole(Role.ADMIN)
                val file = call.receivePhoto()
                val path = photoService.save("equipment", file.bytes, file.contentType)
                call.respond(HttpStatusCode.Created, PhotoUploadResponse(path = path, url = "/files/$path"))
            }
        }
    }
}

private fun ApplicationCall.equipmentId(): Int =
    parameters["id"]?.toIntOrNull() ?: throw ValidationException("Neispravan identifikator opreme.")