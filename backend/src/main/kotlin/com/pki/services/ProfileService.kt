package com.pki.services

import com.pki.dto.ChangePasswordRequest
import com.pki.dto.UpdateProfileRequest
import com.pki.dto.UserDto
import com.pki.dto.toDto
import com.pki.errors.ValidationException
import com.pki.repository.UserRepository
import com.pki.security.PasswordHasher
import com.pki.dto.RegisterRequest
import com.pki.errors.ConflictException
import com.pki.model.Role
import com.pki.model.User

class ProfileService(private val users: UserRepository) {

    private val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    private val phoneRegex = Regex("^[0-9+\\-/ ]{6,20}$")

    suspend fun updateProfile(userId: Int, req: UpdateProfileRequest): UserDto {
        val firstName = req.firstName.trim()
        val lastName = req.lastName.trim()
        val phone = req.phone.trim()
        val email = req.email.trim()

        if (firstName.isEmpty()) throw ValidationException("Unesite ime.")
        if (lastName.isEmpty()) throw ValidationException("Unesite prezime.")
        if (!phoneRegex.matches(phone)) throw ValidationException("Telefon nije u ispravnom formatu.")
        if (!emailRegex.matches(email)) throw ValidationException("Email nije u ispravnom formatu.")

        val updated = users.update(userId) {
            it.copy(firstName = firstName, lastName = lastName, phone = phone, email = email)
        }
        return updated.toDto()
    }

    suspend fun changePassword(userId: Int, req: ChangePasswordRequest) {
        val user = users.findById(userId) ?: throw ValidationException("Korisnik ne postoji.")

        if (!PasswordHasher.verify(req.currentPassword, user.passwordHash))
            throw ValidationException("Trenutna lozinka nije ispravna.")
        if (req.newPassword.length < 8)
            throw ValidationException("Lozinka mora imati najmanje 8 karaktera.")
        if (req.newPassword != req.confirmPassword)
            throw ValidationException("Lozinke se ne poklapaju.")

        val newHash = PasswordHasher.hash(req.newPassword)
        users.update(userId) { it.copy(passwordHash = newHash) }
    }

    /** Registracija novog korisnika (mobilna aplikacija). Uvek pravi običnog korisnika, nikad admina. */
    suspend fun register(req: RegisterRequest): UserDto {
        val firstName = req.firstName.trim()
        val lastName = req.lastName.trim()
        val email = req.email.trim()
        val phone = req.phone.trim()
        val username = req.username.trim()

        if (listOf(firstName, lastName, email, phone, username).any { it.isEmpty() } || req.password.isEmpty())
            throw ValidationException("Morate uneti obavezna polja.")
        if (!emailRegex.matches(email)) throw ValidationException("Email nije u ispravnom formatu.")
        if (!phoneRegex.matches(phone)) throw ValidationException("Telefon nije u ispravnom formatu.")
        if (username.any { it.isWhitespace() }) throw ValidationException("Korisničko ime ne sme sadržati razmake.")
        if (req.password.length < 8) throw ValidationException("Lozinka mora imati najmanje 8 karaktera.")

        val hash = PasswordHasher.hash(req.password)
        val created = users.add(
            check = { list ->
                if (list.any { it.username.equals(username, ignoreCase = true) })
                    throw ConflictException("Korisničko ime je već zauzeto.")
            },
            build = { id ->
                User(
                    id = id, username = username, passwordHash = hash,
                    firstName = firstName, lastName = lastName,
                    phone = phone, email = email, role = Role.USER,
                )
            },
        )
        return created.toDto()
    }

}