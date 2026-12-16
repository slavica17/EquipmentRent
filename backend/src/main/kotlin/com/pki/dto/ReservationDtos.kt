package com.pki.dto

import kotlinx.serialization.Serializable

/** Ono što klijent vidi. EXPIRED postoji samo ovde (računa se pri čitanju). */
enum class ReservationState { RESERVED, ACTIVE, FINISHED, EXPIRED }

@Serializable
data class ReservationRequest(
    val equipmentId: Int,
    val startAt: String,   // npr. "2026-12-20T10:30:00Z"
    val endAt: String,
)

@Serializable
data class ReservationDto(
    val id: Int,
    val userId: Int,
    val equipmentId: Int,
    val equipmentName: String,
    val equipmentPhotoUrl: String,
    val startAt: String,
    val endAt: String,
    val pricePerHour: Double,
    val status: ReservationState,
    val pickedUpAt: String?,
    val returnedAt: String?,
    val returnPhotoUrls: List<String>,
    val totalPrice: Double?,
    val user: ReservationUserDto?,   // popunjeno samo za admina
)

@Serializable
data class ReturnRequest(val photos: List<String>)   // putanje vraćene iz upload-a, npr. "returns/abc.png"

@Serializable
data class ReservationUserDto(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String,
)

@Serializable
data class BusySlotDto(val startAt: String, val endAt: String)