package com.pki

import com.pki.plugins.configureSecurity
import com.pki.plugins.configureSerialization
import com.pki.plugins.configureStatusPages
import com.pki.repository.UserRepository
import com.pki.security.JwtService
import com.pki.services.AuthService
import io.ktor.server.application.*
import kotlin.io.path.Path

fun Application.module() {
    val config = environment.config
    val dataDir = Path(config.property("pki.dataDir").getString())

    // repozitorijumi (podaci)
    val userRepository = UserRepository(dataDir)

    // sigurnost
    val jwtService = JwtService(
        secret = config.property("pki.jwt.secret").getString(),
        issuer = "pki-server",
        audience = "pki-clients",
    )

    // servisi (logika)
    val authService = AuthService(userRepository, jwtService)

    // plugini i rute
    configureSerialization()
    configureStatusPages()
    configureSecurity(jwtService)
    configureRouting(authService)

    log.info("Podaci se čuvaju u: ${dataDir.toAbsolutePath()}")
}