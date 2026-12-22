package com.pki.dto

import com.pki.model.Role
import com.pki.model.User
import kotlinx.serialization.Serializable

@Serializable
enum class ClientApp { WEB, MOBILE }

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
    val client: ClientApp,
)

@Serializable
data class UserDto(
    val id: Int,
    val username: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val role: Role,
)

@Serializable
data class LoginResponse(val token: String, val user: UserDto)

@Serializable
data class ErrorResponse(val message: String)

@Serializable
data class UpdateProfileRequest(
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
)

@Serializable
data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String,
    val confirmPassword: String,
)

@Serializable
data class MessageResponse(val message: String)

@Serializable
data class RegisterRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String,
    val username: String,
    val password: String,
)

fun User.toDto() = UserDto(id, username, firstName, lastName, phone, email, role)