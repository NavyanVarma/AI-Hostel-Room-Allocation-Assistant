package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val registrationId: String = "",
    val gender: String = "Boys",
    val program: String = "",
    val department: String = "",
    val year: String = "",
    val bio: String = "",
    val studyEnvironment: String = "Silent",
    val sleepSchedule: String = "Balanced",
    val cleanlinessLevel: String = "High",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoommateProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val gender: String = "Boys",
    val program: String = "",
    val acPreference: String = "AC",
    val seaterPreference: Long = 2L,
    val studyEnvironment: String = "Silent",
    val sleepSchedule: String = "Balanced",
    val cleanlinessLevel: String = "High",
    val bio: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Hostel(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val category: String = "Boys",
    val wardenName: String = "",
    val wardenPhone: String = "",
    val location: String = "",
    val totalRooms: Long = 0L,
    val availableRooms: Long = 0L,
    val totalBeds: Long = 0L,
    val availableBeds: Long = 0L,
    val facilities: List<String> = emptyList(),
    val rules: List<String> = emptyList(),
    val roomCategories: List<String> = emptyList(),
    val imageKey: String = "campus",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val occupiedRooms: Long get() = (totalRooms - availableRooms).coerceAtLeast(0L)
    val occupiedBeds: Long get() = (totalBeds - availableBeds).coerceAtLeast(0L)
}

@Keep
@IgnoreExtraProperties
data class Room(
    @DocumentId val id: String = "",
    val hostelId: String = "",
    val hostelCode: String = "",
    val hostelName: String = "",
    val category: String = "Boys",
    val roomNumber: String = "",
    val floor: Long = 1L,
    val acType: String = "AC",
    val seater: Long = 2L,
    val totalBeds: Long = 2L,
    val occupiedBeds: Long = 0L,
    val availableBeds: Long = 2L,
    val facilities: List<String> = emptyList(),
    val quietZone: Boolean = false,
    val monthlyFee: Long = 0L,
    val status: String = "available",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AllocationApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentEmail: String = "",
    val registrationId: String = "",
    val gender: String = "Boys",
    val acPreference: String = "AC",
    val seaterPreference: Long = 2L,
    val preferredFloor: Long = 2L,
    val studyEnvironment: String = "Silent",
    val sleepSchedule: String = "Balanced",
    val cleanlinessLevel: String = "High",
    val roommatePreference: String = "",
    val specialRequirements: String = "",
    val recommendedRoomId: String = "",
    val recommendedHostelCode: String = "",
    val recommendedRoomNumber: String = "",
    val matchScore: Long = 0L,
    val aiExplanation: String = "",
    val matchTier: String = "exact",
    val alternativeNote: String = "",
    val status: String = "pending_review",
    val assignedRoomId: String = "",
    val assignedHostelCode: String = "",
    val assignedRoomNumber: String = "",
    val assignedBedNumber: String = "",
    val adminNotes: String = "",
    val reviewedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "allocation",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val adminEmail: String = "",
    val action: String = "",
    val applicationId: String = "",
    val targetUserId: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class RoomPreferenceInput(
    val gender: String = "Boys",
    val acPreference: String = "AC",
    val seaterPreference: Int = 2,
    val preferredFloor: Int = 2,
    val desiredFacilities: Set<String> = setOf("High-Speed Wi-Fi", "Study Desk"),
    val studyEnvironment: String = "Silent",
    val sleepSchedule: String = "Balanced",
    val cleanlinessLevel: String = "High",
    val roommatePreference: String = "",
    val specialRequirements: String = ""
)

data class RoomMatchCandidate(
    val room: Room,
    val score: Int,
    val isExactMatch: Boolean,
    val reasons: List<String>,
    val differenceNote: String
)

data class SmartMatchResult(
    val matchTier: String, // "exact", "alternative", "waitlist"
    val primaryCandidate: RoomMatchCandidate?,
    val alternatives: List<RoomMatchCandidate>,
    val summaryExplanation: String,
    val waitlistAdvice: String
)

data class RoommateCompatibilityMatch(
    val profile: RoommateProfile,
    val compatibilityScore: Int,
    val sharedHighlights: List<String>,
    val watchOuts: List<String>,
    val explanation: String
)

data class HostelPolicyDoc(
    val id: String,
    val title: String,
    val category: String,
    val keywords: List<String>,
    val content: String
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val policySources: List<String> = emptyList(),
    val isStreaming: Boolean = false
)

data class CompatibilityCriterion(
    val label: String,
    val earnedPoints: Int,
    val maxPoints: Int,
    val detail: String,
    val isMatched: Boolean
)

data class RoomCompatibilityBreakdown(
    val room: Room,
    val totalScore: Int,
    val isExactMatch: Boolean,
    val criteria: List<CompatibilityCriterion>
)

data class WardenDirectoryEntry(
    val id: String,
    val name: String,
    val username: String,
    val hostelCode: String,
    val category: String,
    val designation: String,
    val department: String,
    val experienceYears: Int,
    val assignedFloors: Int,
    val assignedRooms: Int,
    val status: String = "active"
)


