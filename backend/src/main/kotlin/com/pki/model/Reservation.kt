package com.pki.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.Instant

// kotlinx.serialization ne zna samo da upiše java.time.Instant u JSON,
// pa mu objasnimo: upiši ga kao tekst, npr. "2026-12-20T10:30:00Z"
object InstantSerializer : KSerializer<Instant> {
    override val descriptor = PrimitiveSerialDescriptor("Instant", PrimitiveKind.STRING)
    override fun serialize(encoder: Encoder, value: Instant) = encoder.encodeString(value.toString())
    override fun deserialize(decoder: Decoder): Instant = Instant.parse(decoder.decodeString())
}

// Šta se UPISUJE u fajl. "Isteklo" - nije ovde
enum class ReservationStatus { RESERVED, ACTIVE, FINISHED }

@Serializable
data class Reservation(
    val id: Int,
    val userId: Int,
    val equipmentId: Int,
    @Serializable(with = InstantSerializer::class) val startAt: Instant,   // početak termina
    @Serializable(with = InstantSerializer::class) val endAt: Instant,     // kraj termina
    val pricePerHour: Double,                                              // cena u trenutku rezervacije
    val status: ReservationStatus,
    @Serializable(with = InstantSerializer::class) val pickedUpAt: Instant? = null,  // kad je stvarno preuzeto
    @Serializable(with = InstantSerializer::class) val returnedAt: Instant? = null,  // kad je stvarno vraćeno
    val returnPhotos: List<String> = emptyList(),                          // 1-5 slika, npr. "returns/abc.png"
    val totalPrice: Double? = null                                         // upisuje se tek kad se vrati
)