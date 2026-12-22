package com.pki.dto

import com.pki.model.IssueDecision
import com.pki.model.IssueStatus
import kotlinx.serialization.Serializable

@Serializable
data class IssueDto(
    val id: Int,
    val equipmentId: Int,
    val equipmentName: String,
    val equipmentPhotoUrl: String,
    val description: String,
    val photoUrl: String,                      // fotografija koju je korisnik priložio uz prijavu
    val createdAt: String,
    val status: IssueStatus,
    val decision: IssueDecision?,
    val user: ReservationUserDto?,
    val lastReturnPhotoUrls: List<String>,     // fotografije sa poslednjeg vraćanja te opreme
)

@Serializable
data class IssueDecisionRequest(val decision: IssueDecision)

@Serializable
data class IssueRequest(
    val reservationId: Int,
    val description: String,
    val photo: String,       // putanja iz upload-a, npr. "issues/abc.png"
)