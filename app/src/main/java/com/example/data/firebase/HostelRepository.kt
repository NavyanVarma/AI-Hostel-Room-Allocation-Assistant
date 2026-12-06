package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AllocationApplication
import com.example.data.model.AuditLog
import com.example.data.model.Hostel
import com.example.data.model.Room
import com.example.data.model.RoommateProfile
import com.example.data.model.StudentNotification
import com.example.data.model.StudentProfile
import com.example.data.seed.CampusCatalog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class HostelRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun isCurrentUserAdmin(): Boolean {
        val email = auth.currentUser?.email.orEmpty()
        val verified = auth.currentUser?.isEmailVerified ?: false
        return verified && email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    fun observeStudentProfile(userId: String): Flow<StudentProfile?> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error -> handleStreamError(error, OperationType.GET, path, userId) }
        )
    }.flowOn(Dispatchers.Default)

    fun observeHostels(): Flow<List<Hostel>> = flow {
        val uid = requireUserId()
        val path = "hostels"
        emitAll(
            db.collection("hostels")
                .snapshots()
                .map { snapshot ->
                    val live = snapshot.toObjects(Hostel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    live.ifEmpty { CampusCatalog.sampleHostels }.sortedBy { it.code }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }.flowOn(Dispatchers.Default)

    fun observeRooms(): Flow<List<Room>> = flow {
        val uid = requireUserId()
        val path = "rooms"
        emitAll(
            db.collection("rooms")
                .snapshots()
                .map { snapshot ->
                    val live = snapshot.toObjects(Room::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    live.ifEmpty { CampusCatalog.sampleRooms }.sortedWith(
                        compareBy(
                            { it.hostelCode },
                            { it.floor },
                            { it.roomNumber.toIntOrNull() ?: Int.MAX_VALUE },
                            { it.roomNumber }
                        )
                    )
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }.flowOn(Dispatchers.Default)

    fun observeMyApplications(userId: String): Flow<List<AllocationApplication>> = flow {
        if (userId.isBlank()) return@flow
        val path = "applications"
        emitAll(
            db.collection("applications")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AllocationApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, userId) }
        )
    }.flowOn(Dispatchers.Default)

    fun observeAllApplicationsForAdmin(): Flow<List<AllocationApplication>> = flow {
        val uid = requireUserId()
        val path = "applications"
        emitAll(
            db.collection("applications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AllocationApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }.flowOn(Dispatchers.Default)

    fun observeNotifications(userId: String): Flow<List<StudentNotification>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudentNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, userId) }
        )
    }.flowOn(Dispatchers.Default)

    fun observeRoommateProfiles(): Flow<List<RoommateProfile>> = flow {
        val uid = requireUserId()
        val path = "roommateProfiles"
        emitAll(
            db.collection("roommateProfiles")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snapshot ->
                    val live = snapshot.toObjects(RoommateProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    val merged = (live + CampusCatalog.sampleRoommates)
                        .distinctBy { it.userId.ifBlank { it.id } }
                    merged
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }.flowOn(Dispatchers.Default)

    fun observeAuditLogs(): Flow<List<AuditLog>> = flow {
        val uid = requireUserId()
        val path = "auditLogs"
        emitAll(
            db.collection("auditLogs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }.flowOn(Dispatchers.Default)

    fun observeAllStudentsForAdmin(): Flow<List<StudentProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.fullName.lowercase() }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }.flowOn(Dispatchers.Default)

    suspend fun saveStudentProfile(
        fullName: String,
        email: String,
        phone: String,
        registrationId: String,
        gender: String,
        program: String,
        department: String = "",
        year: String = "",
        bio: String = "",
        studyEnvironment: String,
        sleepSchedule: String,
        cleanlinessLevel: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val cleanName = fullName.trim().take(100)
            require(cleanName.isNotEmpty()) { "Full name is required." }
            val cleanEmail = email.trim().take(160)
            require(cleanEmail.length >= 3) { "Valid email is required." }
            val validGender = if (gender == "Girls") "Girls" else "Boys"

            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val existing = docRef.get().await()

            if (existing.exists()) {
                val updates = mapOf(
                    "fullName" to cleanName,
                    "phone" to phone.trim().take(30),
                    "registrationId" to registrationId.trim().take(40),
                    "gender" to validGender,
                    "program" to program.trim().take(100),
                    "department" to department.trim().take(100),
                    "year" to year.trim().take(30),
                    "bio" to bio.trim().take(300),
                    "studyEnvironment" to studyEnvironment,
                    "sleepSchedule" to sleepSchedule,
                    "cleanlinessLevel" to cleanlinessLevel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to cleanName,
                    "email" to cleanEmail,
                    "phone" to phone.trim().take(30),
                    "registrationId" to registrationId.trim().take(40),
                    "gender" to validGender,
                    "program" to program.trim().take(100),
                    "department" to department.trim().take(100),
                    "year" to year.trim().take(30),
                    "bio" to bio.trim().take(300),
                    "studyEnvironment" to studyEnvironment,
                    "sleepSchedule" to sleepSchedule,
                    "cleanlinessLevel" to cleanlinessLevel,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun publishRoommateProfile(
        displayName: String,
        gender: String,
        program: String,
        acPreference: String,
        seaterPreference: Int,
        studyEnvironment: String,
        sleepSchedule: String,
        cleanlinessLevel: String,
        bio: String
    ): Result<Unit> {
        var path = "roommateProfiles/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Display name is required." }
            val validGender = if (gender == "Girls") "Girls" else "Boys"
            val validAc = if (acPreference == "Non-AC") "Non-AC" else "AC"
            val validSeater = seaterPreference.coerceIn(1, 6).toLong()

            val docRef = db.collection("roommateProfiles").document(uid)
            path = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "gender" to validGender,
                        "program" to program.trim().take(100),
                        "acPreference" to validAc,
                        "seaterPreference" to validSeater,
                        "studyEnvironment" to studyEnvironment,
                        "sleepSchedule" to sleepSchedule,
                        "cleanlinessLevel" to cleanlinessLevel,
                        "bio" to bio.trim().take(240),
                        "active" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "gender" to validGender,
                        "program" to program.trim().take(100),
                        "acPreference" to validAc,
                        "seaterPreference" to validSeater,
                        "studyEnvironment" to studyEnvironment,
                        "sleepSchedule" to sleepSchedule,
                        "cleanlinessLevel" to cleanlinessLevel,
                        "bio" to bio.trim().take(240),
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitApplication(application: AllocationApplication): Result<Unit> {
        var path = "applications"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("applications").document()
            path = docRef.path

            val safeStatus = if (application.matchTier == "waitlist") "waitlisted" else "pending_review"
            val payload = mapOf(
                "userId" to uid,
                "studentName" to application.studentName.trim().ifBlank { "Student" }.take(100),
                "studentEmail" to application.studentEmail.trim().ifBlank { auth.currentUser?.email ?: "student@campus.edu" }.take(160),
                "registrationId" to application.registrationId.trim().take(40),
                "gender" to if (application.gender == "Girls") "Girls" else "Boys",
                "acPreference" to if (application.acPreference == "Non-AC") "Non-AC" else "AC",
                "seaterPreference" to application.seaterPreference.coerceIn(1L, 6L),
                "preferredFloor" to application.preferredFloor.coerceIn(0L, 20L),
                "studyEnvironment" to application.studyEnvironment.take(40),
                "sleepSchedule" to application.sleepSchedule.take(40),
                "cleanlinessLevel" to application.cleanlinessLevel.take(40),
                "roommatePreference" to application.roommatePreference.take(200),
                "specialRequirements" to application.specialRequirements.take(400),
                "recommendedRoomId" to application.recommendedRoomId.take(128),
                "recommendedHostelCode" to application.recommendedHostelCode.take(20),
                "recommendedRoomNumber" to application.recommendedRoomNumber.take(20),
                "matchScore" to application.matchScore.coerceIn(0L, 100L),
                "aiExplanation" to application.aiExplanation.take(1000),
                "matchTier" to application.matchTier,
                "alternativeNote" to application.alternativeNote.take(500),
                "status" to safeStatus,
                "assignedRoomId" to "",
                "assignedHostelCode" to "",
                "assignedRoomNumber" to "",
                "assignedBedNumber" to "",
                "adminNotes" to "",
                "reviewedBy" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            val notifRef = db.collection("users").document(uid).collection("notifications").document()
            notifRef.set(
                mapOf(
                    "title" to if (safeStatus == "waitlisted") "Added to Priority Waitlist" else "SmartMatch Application Submitted",
                    "message" to if (safeStatus == "waitlisted") {
                        "Your preferences have been queued on the waitlist for Admin review."
                    } else {
                        "SmartMatch recommended ${application.recommendedHostelCode} Room ${application.recommendedRoomNumber} (${application.matchScore}% match). Awaiting Admin approval."
                    },
                    "category" to "application",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun requestRoomChange(applicationId: String, reason: String): Result<Unit> {
        val path = "applications/$applicationId"
        return try {
            val uid = requireUserId()
            require(applicationId.isNotBlank()) { "Application ID is required." }
            val cleanReason = reason.trim().take(400)
            require(cleanReason.isNotEmpty()) { "Please describe your room change reason." }

            db.collection("applications").document(applicationId).update(
                mapOf(
                    "status" to "change_requested",
                    "specialRequirements" to cleanReason,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("users").document(uid).collection("notifications").document().set(
                mapOf(
                    "title" to "Room Change Request Sent",
                    "message" to "Your room transfer request has been submitted for Warden/Admin review.",
                    "category" to "transfer",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("notifications").document(notificationId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "read" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminApproveOrModifyApplication(
        application: AllocationApplication,
        selectedRoom: Room,
        bedNumber: String,
        adminNotes: String
    ): Result<Unit> {
        val path = "applications/${application.id}"
        return try {
            val adminUid = requireUserId()
            if (!isCurrentUserAdmin()) {
                return Result.failure(IllegalStateException("Only Hostel Wardens/Admins can approve allocations."))
            }
            val adminEmail = auth.currentUser?.email ?: ADMIN_EMAIL
            require(application.id.isNotBlank()) { "Application ID missing." }
            require(application.userId.isNotBlank()) { "Student user ID missing." }

            val cleanBed = bedNumber.trim().ifBlank { "Bed-A" }.take(20)
            val cleanNotes = adminNotes.trim().ifBlank { "Approved by Hostel Warden." }.take(500)
            val appRef = db.collection("applications").document(application.id)
            val newRoomRef = db.collection("rooms").document(selectedRoom.id)
            val notifRef = db.collection("users").document(application.userId).collection("notifications").document()
            val auditRef = db.collection("auditLogs").document()

            db.runTransaction { transaction ->
                val appSnap = transaction.get(appRef)
                if (!appSnap.exists()) {
                    throw IllegalStateException("Application record no longer exists in Firestore.")
                }

                val previousRoomId = appSnap.getString("assignedRoomId").orEmpty()
                val previousStatus = appSnap.getString("status").orEmpty()
                val isSameRoomReassignment = previousStatus == "approved" && previousRoomId == selectedRoom.id
                val shouldReleasePrevRoom = previousRoomId.isNotBlank() && previousRoomId != selectedRoom.id

                val newRoomSnap = transaction.get(newRoomRef)
                val prevRoomRef = if (shouldReleasePrevRoom) db.collection("rooms").document(previousRoomId) else null
                val prevRoomSnap = if (prevRoomRef != null) transaction.get(prevRoomRef) else null

                if (!isSameRoomReassignment) {
                    val liveOccupied = if (newRoomSnap.exists()) {
                        newRoomSnap.getLong("occupiedBeds") ?: selectedRoom.occupiedBeds
                    } else {
                        selectedRoom.occupiedBeds
                    }
                    val liveTotal = if (newRoomSnap.exists()) {
                        newRoomSnap.getLong("totalBeds") ?: selectedRoom.totalBeds
                    } else {
                        selectedRoom.totalBeds
                    }
                    val liveAvailable = if (newRoomSnap.exists()) {
                        newRoomSnap.getLong("availableBeds") ?: (liveTotal - liveOccupied).coerceAtLeast(0L)
                    } else {
                        selectedRoom.availableBeds
                    }
                    val liveStatus = if (newRoomSnap.exists()) {
                        newRoomSnap.getString("status") ?: selectedRoom.status
                    } else {
                        selectedRoom.status
                    }

                    if (liveStatus != "available" || liveAvailable <= 0L) {
                        throw IllegalStateException(
                            "Room ${selectedRoom.hostelCode} ${selectedRoom.roomNumber} has no available beds."
                        )
                    }

                    val updatedOccupied = (liveOccupied + 1L).coerceAtMost(liveTotal)
                    val updatedAvailable = (liveTotal - updatedOccupied).coerceAtLeast(0L)
                    val updatedRoomStatus = if (updatedAvailable == 0L) "full" else "available"

                    if (newRoomSnap.exists()) {
                        transaction.update(
                            newRoomRef,
                            mapOf(
                                "occupiedBeds" to updatedOccupied,
                                "availableBeds" to updatedAvailable,
                                "status" to updatedRoomStatus,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        transaction.set(
                            newRoomRef,
                            mapOf(
                                "hostelId" to selectedRoom.hostelId,
                                "hostelCode" to selectedRoom.hostelCode,
                                "hostelName" to selectedRoom.hostelName,
                                "category" to selectedRoom.category,
                                "roomNumber" to selectedRoom.roomNumber,
                                "floor" to selectedRoom.floor,
                                "acType" to selectedRoom.acType,
                                "seater" to selectedRoom.seater,
                                "totalBeds" to liveTotal,
                                "occupiedBeds" to updatedOccupied,
                                "availableBeds" to updatedAvailable,
                                "facilities" to selectedRoom.facilities,
                                "quietZone" to selectedRoom.quietZone,
                                "monthlyFee" to selectedRoom.monthlyFee,
                                "status" to updatedRoomStatus,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }

                    if (prevRoomRef != null && prevRoomSnap != null && prevRoomSnap.exists()) {
                        val prevOccupied = prevRoomSnap.getLong("occupiedBeds") ?: 0L
                        val prevTotal = prevRoomSnap.getLong("totalBeds") ?: 1L
                        val prevStatus = prevRoomSnap.getString("status") ?: "available"
                        val releasedOccupied = (prevOccupied - 1L).coerceAtLeast(0L)
                        val releasedAvailable = (prevTotal - releasedOccupied).coerceAtLeast(0L)
                        val releasedStatus = if (prevStatus == "maintenance") {
                            "maintenance"
                        } else if (releasedAvailable == 0L) {
                            "full"
                        } else {
                            "available"
                        }
                        transaction.update(
                            prevRoomRef,
                            mapOf(
                                "occupiedBeds" to releasedOccupied,
                                "availableBeds" to releasedAvailable,
                                "status" to releasedStatus,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                transaction.update(
                    appRef,
                    mapOf(
                        "status" to "approved",
                        "assignedRoomId" to selectedRoom.id,
                        "assignedHostelCode" to selectedRoom.hostelCode,
                        "assignedRoomNumber" to selectedRoom.roomNumber,
                        "assignedBedNumber" to cleanBed,
                        "adminNotes" to cleanNotes,
                        "reviewedBy" to adminEmail.take(160),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                transaction.set(
                    notifRef,
                    mapOf(
                        "title" to "Hostel Room Confirmed!",
                        "message" to "Warden approved your allocation: ${selectedRoom.hostelCode} Room ${selectedRoom.roomNumber} ($cleanBed).",
                        "category" to "approved",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val actionName = if (previousRoomId.isNotBlank()) "MODIFIED_ALLOCATION" else "APPROVED_ALLOCATION"
                transaction.set(
                    auditRef,
                    mapOf(
                        "adminUid" to adminUid,
                        "adminEmail" to adminEmail.take(160),
                        "action" to actionName,
                        "applicationId" to application.id.take(128),
                        "targetUserId" to application.userId.take(128),
                        "details" to "Allocated ${selectedRoom.hostelCode} Room ${selectedRoom.roomNumber} ($cleanBed) to ${application.studentName}",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminRejectApplication(
        application: AllocationApplication,
        reason: String
    ): Result<Unit> {
        val path = "applications/${application.id}"
        return try {
            val adminUid = requireUserId()
            if (!isCurrentUserAdmin()) {
                return Result.failure(IllegalStateException("Only Hostel Wardens/Admins can decline applications."))
            }
            require(application.id.isNotBlank()) { "Application ID missing." }
            require(application.userId.isNotBlank()) { "Student user ID missing." }

            val adminEmail = auth.currentUser?.email ?: ADMIN_EMAIL
            val cleanReason = reason.trim().ifBlank { "Application declined by Hostel Warden." }.take(500)
            val appRef = db.collection("applications").document(application.id)
            val notifRef = db.collection("users").document(application.userId).collection("notifications").document()
            val auditRef = db.collection("auditLogs").document()

            db.runTransaction { transaction ->
                val appSnap = transaction.get(appRef)
                if (!appSnap.exists()) {
                    throw IllegalStateException("Application record no longer exists in Firestore.")
                }

                val previousRoomId = appSnap.getString("assignedRoomId").orEmpty()
                val prevRoomRef = if (previousRoomId.isNotBlank()) db.collection("rooms").document(previousRoomId) else null
                val prevRoomSnap = if (prevRoomRef != null) transaction.get(prevRoomRef) else null

                if (prevRoomRef != null && prevRoomSnap != null && prevRoomSnap.exists()) {
                    val prevOccupied = prevRoomSnap.getLong("occupiedBeds") ?: 0L
                    val prevTotal = prevRoomSnap.getLong("totalBeds") ?: 1L
                    val prevStatus = prevRoomSnap.getString("status") ?: "available"
                    val releasedOccupied = (prevOccupied - 1L).coerceAtLeast(0L)
                    val releasedAvailable = (prevTotal - releasedOccupied).coerceAtLeast(0L)
                    val releasedStatus = if (prevStatus == "maintenance") {
                        "maintenance"
                    } else if (releasedAvailable == 0L) {
                        "full"
                    } else {
                        "available"
                    }
                    transaction.update(
                        prevRoomRef,
                        mapOf(
                            "occupiedBeds" to releasedOccupied,
                            "availableBeds" to releasedAvailable,
                            "status" to releasedStatus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                transaction.update(
                    appRef,
                    mapOf(
                        "status" to "rejected",
                        "assignedRoomId" to "",
                        "assignedHostelCode" to "",
                        "assignedRoomNumber" to "",
                        "assignedBedNumber" to "",
                        "adminNotes" to cleanReason,
                        "reviewedBy" to adminEmail.take(160),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                transaction.set(
                    notifRef,
                    mapOf(
                        "title" to "Application Status Updated",
                        "message" to "Hostel Warden reviewed your request: $cleanReason",
                        "category" to "alert",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                transaction.set(
                    auditRef,
                    mapOf(
                        "adminUid" to adminUid,
                        "adminEmail" to adminEmail.take(160),
                        "action" to "REJECTED_APPLICATION",
                        "applicationId" to application.id.take(128),
                        "targetUserId" to application.userId.take(128),
                        "details" to "Declined request for ${application.studentName}: $cleanReason",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateRoom(
        room: Room,
        occupiedBeds: Long,
        requestedStatus: String,
        quietZone: Boolean
    ): Result<Unit> {
        val path = "rooms/${room.id}"
        return try {
            val adminUid = requireUserId()
            if (!isCurrentUserAdmin()) {
                return Result.failure(IllegalStateException("Only Hostel Wardens/Admins can modify room inventory."))
            }
            val adminEmail = auth.currentUser?.email ?: ADMIN_EMAIL
            val clampedOccupied = occupiedBeds.coerceIn(0L, room.totalBeds)
            val isMaintenance = requestedStatus == "maintenance"
            val newAvailable = if (isMaintenance) 0L else (room.totalBeds - clampedOccupied).coerceAtLeast(0L)
            val finalStatus = when {
                isMaintenance -> "maintenance"
                newAvailable == 0L -> "full"
                else -> "available"
            }

            val roomRef = db.collection("rooms").document(room.id)
            val snap = roomRef.get().await()
            if (snap.exists()) {
                roomRef.update(
                    mapOf(
                        "occupiedBeds" to clampedOccupied,
                        "availableBeds" to newAvailable,
                        "status" to finalStatus,
                        "quietZone" to quietZone,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                roomRef.set(
                    mapOf(
                        "hostelId" to room.hostelId,
                        "hostelCode" to room.hostelCode,
                        "hostelName" to room.hostelName,
                        "category" to room.category,
                        "roomNumber" to room.roomNumber,
                        "floor" to room.floor,
                        "acType" to room.acType,
                        "seater" to room.seater,
                        "totalBeds" to room.totalBeds,
                        "occupiedBeds" to clampedOccupied,
                        "availableBeds" to newAvailable,
                        "facilities" to room.facilities,
                        "quietZone" to quietZone,
                        "monthlyFee" to room.monthlyFee,
                        "status" to finalStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            db.collection("auditLogs").document().set(
                mapOf(
                    "adminUid" to adminUid,
                    "adminEmail" to adminEmail.take(160),
                    "action" to "ROOM_INVENTORY_UPDATED",
                    "applicationId" to "",
                    "targetUserId" to "",
                    "details" to "Updated ${room.hostelCode} Rm ${room.roomNumber}: $finalStatus ($clampedOccupied/${room.totalBeds} occupied, QuietZone=$quietZone)",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSendStudentNotification(
        targetUserId: String,
        title: String,
        message: String,
        category: String = "warden_notice"
    ): Result<Unit> {
        val path = "users/$targetUserId/notifications"
        return try {
            val adminUid = requireUserId()
            if (!isCurrentUserAdmin()) {
                return Result.failure(IllegalStateException("Only Hostel Wardens/Admins can send official student notices."))
            }
            val adminEmail = auth.currentUser?.email ?: ADMIN_EMAIL
            val cleanUserId = targetUserId.trim()
            require(cleanUserId.isNotEmpty()) { "Target student ID is required." }
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Notice title is required." }
            val cleanMessage = message.trim().take(500)
            require(cleanMessage.isNotEmpty()) { "Notice message is required." }
            val cleanCategory = category.trim().ifBlank { "warden_notice" }.take(40)

            db.collection("users").document(cleanUserId).collection("notifications").document().set(
                mapOf(
                    "title" to cleanTitle,
                    "message" to cleanMessage,
                    "category" to cleanCategory,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("auditLogs").document().set(
                mapOf(
                    "adminUid" to adminUid,
                    "adminEmail" to adminEmail.take(160),
                    "action" to "WARDEN_NOTICE_SENT",
                    "applicationId" to "",
                    "targetUserId" to cleanUserId.take(128),
                    "details" to "Sent notice '$cleanTitle' to student $cleanUserId",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedCampusCatalogIfAdmin(): Result<Unit> {
        return try {
            requireUserId()
            if (!isCurrentUserAdmin()) {
                return Result.failure(IllegalStateException("Only Hostel Administrators can sync the campus catalog."))
            }
            val chunks = withContext(Dispatchers.Default) {
                val operations = mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any>>>()
                CampusCatalog.sampleHostels.forEach { hostel ->
                    val ref = db.collection("hostels").document(hostel.id)
                    operations += ref to mapOf(
                        "code" to hostel.code,
                        "name" to hostel.name,
                        "category" to hostel.category,
                        "wardenName" to hostel.wardenName,
                        "wardenPhone" to hostel.wardenPhone,
                        "location" to hostel.location,
                        "totalRooms" to hostel.totalRooms,
                        "availableRooms" to hostel.availableRooms,
                        "totalBeds" to hostel.totalBeds,
                        "availableBeds" to hostel.availableBeds,
                        "facilities" to hostel.facilities,
                        "rules" to hostel.rules,
                        "roomCategories" to hostel.roomCategories,
                        "imageKey" to hostel.imageKey,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                }
                CampusCatalog.sampleRooms.forEach { room ->
                    val ref = db.collection("rooms").document(room.id)
                    operations += ref to mapOf(
                        "hostelId" to room.hostelId,
                        "hostelCode" to room.hostelCode,
                        "hostelName" to room.hostelName,
                        "category" to room.category,
                        "roomNumber" to room.roomNumber,
                        "floor" to room.floor,
                        "acType" to room.acType,
                        "seater" to room.seater,
                        "totalBeds" to room.totalBeds,
                        "occupiedBeds" to room.occupiedBeds,
                        "availableBeds" to room.availableBeds,
                        "facilities" to room.facilities,
                        "quietZone" to room.quietZone,
                        "monthlyFee" to room.monthlyFee,
                        "status" to room.status,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                }
                operations.chunked(450)
            }
            chunks.forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (ref, data) -> batch.set(ref, data) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "hostels/rooms")
            Result.failure(e)
        }
    }

    private fun handleStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    companion object {
        const val ADMIN_EMAIL = "dunnanikhitha15@gmail.com"
    }
}
