package com.pki.services

import com.pki.dto.NotificationDto
import com.pki.dto.toDto
import com.pki.errors.NotFoundException
import com.pki.model.Notification
import com.pki.repository.NotificationRepository
import java.time.Instant

class NotificationService(
    private val repository: NotificationRepository,
    private val now: () -> Instant = { Instant.now() },
) {

    /** Obaveštenja jednog korisnika, najnovija prva. */
    suspend fun listForUser(userId: Int): List<NotificationDto> =
        repository.findAll()
            .filter { it.userId == userId }
            .sortedByDescending { it.createdAt }
            .map { it.toDto() }

    /** Poziva se iz drugih servisa (preuzimanje, vraćanje). */
    suspend fun create(userId: Int, message: String) {
        repository.add { id -> Notification(id = id, userId = userId, message = message, createdAt = now()) }
    }

    suspend fun markRead(userId: Int, id: Int): NotificationDto =
        repository.update(id) {
            if (it.userId != userId) throw NotFoundException("Obaveštenje ne postoji.")
            it.copy(read = true)
        }.toDto()
}