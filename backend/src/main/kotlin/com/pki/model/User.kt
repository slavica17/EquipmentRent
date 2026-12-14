package com.pki.model

import kotlinx.serialization.Serializable

@Serializable
enum class Role { USER, ADMIN }

@Serializable
data class User(
    val id: Int,
    val username: String,
    val passwordHash: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val role: Role,
)