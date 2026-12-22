package com.pki.services

import com.pki.dto.BusySlotDto
import java.time.Duration
import com.pki.dto.ReservationDto
import com.pki.dto.ReservationRequest
import com.pki.dto.ReservationState
import com.pki.errors.ConflictException
import com.pki.errors.NotFoundException
import com.pki.errors.ValidationException
import com.pki.model.Equipment
import com.pki.model.EquipmentStatus
import com.pki.model.Reservation
import com.pki.model.ReservationStatus
import com.pki.repository.EquipmentRepository
import com.pki.repository.ReservationRepository
import com.pki.repository.UserRepository
import java.time.Instant
import java.time.format.DateTimeParseException
import com.pki.model.User
import com.pki.dto.ReservationUserDto

class ReservationService(
    private val reservations: ReservationRepository,
    private val equipment: EquipmentRepository,
    private val users: UserRepository,
    private val photos: PhotoService,
    private val notifications: NotificationService,
    private val now: () -> Instant = { Instant.now() },
) {

    suspend fun create(userId: Int, req: ReservationRequest): ReservationDto {
        val start = parse(req.startAt)
        val end = parse(req.endAt)
        val current = now()

        if (!onGrid(start) || !onGrid(end))
            throw ValidationException("Termin mora počinjati i završavati se na pun sat ili pola sata.")
        if (!start.isAfter(current))
            throw ValidationException("Početak termina mora biti u budućnosti.")
        if (!end.isAfter(start))
            throw ValidationException("Kraj termina mora biti posle početka.")

        val eq = equipment.findById(req.equipmentId) ?: throw NotFoundException("Oprema ne postoji.")
        if (eq.status != EquipmentStatus.AVAILABLE)
            throw ConflictException("Oprema trenutno nije dostupna za rezervaciju.")

        val created = reservations.add(
            check = { list ->
                val taken = list.any { it.equipmentId == eq.id && occupies(it, current) && overlaps(it.startAt, it.endAt, start, end) }
                if (taken) throw ConflictException("Izabrani termin je već zauzet.")
            },
            build = { id ->
                Reservation(
                    id = id, userId = userId, equipmentId = eq.id,
                    startAt = start, endAt = end,
                    pricePerHour = eq.pricePerHour,          // cena se "zamrzava" sada
                    status = ReservationStatus.RESERVED,
                )
            },
        )
        return toDto(created, eq)
    }

    /** Istorija i rezervacije jednog korisnika, najnovije prve. */
    suspend fun listForUser(userId: Int): List<ReservationDto> {
        val byId = equipment.findAll().associateBy { it.id }
        return reservations.findAll()
            .filter { it.userId == userId }
            .sortedByDescending { it.startAt }
            .mapNotNull { r -> byId[r.equipmentId]?.let { toDto(r, it) } }
    }

    /** Zauzeti termini jedne opreme, za kalendar na telefonu. */
    suspend fun busySlots(equipmentId: Int): List<BusySlotDto> {
        val current = now()
        return reservations.findAll()
            .filter { it.equipmentId == equipmentId && occupies(it, current) }
            .sortedBy { it.startAt }
            .map { BusySlotDto(it.startAt.toString(), it.endAt.toString()) }
    }

    /** Admin: sve rezervacije, najnovije prve, uz opcione filtere. */
    suspend fun listAll(equipmentId: Int?, status: ReservationState?): List<ReservationDto> {
        val eqById = equipment.findAll().associateBy { it.id }
        val usersById = users.findAll().associateBy { it.id }
        val current = now()
        return reservations.findAll()
            .filter { equipmentId == null || it.equipmentId == equipmentId }
            .filter { status == null || stateOf(it, current) == status }
            .sortedByDescending { it.startAt }
            .mapNotNull { r -> eqById[r.equipmentId]?.let { toDto(r, it, usersById[r.userId]) } }
    }

    /** Admin: detalji jedne rezervacije. */
    suspend fun getForAdmin(id: Int): ReservationDto {
        val r = reservations.findById(id) ?: throw NotFoundException("Rezervacija ne postoji.")
        val eq = equipment.findById(r.equipmentId) ?: throw NotFoundException("Oprema ne postoji.")
        return toDto(r, eq, users.findById(r.userId))
    }

    /** Korisnik preuzima opremu. */
    suspend fun pickUp(userId: Int, id: Int): ReservationDto {
        val current = now()
        val existing = reservations.findById(id)?.takeIf { it.userId == userId }
            ?: throw NotFoundException("Rezervacija ne postoji.")
        val eq = equipment.findById(existing.equipmentId) ?: throw NotFoundException("Oprema ne postoji.")
        if (eq.status != EquipmentStatus.AVAILABLE)
            throw ConflictException("Oprema trenutno nije dostupna.")

        val updated = reservations.updateChecked(
            id = id,
            check = { r, all ->
                if (r.status != ReservationStatus.RESERVED)
                    throw ConflictException("Ova rezervacija se ne može preuzeti.")
                if (!r.endAt.isAfter(current))
                    throw ConflictException("Rezervacija je istekla.")
                if (current.isBefore(r.startAt.minus(Duration.ofMinutes(60))))
                    throw ConflictException("Preuzimanje je moguće najranije 60 minuta pre početka termina.")
                if (all.any { it.equipmentId == r.equipmentId && it.status == ReservationStatus.ACTIVE })
                    throw ConflictException("Oprema je trenutno iznajmljena.")
                // Ako se preuzima ranije od termina: niko drugi ne sme imati termin između "sada" i početka mog termina
                val blockedByOther = all.any {
                    it.id != r.id && it.userId != r.userId && it.equipmentId == r.equipmentId &&
                            it.status == ReservationStatus.RESERVED &&
                            it.startAt.isBefore(r.startAt) && it.endAt.isAfter(current)
                }
                if (blockedByOther)
                    throw ConflictException("Oprema je rezervisana od strane drugog korisnika pre vašeg termina.")
            },
            transform = { it.copy(status = ReservationStatus.ACTIVE, pickedUpAt = current) },
        )
        notifications.create(
            userId,
            "Započeto iznajmljivanje: ${eq.name}.\nKonačan iznos za uplatu dobićete na kraju.",
        )

        return toDto(updated, eq)
    }

    /** Korisnik vraća opremu sa 1 do 5 fotografija. Ovde se računa konačna cena. */
    suspend fun giveBack(userId: Int, id: Int, photoPaths: List<String>): ReservationDto {
        val current = now()
        val distinct = photoPaths.distinct()
        if (distinct.isEmpty() || distinct.size > 5)
            throw ValidationException("Dodajte od 1 do 5 fotografija.")
        for (p in distinct) {
            if (!p.startsWith("returns/") || !photos.exists(p))
                throw ValidationException("Neispravna fotografija.")
        }
        val existing = reservations.findById(id)?.takeIf { it.userId == userId }
            ?: throw NotFoundException("Rezervacija ne postoji.")
        val eq = equipment.findById(existing.equipmentId) ?: throw NotFoundException("Oprema ne postoji.")

        val updated = reservations.updateChecked(
            id = id,
            check = { r, _ ->
                if (r.status != ReservationStatus.ACTIVE)
                    throw ConflictException("Ova oprema nije trenutno iznajmljena.")
            },
            transform = {
                it.copy(
                    status = ReservationStatus.FINISHED,
                    returnedAt = current,
                    returnPhotos = distinct,
                    totalPrice = priceFor(it, current),
                )
            },
        )
        notifications.create(
            userId,
            "Iznajmljivanje završeno. Uspešno ste vratili opremu: ${eq.name}. " +
                    "Ukupna cena ${formatMoney(updated.totalPrice ?: 0.0)}.",
        )
        return toDto(updated, eq)
    }

    /**
     * Cena = minuti / 60 * cena po satu. Računa se od početka termina do kraja termina,
     * a ako se oprema vrati kasnije, do trenutka vraćanja.
     */
    private fun priceFor(r: Reservation, until: Instant): Double {
        val end = if (until.isAfter(r.endAt)) until else r.endAt
        val minutes = Duration.between(r.startAt, end).toMinutes()
        return Math.round(minutes / 60.0 * r.pricePerHour * 100) / 100.0
    }

    // ---- pomoćne funkcije ----

    /** Da li rezervacija trenutno "drži" opremu: aktivna, ili rezervisana a još nije istekla. */
    private fun occupies(r: Reservation, current: Instant) =
        r.status == ReservationStatus.ACTIVE ||
                (r.status == ReservationStatus.RESERVED && r.endAt.isAfter(current))

    private fun overlaps(aStart: Instant, aEnd: Instant, bStart: Instant, bEnd: Instant) =
        aStart.isBefore(bEnd) && bStart.isBefore(aEnd)

    private fun onGrid(t: Instant) = t.nano == 0 && t.epochSecond % 1800 == 0L

    private fun parse(text: String): Instant = try {
        Instant.parse(text)
    } catch (e: DateTimeParseException) {
        throw ValidationException("Neispravan format vremena.")
    }

    private fun stateOf(r: Reservation, current: Instant) = when (r.status) {
        ReservationStatus.RESERVED -> if (r.endAt.isAfter(current)) ReservationState.RESERVED else ReservationState.EXPIRED
        ReservationStatus.ACTIVE -> ReservationState.ACTIVE
        ReservationStatus.FINISHED -> ReservationState.FINISHED
    }

    private fun toDto(r: Reservation, eq: Equipment, user: User? = null) = ReservationDto(
        id = r.id, userId = r.userId, equipmentId = r.equipmentId,
        equipmentName = eq.name, equipmentPhotoUrl = "/files/${eq.photo}",
        startAt = r.startAt.toString(), endAt = r.endAt.toString(),
        pricePerHour = r.pricePerHour,
        status = stateOf(r, now()),
        pickedUpAt = r.pickedUpAt?.toString(), returnedAt = r.returnedAt?.toString(),
        returnPhotoUrls = r.returnPhotos.map { "/files/$it" },
        totalPrice = r.totalPrice ?: if (r.status == ReservationStatus.ACTIVE) priceFor(r, now()) else null,
        user = user?.let { ReservationUserDto(it.id, it.firstName, it.lastName, it.email, it.phone) },
    )
}