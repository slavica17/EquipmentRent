package com.pki

import com.pki.routes.authRoutes
import com.pki.routes.equipmentRoutes
import com.pki.routes.issueRoutes
import com.pki.routes.reservationRoutes
import com.pki.services.AuthService
import com.pki.services.EquipmentService
import com.pki.services.IssueService
import com.pki.services.PhotoService
import com.pki.services.ProfileService
import com.pki.services.ReservationService
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.nio.file.Path

@Serializable
data class HealthResponse(val status: String)

fun Application.configureRouting(
    authService: AuthService,
    profileService: ProfileService,
    equipmentService: EquipmentService,
    photoService: PhotoService,
    uploadsDir: Path,
    reservationService: ReservationService,
    issueService: IssueService,
) {
    routing {
        staticFiles("/files", uploadsDir.toFile())

        route("/api") {
            get("/health") {
                call.respond(HealthResponse("ok"))
            }
            authRoutes(authService, profileService)
            equipmentRoutes(equipmentService, photoService)
            reservationRoutes(reservationService)
            issueRoutes(issueService)
        }
    }
}