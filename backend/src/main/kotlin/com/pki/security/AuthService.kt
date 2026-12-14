package com.pki.services

import com.pki.dto.*
import com.pki.errors.*
import com.pki.model.Role
import com.pki.repository.UserRepository
import com.pki.security.JwtService
import com.pki.security.PasswordHasher

class AuthService(
    private val users: UserRepository,
    private val jwt: JwtService,
) {
    suspend fun login(request: LoginRequest): LoginResponse {
        if (request.username.isBlank() || request.password.isBlank()) {
            throw ValidationException("Unesite korisničko ime i lozinku.")
        }

        val user = users.findByUsername(request.username.trim())
        if (user == null || !PasswordHasher.verify(request.password, user.passwordHash)) {
            throw UnauthorizedException("Pogrešna lozinka ili korisničko ime.")
        }

        // Web je samo za admina, mobilna samo za korisnika
        val allowedRole = when (request.client) {
            ClientApp.WEB -> Role.ADMIN
            ClientApp.MOBILE -> Role.USER
        }
        if (user.role != allowedRole) {
            throw ForbiddenException("Ovaj nalog nije namenjen ovoj aplikaciji.")
        }

        return LoginResponse(token = jwt.createToken(user), user = user.toDto())
    }

    suspend fun getUser(id: Int): UserDto =
        users.findById(id)?.toDto() ?: throw NotFoundException("Korisnik ne postoji.")
}