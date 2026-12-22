package com.pki.dto

import com.pki.model.Notification
import kotlinx.serialization.Serializable

@Serializable
data class NotificationDto(
    val id: Int,
    val message: String,
    val createdAt: String,
    val read: Boolean,
)

fun Notification.toDto() = NotificationDto(id, message, createdAt.toString(), read)