package com.pki.model

import kotlinx.serialization.Serializable
import java.time.Instant

enum class IssueStatus { NEW, PROCESSED }                         // Nova / Obrađena
enum class IssueDecision { MAINTENANCE, DISABLED, NO_CHANGE }     // održavanje / isključi / bez promene

@Serializable
data class Issue(
    val id: Int,
    val userId: Int,
    val reservationId: Int,              // iznajmljivanje tokom kog je problem prijavljen
    val equipmentId: Int,
    val description: String,             // najviše 300 karaktera
    val photo: String,                   // npr. "issues/battery.png"
    @Serializable(with = InstantSerializer::class) val createdAt: Instant,
    val status: IssueStatus = IssueStatus.NEW,
    val decision: IssueDecision? = null,
    @Serializable(with = InstantSerializer::class) val processedAt: Instant? = null,
)