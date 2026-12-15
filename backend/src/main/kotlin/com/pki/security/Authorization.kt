package com.pki.security

import com.pki.errors.ForbiddenException
import com.pki.model.Role
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*

fun ApplicationCall.currentRole(): Role =
    Role.valueOf(principal<JWTPrincipal>()!!.payload.getClaim("role").asString())

/** Baca grešku 403 ako prijavljeni korisnik nema traženu ulogu. */
fun ApplicationCall.requireRole(role: Role) {
    if (currentRole() != role) {
        throw ForbiddenException("Nemate ovlašćenje za ovu akciju.")
    }
}