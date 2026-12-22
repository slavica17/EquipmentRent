package com.pki.repository

import com.pki.errors.NotFoundException
import com.pki.model.Issue
import com.pki.model.IssueDecision
import com.pki.model.IssueStatus
import kotlinx.serialization.builtins.ListSerializer
import java.nio.file.Path
import java.time.Duration
import java.time.Instant
import kotlin.io.path.div

class IssueRepository(dataDir: Path) {

    private val store = JsonFileStore(
        file = dataDir / "issues.json",
        serializer = ListSerializer(Issue.serializer()),
        defaults = ::defaultIssues,
    )

    suspend fun findAll(): List<Issue> = store.getAll()

    suspend fun findById(id: Int): Issue? =
        store.getAll().find { it.id == id }

    suspend fun add(build: (newId: Int) -> Issue): Issue = store.modify { list ->
        val created = build((list.maxOfOrNull { it.id } ?: 0) + 1)
        (list + created) to created
    }

    suspend fun update(id: Int, transform: (Issue) -> Issue): Issue = store.modify { list ->
        val old = list.find { it.id == id } ?: throw NotFoundException("Prijava ne postoji.")
        val updated = transform(old)
        list.map { if (it.id == id) updated else it } to updated
    }

    /** Demo podaci (samo kad issues.json još ne postoji). */
    private fun defaultIssues(): List<Issue> {
        val now = Instant.now()
        return listOf(
            // nova prijava za Kameru Canon (tokom rezervacije 1)
            Issue(
                id = 1, userId = 2, reservationId = 1, equipmentId = 1,
                description = "Kamera se ne uključuje, iako je baterija puna.",
                photo = "issues/battery.png",
                createdAt = now.minus(Duration.ofHours(25)),
            ),
            // obrađena prijava za Laptop Lenovo (tokom aktivne rezervacije 2)
            Issue(
                id = 2, userId = 2, reservationId = 2, equipmentId = 2,
                description = "Ne radi kamera na laptopu.",
                photo = "issues/battery.png",
                createdAt = now.minus(Duration.ofMinutes(15)),
                status = IssueStatus.PROCESSED,
                decision = IssueDecision.NO_CHANGE,
                processedAt = now.minus(Duration.ofMinutes(5)),
            ),
        )
    }
}