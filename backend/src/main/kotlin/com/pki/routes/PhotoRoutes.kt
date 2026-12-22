package com.pki.routes

import com.pki.dto.PhotoUploadResponse
import com.pki.model.Role
import com.pki.security.requireRole
import com.pki.services.PhotoService
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

/** Upload slika za običnog korisnika (mobilna aplikacija). Admin ima svoj upload u EquipmentRoutes. */
fun Route.photoRoutes(photoService: PhotoService) {
    authenticate("auth-jwt") {
        route("/photos") {

            // Fotografije pri vraćanju opreme
            post("/returns") {
                call.requireRole(Role.USER)
                val file = call.receivePhoto()
                val path = photoService.save("returns", file.bytes, file.contentType)
                call.respond(HttpStatusCode.Created, PhotoUploadResponse(path = path, url = "/files/$path"))
            }

            // Fotografija uz prijavu problema
            post("/issues") {
                call.requireRole(Role.USER)
                val file = call.receivePhoto()
                val path = photoService.save("issues", file.bytes, file.contentType)
                call.respond(HttpStatusCode.Created, PhotoUploadResponse(path = path, url = "/files/$path"))
            }
        }
    }
}