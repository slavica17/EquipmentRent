package com.pki.plugins

import com.pki.dto.ErrorResponse
import com.pki.errors.AppException
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<AppException> { call, e ->
            call.respond(e.status, ErrorResponse(e.message ?: "Greška."))
        }
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("Neispravan zahtev."))
        }
        exception<Throwable> { call, e ->
            call.application.log.error("Neočekivana greška", e)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Došlo je do greške na serveru."))
        }
    }
}