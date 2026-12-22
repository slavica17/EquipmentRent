package com.pki.model

import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class Notification(
    val id: Int,
    val userId: Int,
    val message: String,
    @Serializable(with = InstantSerializer::class) val createdAt: Instant,
    val read: Boolean = false,
)