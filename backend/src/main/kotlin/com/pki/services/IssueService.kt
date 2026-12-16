package com.pki.services

import com.pki.dto.IssueDto
import com.pki.dto.ReservationUserDto
import com.pki.errors.ConflictException
import com.pki.errors.NotFoundException
import com.pki.model.Issue
import com.pki.model.IssueDecision
import com.pki.model.IssueStatus
import com.pki.model.EquipmentStatus
import com.pki.model.ReservationStatus
import com.pki.repository.EquipmentRepository
import com.pki.repository.IssueRepository
import com.pki.repository.ReservationRepository
import com.pki.repository.UserRepository
import java.time.Instant

class IssueService(
    private val issues: IssueRepository,
    private val reservations: ReservationRepository,
    private val equipment: EquipmentRepository,
    private val users: UserRepository,
    private val now: () -> Instant = { Instant.now() },
) {

    /** Sve prijave: nove prve, pa najnovije. */
    suspend fun listAll(): List<IssueDto> =
        issues.findAll()
            .sortedWith(compareBy<Issue> { it.status != IssueStatus.NEW }.thenByDescending { it.createdAt })
            .mapNotNull { toDto(it) }

    suspend fun get(id: Int): IssueDto {
        val issue = issues.findById(id) ?: throw NotFoundException("Prijava ne postoji.")
        return toDto(issue) ?: throw NotFoundException("Oprema ne postoji.")
    }

    /** Admin donosi odluku. Prijava postaje "Obrađena", a oprema po potrebi menja status. */
    suspend fun decide(id: Int, decision: IssueDecision): IssueDto {
        val issue = issues.findById(id) ?: throw NotFoundException("Prijava ne postoji.")
        if (issue.status == IssueStatus.PROCESSED)
            throw ConflictException("Prijava je već obrađena.")

        if (decision != IssueDecision.NO_CHANGE) {
            val rented = reservations.findAll().any {
                it.equipmentId == issue.equipmentId && it.status == ReservationStatus.ACTIVE
            }
            if (rented)
                throw ConflictException("Oprema je trenutno iznajmljena, pa se njen status ne može promeniti.")

            val newStatus =
                if (decision == IssueDecision.MAINTENANCE) EquipmentStatus.MAINTENANCE else EquipmentStatus.DISABLED
            equipment.update(issue.equipmentId) { it.copy(status = newStatus) }
        }

        issues.update(id) {
            if (it.status != IssueStatus.NEW) throw ConflictException("Prijava je već obrađena.")
            it.copy(status = IssueStatus.PROCESSED, decision = decision, processedAt = now())
        }
        return get(id)
    }

    private suspend fun toDto(issue: Issue): IssueDto? {
        val eq = equipment.findById(issue.equipmentId) ?: return null
        val user = users.findById(issue.userId)
        val lastReturnPhotos = reservations.findAll()
            .filter { it.equipmentId == issue.equipmentId && it.status == ReservationStatus.FINISHED && it.returnedAt != null }
            .maxByOrNull { it.returnedAt!! }
            ?.returnPhotos.orEmpty()

        return IssueDto(
            id = issue.id,
            equipmentId = eq.id,
            equipmentName = eq.name,
            equipmentPhotoUrl = "/files/${eq.photo}",
            description = issue.description,
            photoUrl = "/files/${issue.photo}",
            createdAt = issue.createdAt.toString(),
            status = issue.status,
            decision = issue.decision,
            user = user?.let { ReservationUserDto(it.id, it.firstName, it.lastName, it.email, it.phone) },
            lastReturnPhotoUrls = lastReturnPhotos.map { "/files/$it" },
        )
    }
}