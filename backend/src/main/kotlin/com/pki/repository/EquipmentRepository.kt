package com.pki.repository

import com.pki.errors.NotFoundException
import com.pki.model.Equipment
import com.pki.model.EquipmentStatus
import kotlinx.serialization.builtins.ListSerializer
import java.nio.file.Path
import kotlin.io.path.div

class EquipmentRepository(dataDir: Path) {

    private val store = JsonFileStore(
        file = dataDir / "equipment.json",
        serializer = ListSerializer(Equipment.serializer()),
        defaults = ::defaultEquipment,
    )

    suspend fun findAll(): List<Equipment> = store.getAll()

    suspend fun findById(id: Int): Equipment? =
        store.getAll().find { it.id == id }

    /** Dodaje novu opremu. Id se dodeljuje unutar zaključanog bloka, pa nema duplikata. */
    suspend fun add(build: (newId: Int) -> Equipment): Equipment = store.modify { list ->
        val created = build((list.maxOfOrNull { it.id } ?: 0) + 1)
        (list + created) to created
    }

    /** Menja jednu opremu. [transform] dobija staru verziju i vraća novu. */
    suspend fun update(id: Int, transform: (Equipment) -> Equipment): Equipment = store.modify { list ->
        val old = list.find { it.id == id } ?: throw NotFoundException("Oprema ne postoji.")
        val updated = transform(old)
        list.map { if (it.id == id) updated else it } to updated
    }

    private fun defaultEquipment() = listOf(
        Equipment(
            id = 1,
            name = "Kamera Canon",
            type = "Kamera",
            description = "Kompaktna kamera za snimanje fotografija i video materijala.",
            pricePerHour = 500.0,
            photo = "equipment/canon.png",
            status = EquipmentStatus.AVAILABLE,
        ),
        Equipment(
            id = 2,
            name = "Laptop Lenovo",
            type = "Laptop",
            description = "Laptop za rad na projektima i prezentacijama.",
            pricePerHour = 300.0,
            photo = "equipment/lenovo.png",
            status = EquipmentStatus.AVAILABLE,
        ),
        Equipment(
            id = 3,
            name = "Arduino pločica",
            type = "Pločica",
            description = "Arduino Uno razvojna pločica za laboratorijske vežbe.",
            pricePerHour = 200.0,
            photo = "equipment/arduino.png",
            status = EquipmentStatus.MAINTENANCE,
        ),
    )
}