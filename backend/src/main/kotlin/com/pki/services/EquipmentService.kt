package com.pki.services

import com.pki.dto.EquipmentDto
import com.pki.dto.EquipmentRequest
import com.pki.dto.toDto
import com.pki.errors.NotFoundException
import com.pki.errors.ValidationException
import com.pki.model.Equipment
import com.pki.model.EquipmentStatus
import com.pki.repository.EquipmentRepository
import kotlin.math.round

class EquipmentService(
    private val repository: EquipmentRepository,
    private val photos: PhotoService,
) {
    companion object {
        val TYPES = listOf("Kamera", "Laptop", "Mikrofon", "Pločica", "Ostalo")
    }

    /** Korisnik vidi samo dostupnu opremu, administrator svu. */
    suspend fun list(onlyAvailable: Boolean): List<EquipmentDto> =
        repository.findAll()
            .filter { !onlyAvailable || it.status == EquipmentStatus.AVAILABLE }
            .sortedBy { it.id }
            .map { it.toDto() }

    suspend fun get(id: Int): EquipmentDto =
        (repository.findById(id) ?: throw NotFoundException("Oprema ne postoji.")).toDto()

    suspend fun create(request: EquipmentRequest): EquipmentDto {
        validate(request)
        return repository.add { newId -> request.toEquipment(newId) }.toDto()
    }

    suspend fun update(id: Int, request: EquipmentRequest): EquipmentDto {
        validate(request)
        return repository.update(id) { old -> request.toEquipment(old.id) }.toDto()
    }

    private fun validate(request: EquipmentRequest) {
        if (request.name.isBlank()) throw ValidationException("Unesite naziv opreme.")
        if (request.type !in TYPES) throw ValidationException("Izaberite tip opreme.")
        if (request.description.isBlank()) throw ValidationException("Unesite opis opreme.")
        if (!request.pricePerHour.isFinite() || request.pricePerHour <= 0) {
            throw ValidationException("Cena po satu mora biti pozitivan broj.")
        }
        if (request.photo.isBlank()) throw ValidationException("Dodajte fotografiju opreme.")
        if (!photos.exists(request.photo)) {
            throw ValidationException("Fotografija nije pronađena. Otpremite je ponovo.")
        }
    }

    private fun EquipmentRequest.toEquipment(id: Int) = Equipment(
        id = id,
        name = name.trim(),
        type = type,
        description = description.trim(),
        pricePerHour = round(pricePerHour * 100) / 100,
        photo = photo,
        status = status,
    )
}