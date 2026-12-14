package com.pki.security

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import com.pki.model.User
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import java.util.Date

class JwtService(secret: String, private val issuer: String, private val audience: String) {
    private val algorithm = Algorithm.HMAC256(secret)

    val verifier: JWTVerifier = JWT.require(algorithm)
        .withIssuer(issuer)
        .withAudience(audience)
        .build()

    fun createToken(user: User): String = JWT.create()
        .withIssuer(issuer)
        .withAudience(audience)
        .withClaim("userId", user.id)
        .withClaim("role", user.role.name)
        .withExpiresAt(Date(System.currentTimeMillis() + 12 * 60 * 60 * 1000)) // 12h
        .sign(algorithm)
}

/** Id prijavljenog korisnika iz tokena (koristi se samo u zaštićenim rutama). */
fun ApplicationCall.currentUserId(): Int =
    principal<JWTPrincipal>()!!.payload.getClaim("userId").asInt()