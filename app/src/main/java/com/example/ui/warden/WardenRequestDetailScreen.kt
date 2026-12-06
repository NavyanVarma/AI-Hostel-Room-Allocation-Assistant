package com.example.ui.warden

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AllocationApplication
import com.example.data.model.AuditLog
import com.example.data.model.Room
import com.example.data.model.RoomPreferenceInput
import com.example.data.model.RoommateProfile
import com.example.data.model.StudentProfile
import com.example.domain.SmartMatchEngine
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBg
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmartCyan
import com.example.ui.theme.SmartCyanLight
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WardenRequestDetailScreen(
    application: AllocationApplication,
    studentProfile: StudentProfile?,
    rooms: List<Room>,
    roommateProfiles: List<RoommateProfile>,
    auditLogs: List<AuditLog>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onApproveAllocation: (AllocationApplication, Room, String, String) -> Unit,
    onRejectApplication: (AllocationApplication, String) -> Unit
) {
    BackHandler(onBack = onBack)

    var showAssignDialog by remember { mutableStateOf(false) }
    var dialogInitialRoomId by remember { mutableStateOf(application.recommendedRoomId) }
    var showRejectDialog by remember { mutableStateOf(false) }

    val roomById = remember(rooms) { rooms.associateBy { it.id } }
    val recommendedRoom = remember(roomById, application.recommendedRoomId) {
        roomById[application.recommendedRoomId]
    }
    val recommendedAvailableRoom = remember(recommendedRoom) {
        recommendedRoom?.takeIf { it.status == "available" && it.availableBeds > 0L }
    }
    val assignedRoom = remember(roomById, application.assignedRoomId) {
        roomById[application.assignedRoomId]
    }

    val smartAlternatives = remember(application, rooms) {
        val prefs = RoomPreferenceInput(
            gender = application.gender,
            acPreference = application.acPreference,
            seaterPreference = application.seaterPreference.toInt().coerceIn(1, 6),
            preferredFloor = application.preferredFloor.toInt().coerceIn(0, 20),
            studyEnvironment = application.studyEnvironment,
            sleepSchedule = application.sleepSchedule,
            cleanlinessLevel = application.cleanlinessLevel,
            roommatePreference = application.roommatePreference,
            specialRequirements = application.specialRequirements
        )
        val result = SmartMatchEngine.recommendRooms(prefs, rooms)
        buildList {
            result.primaryCandidate?.let { add(it) }
            addAll(result.alternatives)
        }.distinctBy { it.room.id }.take(4)
    }

    val evaluatedRoom = assignedRoom ?: recommendedRoom ?: smartAlternatives.firstOrNull()?.room
    val compatibilityBreakdown = remember(application, evaluatedRoom) {
        evaluatedRoom?.let { SmartMatchEngine.evaluateCompatibilityBreakdown(application, it) }
    }

    val topRoommates = remember(application, roommateProfiles) {
        SmartMatchEngine.rankRoommates(
            myGender = application.gender,
            myAcPreference = application.acPreference,
            mySeater = application.seaterPreference.toInt().coerceIn(1, 6),
            myStudyEnv = application.studyEnvironment,
            mySleepSchedule = application.sleepSchedule,
            myCleanliness = application.cleanlinessLevel,
            myUserId = application.userId,
            peers = roommateProfiles
        ).take(3)
    }

    val appAuditLogs = remember(auditLogs, application.id) {
        auditLogs.filter { it.applicationId == application.id }
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    if (showAssignDialog) {
        WardenAssignRoomDialog(
            target = application,
            rooms = rooms,
            initialRoomId = dialogInitialRoomId.ifBlank { application.recommendedRoomId },
            initialBedNumber = application.assignedBedNumber,
            initialNotes = application.adminNotes,
            isSubmitting = isSubmitting,
            onDismiss = { showAssignDialog = false },
            onConfirm = { room, bed, notes ->
                onApproveAllocation(application, room, bed, notes)
                showAssignDialog = false
            }
        )
    }

    if (showRejectDialog) {
        WardenRejectRequestDialog(
            target = application,
            isSubmitting = isSubmitting,
            onDismiss = { showRejectDialog = false },
            onConfirm = { reason ->
                onRejectApplication(application, reason)
                showRejectDialog = false
            }
        )
    }

    val isPending = application.status in setOf("pending_review", "change_requested", "waitlisted")
    val (statusBg, statusFg, statusLabel) = when (application.status) {
        "approved" -> Triple(AvailableGreenBg, AvailableGreen, "APPROVED")
        "rejected" -> Triple(AlertRedBg, AlertRed, "REJECTED")
        "change_requested" -> Triple(WarningAmberBg, WarningAmber, "TRANSFER REQUEST")
        "waitlisted" -> Triple(WarningAmberBg, WarningAmber, "WAITLISTED")
        else -> Triple(WarningAmberBg, WarningAmber, "PENDING REVIEW")
    }

    val displayScore = compatibilityBreakdown?.totalScore
        ?: application.matchScore.toInt().coerceIn(0, 100)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isPending && recommendedAvailableRoom != null) {
                        Button(
                            onClick = {
                                onApproveAllocation(
                                    application,
                                    recommendedAvailableRoom,
                                    "Bed-A",
                                    "Approved AI recommended room (${recommendedAvailableRoom.hostelCode} Rm ${recommendedAvailableRoom.roomNumber})."
                                )
                            },
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(containerColor = AvailableGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("warden_detail_quick_approve")
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Approve AI Pick (${recommendedAvailableRoom.hostelCode} Rm ${recommendedAvailableRoom.roomNumber})")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                dialogInitialRoomId = application.assignedRoomId.ifBlank { application.recommendedRoomId }
                                showAssignDialog = true
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("warden_detail_assign_button")
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                when (application.status) {
                                    "approved" -> "Modify Allotment"
                                    "rejected" -> "Reconsider & Assign"
                                    else -> "Assign Room & Bed"
                                }
                            )
                        }
                        if (isPending) {
                            OutlinedButton(
                                onClick = { showRejectDialog = true },
                                enabled = !isSubmitting,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("warden_detail_reject_button")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reject")
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DetailHeroHeader(
                    application = application,
                    statusBg = statusBg,
                    statusFg = statusFg,
                    statusLabel = statusLabel,
                    displayScore = displayScore,
                    onBack = onBack
                )
            }
            item {
                StudentContextCard(application = application, studentProfile = studentProfile)
            }
            item {
                RoomPreferencesCard(application = application)
            }
            item {
                StudyHabitsCard(application = application)
            }
            item {
                CompatibilityBreakdownCard(
                    application = application,
                    breakdown = compatibilityBreakdown,
                    smartAlternatives = smartAlternatives,
                    onPickAlternative = { room ->
                        dialogInitialRoomId = room.id
                        showAssignDialog = true
                    }
                )
            }
            item {
                RoommateCompatibilityCard(matches = topRoommates)
            }
            if (application.assignedHostelCode.isNotBlank() ||
                application.adminNotes.isNotBlank() ||
                application.reviewedBy.isNotBlank() ||
                appAuditLogs.isNotEmpty()
            ) {
                item {
                    WardenAuditHistoryCard(application = application, logs = appAuditLogs)
                }
            }
        }
    }
}

