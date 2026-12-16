package com.pki.repository

import com.pki.errors.NotFoundException
import com.pki.model.Reservation
import com.pki.model.ReservationStatus
import kotlinx.serialization.builtins.ListSerializer
import java.nio.file.Path
import java.time.Duration
import java.time.Instant
import kotlin.io.path.div

class ReservationRepository(dataDir: Path) {

    private val store = JsonFileStore(
        file = dataDir / "reservations.json",
        serializer = ListSerializer(Reservation.serializer()),
        defaults = ::defaultReservations,
    )

    suspend fun findAll(): List<Reservation> = store.getAll()

    suspend fun findById(id: Int): Reservation? =
        store.getAll().find { it.id == id }

    /**
     * Dodaje rezervaciju. [check] dobija trenutnu listu i baca izuzetak ako nešto nije u redu,
     * pa se ništa ne upisuje. Provera i upis su u istom zaključanom bloku.
     */
    suspend fun add(
        check: (List<Reservation>) -> Unit,
        build: (newId: Int) -> Reservation,
    ): Reservation = store.modify { list ->
        check(list)
        val created = build((list.maxOfOrNull { it.id } ?: 0) + 1)
        (list + created) to created
    }

    suspend fun update(id: Int, transform: (Reservation) -> Reservation): Reservation = store.modify { list ->
        val old = list.find { it.id == id } ?: throw NotFoundException("Rezervacija ne postoji.")
        val updated = transform(old)
        list.map { if (it.id == id) updated else it } to updated
    }

    /** Demo podaci (samo kad reservations.json još ne postoji), vremena su računata od "sada". */
    private fun defaultReservations(): List<Reservation> {
        val hour = Duration.ofHours(1)
        val base = Instant.now().let { Instant.ofEpochSecond(it.epochSecond / 1800 * 1800) } // zaokruženo na pola sata

        return listOf(
            // završeno: Kamera Canon, juče, 2 sata = 1000 RSD
            Reservation(
                id = 1, userId = 2, equipmentId = 1,
                startAt = base.minus(Duration.ofHours(26)), endAt = base.minus(Duration.ofHours(24)),
                pricePerHour = 500.0, status = ReservationStatus.FINISHED,
                pickedUpAt = base.minus(Duration.ofHours(26)), returnedAt = base.minus(Duration.ofHours(24)),
                returnPhotos = listOf("returns/canon-1.png", "returns/canon-2.png"),
                totalPrice = 1000.0,
            ),
            // aktivno: Laptop Lenovo, počelo pre 30 min, traje još sat vremena
            Reservation(
                id = 2, userId = 2, equipmentId = 2,
                startAt = base.minus(Duration.ofMinutes(30)), endAt = base.plus(hour),
                pricePerHour = 300.0, status = ReservationStatus.ACTIVE,
                pickedUpAt = base.minus(Duration.ofMinutes(30)),
            ),
            // rezervisano: Kamera Canon, sutra
            Reservation(
                id = 3, userId = 2, equipmentId = 1,
                startAt = base.plus(Duration.ofHours(24)), endAt = base.plus(Duration.ofHours(26)),
                pricePerHour = 500.0, status = ReservationStatus.RESERVED,
            ),
        )
    }

    /**
     * Kao update, ali [check] vidi i staru verziju i celu listu, pa može da proveri pravila
     * koja zavise od drugih rezervacija. Ako check baci izuzetak, ništa se ne upisuje.
     */
    suspend fun updateChecked(
        id: Int,
        check: (old: Reservation, all: List<Reservation>) -> Unit,
        transform: (Reservation) -> Reservation,
    ): Reservation = store.modify { list ->
        val old = list.find { it.id == id } ?: throw NotFoundException("Rezervacija ne postoji.")
        check(old, list)
        val updated = transform(old)
        list.map { if (it.id == id) updated else it } to updated
    }


}