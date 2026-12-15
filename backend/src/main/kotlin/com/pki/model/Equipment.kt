package com.pki.model

import kotlinx.serialization.Serializable

@Serializable
enum class EquipmentStatus { AVAILABLE, MAINTENANCE, DISABLED }

@Serializable
data class Equipment(
    val id: Int,
    val name: String,
    val type: String,
    val description: String,
    val pricePerHour: Double,
    val photo: String,       // putanja unutar uploads foldera, npr. "equipment/canon.png"
    val status: EquipmentStatus,
)