@Composable
private fun DetailHeroHeader(
    application: AllocationApplication,
    statusBg: Color,
    statusFg: Color,
    statusLabel: String,
    displayScore: Int,
    onBack: () -> Unit
) {
    val submittedDate = remember(application.createdAt) {
        application.createdAt?.toDate()?.let { date: Date ->
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(date)
        } ?: "Just submitted"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(NavyDeep, NavyContainer)))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PureWhite.copy(alpha = 0.14f))
                            .testTag("warden_request_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to requests",
                            tint = PureWhite
                        )
                    }
                    Column {
                        Text(
                            text = "Request Inspection",
                            style = MaterialTheme.typography.labelMedium,
                            color = SmartCyanLight
                        )
                        Text(
                            text = application.studentName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(color = statusBg, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = "${application.registrationId.ifBlank { "No Reg ID" }} • ${application.studentEmail}",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.85f)
            )

            Surface(
                color = PureWhite.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "SmartMatch Compatibility",
                            style = MaterialTheme.typography.labelMedium,
                            color = SmartCyanLight
                        )
                        Text(
                            text = when {
                                application.assignedHostelCode.isNotBlank() ->
                                    "Assigned: ${application.assignedHostelCode} Rm ${application.assignedRoomNumber} (${application.assignedBedNumber})"
                                application.recommendedHostelCode.isNotBlank() ->
                                    "Recommended: ${application.recommendedHostelCode} Rm ${application.recommendedRoomNumber}"
                                else -> "Waitlist Placement Needed"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite
                        )
                        Text(
                            text = "Submitted: $submittedDate • Tier: ${application.matchTier.replaceFirstChar { it.uppercase() }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.72f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(SmartCyan),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$displayScore%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureWhite
                            )
                            Text(
                                text = "FIT",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }
    }
}
