package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.HostelRepository
import com.example.data.model.AllocationApplication
import com.example.data.model.AuditLog
import com.example.data.model.ChatMessage
import com.example.data.model.Hostel
import com.example.data.model.Room
import com.example.data.model.RoomMatchCandidate
import com.example.data.model.RoomPreferenceInput
import com.example.data.model.RoommateCompatibilityMatch
import com.example.data.model.RoommateProfile
import com.example.data.model.SmartMatchResult
import com.example.data.model.StudentNotification
import com.example.data.model.StudentProfile
import com.example.data.model.UiState
import com.example.data.seed.CampusCatalog
import com.example.domain.HostelAiService
import com.example.domain.SmartMatchEngine
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class HostelViewModel(
    private val repository: HostelRepository,
    private val aiService: HostelAiService,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserName: String
) : ViewModel() {

    val isAdmin: Boolean = repository.isCurrentUserAdmin()

    init {
        viewModelScope.launch(Dispatchers.Default) {
            CampusCatalog.sampleRooms
            CampusCatalog.sampleHostels
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(
        label: String,
        initial: UiState<T> = UiState.Loading
    ): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .flowOn(Dispatchers.Default)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = initial
            )

    val hostelsState: StateFlow<UiState<List<Hostel>>> =
        repository.observeHostels().toUiStateFlow("hostels")

    val roomsState: StateFlow<UiState<List<Room>>> =
        repository.observeRooms().toUiStateFlow("rooms")

    val profileState: StateFlow<UiState<StudentProfile?>> =
        repository.observeStudentProfile(currentUserId).toUiStateFlow("profile")

    val myApplicationsState: StateFlow<UiState<List<AllocationApplication>>> =
        repository.observeMyApplications(currentUserId).toUiStateFlow("applications")

    val notificationsState: StateFlow<UiState<List<StudentNotification>>> =
        repository.observeNotifications(currentUserId).toUiStateFlow("notifications")

    val roommatesState: StateFlow<UiState<List<RoommateProfile>>> =
        repository.observeRoommateProfiles().toUiStateFlow("roommates")

    val adminApplicationsState: StateFlow<UiState<List<AllocationApplication>>> =
        if (isAdmin) {
            repository.observeAllApplicationsForAdmin().toUiStateFlow("admin applications")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    val auditLogsState: StateFlow<UiState<List<AuditLog>>> =
        if (isAdmin) {
            repository.observeAuditLogs().toUiStateFlow("audit logs")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    // SmartMatch AI state
    private val _preferenceInput = MutableStateFlow(RoomPreferenceInput())
    val preferenceInput: StateFlow<RoomPreferenceInput> = _preferenceInput.asStateFlow()

    private val _smartMatchState = MutableStateFlow<UiState<SmartMatchResult>?>(null)
    val smartMatchState: StateFlow<UiState<SmartMatchResult>?> = _smartMatchState.asStateFlow()

    private val _aiInsightState = MutableStateFlow<UiState<String>>(UiState.Success(""))
    val aiInsightState: StateFlow<UiState<String>> = _aiInsightState.asStateFlow()

    // Action feedback banner
    private val _actionStatus = MutableStateFlow<String?>(null)
    val actionStatus: StateFlow<String?> = _actionStatus.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    // Roommate compatibility list
    private val _roommateMatches = MutableStateFlow<List<RoommateCompatibilityMatch>>(emptyList())
    val roommateMatches: StateFlow<List<RoommateCompatibilityMatch>> = _roommateMatches.asStateFlow()

    // Conversational AI Companion state
    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome",
                isUser = false,
                text = "Welcome to Hostel AI Companion! Ask me about hostel buildings (BH-13, GH-6), room availability, SmartMatch recommendations, curfew & mess policies, or your application status.",
                policySources = listOf("Campus Policy RAG Ready")
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatStreaming = MutableStateFlow(false)
    val isChatStreaming: StateFlow<Boolean> = _isChatStreaming.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    fun clearActionStatus() {
        _actionStatus.value = null
    }

    fun updatePreferenceInput(transform: (RoomPreferenceInput) -> RoomPreferenceInput) {
        _preferenceInput.value = transform(_preferenceInput.value)
    }

    fun runSmartMatch() {
        val prefs = _preferenceInput.value
        _smartMatchState.value = UiState.Loading
        _aiInsightState.value = UiState.Loading

        viewModelScope.launch {
            val rooms = (roomsState.value as? UiState.Success)?.data
                ?: withContext(Dispatchers.Default) { CampusCatalog.sampleRooms }
            val result = withContext(Dispatchers.Default) {
                SmartMatchEngine.recommendRooms(prefs, rooms)
            }
            _smartMatchState.value = UiState.Success(result)

            try {
                val explanation = aiService.explainAllocationRecommendation(prefs, result)
                _aiInsightState.value = UiState.Success(explanation)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "SmartMatch AI explanation timed out", e)
                _aiInsightState.value = UiState.Error("Gemini AI explanation timed out. You can still submit your deterministic SmartMatch recommendation.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "SmartMatch AI explanation failed", e)
                _aiInsightState.value = UiState.Error(e.localizedMessage ?: "AI insight unavailable right now.")
            }
        }
    }

    fun submitApplicationFromMatch(
        registrationId: String,
        selectedCandidate: RoomMatchCandidate? = null
    ) {
        val matchResult = (_smartMatchState.value as? UiState.Success)?.data ?: return
        val prefs = _preferenceInput.value
        val aiNote = (_aiInsightState.value as? UiState.Success)?.data?.ifBlank {
            matchResult.summaryExplanation
        } ?: matchResult.summaryExplanation

        val profile = (profileState.value as? UiState.Success)?.data
        val studentName = profile?.fullName?.ifBlank { currentUserName } ?: currentUserName.ifBlank { "Student" }
        val regId = registrationId.ifBlank { profile?.registrationId.orEmpty() }
        val candidate = selectedCandidate ?: matchResult.primaryCandidate
        val chosenTier = when {
            matchResult.matchTier == "waitlist" || candidate == null -> "waitlist"
            candidate.isExactMatch -> "exact"
            else -> "alternative"
        }

        val app = AllocationApplication(
            userId = currentUserId,
            studentName = studentName,
            studentEmail = currentUserEmail.ifBlank { "student@campus.edu" },
            registrationId = regId,
            gender = prefs.gender,
            acPreference = prefs.acPreference,
            seaterPreference = prefs.seaterPreference.toLong(),
            preferredFloor = prefs.preferredFloor.toLong(),
            studyEnvironment = prefs.studyEnvironment,
            sleepSchedule = prefs.sleepSchedule,
            cleanlinessLevel = prefs.cleanlinessLevel,
            roommatePreference = prefs.roommatePreference,
            specialRequirements = prefs.specialRequirements,
            recommendedRoomId = candidate?.room?.id.orEmpty(),
            recommendedHostelCode = candidate?.room?.hostelCode.orEmpty(),
            recommendedRoomNumber = candidate?.room?.roomNumber.orEmpty(),
            matchScore = (candidate?.score ?: 0).toLong(),
            aiExplanation = aiNote,
            matchTier = chosenTier,
            alternativeNote = candidate?.differenceNote ?: matchResult.waitlistAdvice,
            status = if (chosenTier == "waitlist") "waitlisted" else "pending_review"
        )

        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.submitApplication(app)
            _isSubmitting.value = false
            _actionStatus.value = res.fold(
                onSuccess = {
                    if (app.status == "waitlisted") {
                        "Added to Priority Waitlist. Check Dashboard for status updates."
                    } else {
                        "Application submitted for Admin review! Selected: ${app.recommendedHostelCode} Room ${app.recommendedRoomNumber}."
                    }
                },
                onFailure = { err -> err.localizedMessage ?: "Failed to submit application." }
            )
        }
    }

    fun computeRoommateMatches(
        gender: String,
        acPreference: String,
        seater: Int,
        studyEnv: String,
        sleepSchedule: String,
        cleanliness: String
    ) {
        val peers = (roommatesState.value as? UiState.Success)?.data ?: CampusCatalog.sampleRoommates
        _roommateMatches.value = SmartMatchEngine.rankRoommates(
            myGender = gender,
            myAcPreference = acPreference,
            mySeater = seater,
            myStudyEnv = studyEnv,
            mySleepSchedule = sleepSchedule,
            myCleanliness = cleanliness,
            myUserId = currentUserId,
            peers = peers
        )
    }

    fun publishRoommateProfile(
        displayName: String,
        gender: String,
        program: String,
        acPreference: String,
        seater: Int,
        studyEnv: String,
        sleepSchedule: String,
        cleanliness: String,
        bio: String
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.publishRoommateProfile(
                displayName = displayName,
                gender = gender,
                program = program,
                acPreference = acPreference,
                seaterPreference = seater,
                studyEnvironment = studyEnv,
                sleepSchedule = sleepSchedule,
                cleanlinessLevel = cleanliness,
                bio = bio
            )
            _isSubmitting.value = false
            _actionStatus.value = res.fold(
                onSuccess = { "Your roommate compatibility profile is now live!" },
                onFailure = { it.localizedMessage ?: "Could not publish roommate profile." }
            )
            computeRoommateMatches(gender, acPreference, seater, studyEnv, sleepSchedule, cleanliness)
        }
    }

    fun saveStudentProfile(
        fullName: String,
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
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.saveStudentProfile(
                fullName = fullName,
                email = currentUserEmail.ifBlank { "student@campus.edu" },
                phone = phone,
                registrationId = registrationId,
                gender = gender,
                program = program,
                department = department,
                year = year,
                bio = bio,
                studyEnvironment = studyEnvironment,
                sleepSchedule = sleepSchedule,
                cleanlinessLevel = cleanlinessLevel
            )
            _isSubmitting.value = false
            _actionStatus.value = res.fold(
                onSuccess = { "Student profile saved." },
                onFailure = { it.localizedMessage ?: "Failed to save profile." }
            )
        }
    }

    fun requestRoomChange(applicationId: String, reason: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.requestRoomChange(applicationId, reason)
            _isSubmitting.value = false
            _actionStatus.value = res.fold(
                onSuccess = { "Room change request submitted to Hostel Admin." },
                onFailure = { it.localizedMessage ?: "Failed to submit room change request." }
            )
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun adminApproveAllocation(
        application: AllocationApplication,
        selectedRoom: Room,
        bedNumber: String,
        adminNotes: String
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.adminApproveOrModifyApplication(application, selectedRoom, bedNumber, adminNotes)
            _isSubmitting.value = false
            _actionStatus.value = res.fold(
                onSuccess = { "Confirmed ${selectedRoom.hostelCode} Room ${selectedRoom.roomNumber} ($bedNumber) for ${application.studentName}." },
                onFailure = { it.localizedMessage ?: "Admin approval failed." }
            )
        }
    }

    fun adminRejectApplication(application: AllocationApplication, reason: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.adminRejectApplication(application, reason)
            _isSubmitting.value = false
            _actionStatus.value = res.fold(
                onSuccess = { "Updated status to Declined for ${application.studentName}." },
                onFailure = { it.localizedMessage ?: "Action failed." }
            )
        }
    }

    fun syncCatalogToCloud() {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.seedCampusCatalogIfAdmin()
            _isSubmitting.value = false
            _actionStatus.value = res.fold(
                onSuccess = { "Campus hostels & room inventory synced to Firestore." },
                onFailure = { it.localizedMessage ?: "Failed to sync catalog." }
            )
        }
    }

    fun sendChatMessage(question: String) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isEmpty() || _isChatStreaming.value) return

        _chatError.value = null
        val userMsg = ChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = cleanQuestion)
        val assistantMsgId = UUID.randomUUID().toString()
        val priorHistory = _chatMessages.value.map { it.isUser to it.text }

        _chatMessages.value = _chatMessages.value + userMsg + ChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true
        )
        _isChatStreaming.value = true

        val hostels = (hostelsState.value as? UiState.Success)?.data ?: CampusCatalog.sampleHostels
        val rooms = (roomsState.value as? UiState.Success)?.data ?: CampusCatalog.sampleRooms
        val latestApp = (myApplicationsState.value as? UiState.Success)?.data?.firstOrNull()
        val displayName = (profileState.value as? UiState.Success)?.data?.fullName
            ?.ifBlank { currentUserName } ?: currentUserName.ifBlank { "Student" }

        viewModelScope.launch {
            try {
                aiService.streamRagPolicyChat(
                    userMessage = cleanQuestion,
                    chatHistory = priorHistory,
                    studentName = displayName,
                    latestApplication = latestApp,
                    hostels = hostels,
                    rooms = rooms
                ).collect { (partialText, sources) ->
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == assistantMsgId) {
                            msg.copy(text = partialText, policySources = sources, isStreaming = true)
                        } else msg
                    }
                }
                _chatMessages.value = _chatMessages.value.map { msg ->
                    if (msg.id == assistantMsgId) msg.copy(isStreaming = false) else msg
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                _chatError.value = "AI Companion timed out. Please try again."
                _chatMessages.value = _chatMessages.value.filterNot { it.id == assistantMsgId && it.text.isBlank() }
                    .map { if (it.id == assistantMsgId) it.copy(isStreaming = false) else it }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat failed", e)
                _chatError.value = e.localizedMessage ?: "Unable to reach Hostel AI Companion."
                _chatMessages.value = _chatMessages.value.filterNot { it.id == assistantMsgId && it.text.isBlank() }
                    .map { if (it.id == assistantMsgId) it.copy(isStreaming = false) else it }
            } finally {
                _isChatStreaming.value = false
            }
        }
    }

    private companion object {
        const val TAG = "HostelViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
