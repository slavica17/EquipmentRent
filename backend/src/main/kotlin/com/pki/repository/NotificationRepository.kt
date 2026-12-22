package com.pki.repository

import com.pki.errors.NotFoundException
import com.pki.model.Notification
import kotlinx.serialization.builtins.ListSerializer
import java.nio.file.Path
import java.time.Duration
import java.time.Instant
import kotlin.io.path.div

class NotificationRepository(dataDir: Path) {

    private val store = JsonFileStore(
        file = dataDir / "notifications.json",
        serializer = ListSerializer(Notification.serializer()),
        defaults = ::defaultNotifications,
    )

    suspend fun findAll(): List<Notification> = store.getAll()

    suspend fun add(build: (newId: Int) -> Notification): Notification = store.modify { list ->
        val created = build((list.maxOfOrNull { it.id } ?: 0) + 1)
        (list + created) to created
    }

    suspend fun update(id: Int, transform: (Notification) -> Notification): Notification = store.modify { list ->
        val old = list.find { it.id == id } ?: throw NotFoundException("Obaveštenje ne postoji.")
        val updated = transform(old)
        list.map { if (it.id == id) updated else it } to updated
    }

    private fun defaultNotifications(): List<Notification> {
        val now = Instant.now()
        return listOf(
            Notification(
                id = 1, userId = 2,
                message = "Iznajmljivanje završeno. Uspešno ste vratili opremu: Kamera Canon. Ukupna cena 1.000 RSD.",
                createdAt = now.minus(Duration.ofHours(24)),
                read = true,
            ),
            Notification(
                id = 2, userId = 2,
                message = "Započeto iznajmljivanje: Laptop Lenovo.\nKonačan iznos za uplatu dobićete na kraju.",
                createdAt = now.minus(Duration.ofMinutes(30)),
            ),
        )
    }
}