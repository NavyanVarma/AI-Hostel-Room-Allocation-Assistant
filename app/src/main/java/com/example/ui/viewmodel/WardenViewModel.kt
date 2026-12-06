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
import com.example.data.model.RoommateProfile
import com.example.data.model.StudentProfile
import com.example.data.model.UiState
import com.example.data.seed.CampusCatalog
import com.example.domain.HostelAiService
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
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class WardenViewModel(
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
        if (isAdmin) {
            repository.observeHostels().toUiStateFlow("hostels")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    val roomsState: StateFlow<UiState<List<Room>>> =
        if (isAdmin) {
            repository.observeRooms().toUiStateFlow("rooms")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    val applicationsState: StateFlow<UiState<List<AllocationApplication>>> =
        if (isAdmin) {
            repository.observeAllApplicationsForAdmin().toUiStateFlow("applications")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    val studentsState: StateFlow<UiState<List<StudentProfile>>> =
        if (isAdmin) {
            repository.observeAllStudentsForAdmin().toUiStateFlow("students")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    val auditLogsState: StateFlow<UiState<List<AuditLog>>> =
        if (isAdmin) {
            repository.observeAuditLogs().toUiStateFlow("audit logs")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    val roommateProfilesState: StateFlow<UiState<List<RoommateProfile>>> =
        if (isAdmin) {
            repository.observeRoommateProfiles().toUiStateFlow("roommate profiles")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _actionStatus = MutableStateFlow<String?>(null)
    val actionStatus: StateFlow<String?> = _actionStatus.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "warden_welcome",
                isUser = false,
                text = "Warden Operations AI is ready. Ask me to summarize block capacity, prioritize room change requests, verify curfew/discipline policies, or draft student notices.",
                policySources = listOf("Warden Operations Context")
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

    fun approveAllocation(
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
                onSuccess = {
                    "Approved ${selectedRoom.hostelCode} Rm ${selectedRoom.roomNumber} (${bedNumber.ifBlank { "Bed-A" }}) for ${application.studentName}."
                },
                onFailure = { it.localizedMessage ?: "Failed to approve allocation." }
            )
        }
    }

    fun rejectApplication(application: AllocationApplication, reason: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.adminRejectApplication(application, reason)
            _isSubmitting.value = false
            _actionStatus.value = res.fold(
                onSuccess = { "Declined application for ${application.studentName}." },
                onFailure = { it.localizedMessage ?: "Failed to decline application." }
            )
        }
    }

    fun updateRoomInventory(
        room: Room,
        occupiedBeds: Long,
        status: String,
        quietZone: Boolean
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.adminUpdateRoom(room, occupiedBeds, status, quietZone)
            _isSubmitting.value = false
            _actionStatus.value = res.fold(
                onSuccess = { "Updated ${room.hostelCode} Room ${room.roomNumber} inventory." },
                onFailure = { it.localizedMessage ?: "Failed to update room inventory." }
            )
        }
    }

    fun sendStudentNotice(targetUserId: String, studentName: String, title: String, message: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.adminSendStudentNotification(
                targetUserId = targetUserId,
                title = title,
                message = message
            )
            _isSubmitting.value = false
            _actionStatus.value = res.fold(
                onSuccess = { "Notice sent to $studentName." },
                onFailure = { it.localizedMessage ?: "Failed to send notice." }
            )
        }
    }

    fun syncCatalogToCloud() {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.seedCampusCatalogIfAdmin()
            _isSubmitting.value = false
            _actionStatus.value = res.fold(
                onSuccess = { "Synced 6 hostel blocks and 1,500 rooms to Firestore." },
                onFailure = { it.localizedMessage ?: "Failed to sync campus catalog." }
            )
        }
    }

    fun sendWardenAiMessage(question: String) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isEmpty() || _isChatStreaming.value) return

        _chatError.value = null
        val userMsg = ChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = cleanQuestion)
        val assistantId = UUID.randomUUID().toString()
        val history = _chatMessages.value.map { it.isUser to it.text }

        _chatMessages.value = _chatMessages.value + userMsg + ChatMessage(
            id = assistantId,
            isUser = false,
            text = "",
            isStreaming = true
        )
        _isChatStreaming.value = true

        val apps = (applicationsState.value as? UiState.Success)?.data ?: emptyList()
        val hostels = (hostelsState.value as? UiState.Success)?.data ?: CampusCatalog.sampleHostels
        val rooms = (roomsState.value as? UiState.Success)?.data ?: CampusCatalog.sampleRooms

        viewModelScope.launch {
            try {
                aiService.streamWardenAssistantChat(
                    wardenQuestion = cleanQuestion,
                    chatHistory = history,
                    wardenName = currentUserName.ifBlank { currentUserEmail.ifBlank { "Hostel Warden" } },
                    applications = apps,
                    hostels = hostels,
                    rooms = rooms
                ).collect { (partial, sources) ->
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == assistantId) {
                            msg.copy(text = partial, policySources = sources, isStreaming = true)
                        } else msg
                    }
                }
                _chatMessages.value = _chatMessages.value.map { msg ->
                    if (msg.id == assistantId) msg.copy(isStreaming = false) else msg
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Warden AI chat timed out", e)
                _chatError.value = "Warden AI timed out. Please try again."
                _chatMessages.value = _chatMessages.value.filterNot { it.id == assistantId && it.text.isBlank() }
                    .map { if (it.id == assistantId) it.copy(isStreaming = false) else it }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Warden AI chat failed", e)
                _chatError.value = e.localizedMessage ?: "Unable to reach Warden AI Assistant."
                _chatMessages.value = _chatMessages.value.filterNot { it.id == assistantId && it.text.isBlank() }
                    .map { if (it.id == assistantId) it.copy(isStreaming = false) else it }
            } finally {
                _isChatStreaming.value = false
            }
        }
    }

    private companion object {
        const val TAG = "WardenViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
