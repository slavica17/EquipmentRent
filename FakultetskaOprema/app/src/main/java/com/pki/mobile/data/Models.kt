package com.pki.mobile.data

data class Equipment(
    val id: Int,
    val name: String,
    val type: String,
    val description: String,
    val pricePerHour: Double,
    val photoUrl: String,
    val status: String,
)

data class BusySlot(val startAt: java.time.Instant, val endAt: java.time.Instant)

enum class ReservationState { RESERVED, ACTIVE, FINISHED, EXPIRED }

data class Reservation(
    val id: Int,
    val equipmentId: Int,
    val equipmentName: String,
    val equipmentPhotoUrl: String,
    val startAt: java.time.Instant,
    val endAt: java.time.Instant,
    val pricePerHour: Double,
    val status: ReservationState,
    val pickedUpAt: java.time.Instant?,
    val returnedAt: java.time.Instant?,
    val returnPhotoUrls: List<String>,
    val totalPrice: Double?,
)

data class AppNotification(
    val id: Int,
    val message: String,
    val createdAt: java.time.Instant,
    val read: Boolean,
)

data class User(
    val username: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
)