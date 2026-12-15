package com.pki.dto

import com.pki.model.Equipment
import com.pki.model.EquipmentStatus
import kotlinx.serialization.Serializable

@Serializable
data class PhotoUploadResponse(val path: String, val url: String)

/** Ono što server šalje klijentu. */
@Serializable
data class EquipmentDto(
    val id: Int,
    val name: String,
    val type: String,
    val description: String,
    val pricePerHour: Double,
    val photoUrl: String,
    val status: EquipmentStatus,
)

/** Ono što klijent šalje pri dodavanju ili izmeni opreme. */
@Serializable
data class EquipmentRequest(
    val name: String,
    val type: String,
    val description: String,
    val pricePerHour: Double,
    val photo: String,
    val status: EquipmentStatus,
)

fun Equipment.toDto() = EquipmentDto(
    id = id,
    name = name,
    type = type,
    description = description,
    pricePerHour = pricePerHour,
    photoUrl = "/files/$photo",
    status = status,
)