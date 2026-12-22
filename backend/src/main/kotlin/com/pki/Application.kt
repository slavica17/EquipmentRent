package com.pki

import com.pki.plugins.configureSecurity
import com.pki.plugins.configureSerialization
import com.pki.plugins.configureStatusPages
import com.pki.repository.EquipmentRepository
import com.pki.repository.IssueRepository
import com.pki.repository.ReservationRepository
import com.pki.repository.UserRepository
import com.pki.security.JwtService
import com.pki.services.AuthService
import com.pki.services.EquipmentService
import com.pki.services.IssueService
import com.pki.services.PhotoService
import com.pki.services.ReservationService
import com.pki.services.ProfileService
import io.ktor.server.application.*
import kotlin.io.path.Path
import kotlin.io.path.div
import com.pki.repository.NotificationRepository
import com.pki.services.NotificationService

fun Application.module() {
    val config = environment.config
    val dataDir = Path(config.property("pki.dataDir").getString())
    val uploadsDir = dataDir / "uploads"

    // repozitorijumi (podaci)
    val userRepository = UserRepository(dataDir)
    val equipmentRepository = EquipmentRepository(dataDir)
    val reservationRepository = ReservationRepository(dataDir)
    val issueRepository = IssueRepository(dataDir)
    val notificationRepository = NotificationRepository(dataDir)

    // sigurnost
    val jwtService = JwtService(
        secret = config.property("pki.jwt.secret").getString(),
        issuer = "pki-server",
        audience = "pki-clients",
    )

    // servisi (logika)
    val photoService = PhotoService(uploadsDir)
    val authService = AuthService(userRepository, jwtService)
    val equipmentService = EquipmentService(equipmentRepository, photoService, reservationRepository)
    val profileService = ProfileService(userRepository)
    val notificationService = NotificationService(notificationRepository)
    val reservationService = ReservationService(
        reservationRepository, equipmentRepository, userRepository, photoService, notificationService,
    )
    val issueService = IssueService(issueRepository, reservationRepository, equipmentRepository, userRepository, photoService)

    // plugini i rute
    configureSerialization()
    configureStatusPages()
    configureSecurity(jwtService)
    configureRouting(
        authService, profileService, equipmentService, photoService, uploadsDir,
        reservationService, issueService, notificationService,
    )
    log.info("Podaci se čuvaju u: ${dataDir.toAbsolutePath()}")
}