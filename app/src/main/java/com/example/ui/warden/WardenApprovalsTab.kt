package com.example.ui.warden

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AllocationApplication
import com.example.data.model.Room
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBg
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.SmartCyan
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg

private enum class RequestStatusTab(
    val labelRes: Int,
    val testTag: String
) {
    PENDING(R.string.warden_tab_pending, "warden_requests_tab_pending"),
    APPROVED(R.string.warden_tab_approved, "warden_requests_tab_approved"),
    REJECTED(R.string.warden_tab_rejected, "warden_requests_tab_rejected")
}

private val PENDING_STATUSES = setOf("pending_review", "change_requested", "waitlisted")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WardenApprovalsTab(
    applications: List<AllocationApplication>,
    rooms: List<Room>,
    isLoading: Boolean,
    errorMessage: String?,
    isSubmitting: Boolean,
    onSelectApplication: (AllocationApplication) -> Unit,
    onApproveAllocation: (AllocationApplication, Room, String, String) -> Unit,
    onRejectApplication: (AllocationApplication, String) -> Unit
) {
    var selectedStatusTab by remember { mutableStateOf(RequestStatusTab.PENDING) }
    var searchQuery by remember { mutableStateOf("") }

    var reviewTarget by remember { mutableStateOf<AllocationApplication?>(null) }
    var declineTarget by remember { mutableStateOf<AllocationApplication?>(null) }

    if (reviewTarget != null) {
        val target = reviewTarget!!
        WardenAssignRoomDialog(
            target = target,
            rooms = rooms,
            initialRoomId = target.assignedRoomId.ifBlank { target.recommendedRoomId },
            initialBedNumber = target.assignedBedNumber,
            initialNotes = target.adminNotes,
            isSubmitting = isSubmitting,
            onDismiss = { reviewTarget = null },
            onConfirm = { room, bed, notes ->
                onApproveAllocation(target, room, bed, notes)
                reviewTarget = null
            }
        )
    }

    if (declineTarget != null) {
        val target = declineTarget!!
        WardenRejectRequestDialog(
            target = target,
            isSubmitting = isSubmitting,
            onDismiss = { declineTarget = null },
            onConfirm = { reason ->
                onRejectApplication(target, reason)
                declineTarget = null
            }
        )
    }

    val roomById = remember(rooms) { rooms.associateBy { it.id } }

    val searchMatchedApps = remember(applications, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            applications
        } else {
            applications.filter { app ->
                app.studentName.lowercase().contains(q) ||
                    app.studentEmail.lowercase().contains(q) ||
                    app.registrationId.lowercase().contains(q) ||
                    app.recommendedHostelCode.lowercase().contains(q) ||
                    app.assignedHostelCode.lowercase().contains(q)
            }
        }
    }

    val tabCounts = remember(searchMatchedApps) {
        mapOf(
            RequestStatusTab.PENDING to searchMatchedApps.count { it.status in PENDING_STATUSES },
            RequestStatusTab.APPROVED to searchMatchedApps.count { it.status == "approved" },
            RequestStatusTab.REJECTED to searchMatchedApps.count { it.status == "rejected" }
        )
    }

    val filteredApps = remember(searchMatchedApps, selectedStatusTab) {
        searchMatchedApps.filter { app ->
            when (selectedStatusTab) {
                RequestStatusTab.PENDING -> app.status in PENDING_STATUSES
                RequestStatusTab.APPROVED -> app.status == "approved"
                RequestStatusTab.REJECTED -> app.status == "rejected"
            }
        }.sortedWith(
            compareBy<AllocationApplication> {
                when (it.status) {
                    "change_requested" -> 0
                    "pending_review" -> 1
                    "waitlisted" -> 2
                    "approved" -> 3
                    else -> 4
                }
            }.thenByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = selectedStatusTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            RequestStatusTab.entries.forEach { tab ->
                val selected = selectedStatusTab == tab
                val label = stringResource(tab.labelRes)
                val count = tabCounts[tab] ?: 0
                val (badgeBg, badgeFg) = when (tab) {
                    RequestStatusTab.PENDING -> WarningAmberBg to WarningAmber
                    RequestStatusTab.APPROVED -> AvailableGreenBg to AvailableGreen
                    RequestStatusTab.REJECTED -> AlertRedBg to AlertRed
                }
                Tab(
                    selected = selected,
                    onClick = { selectedStatusTab = tab },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(tab.testTag),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                color = if (selected) badgeBg else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = count.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) badgeFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (errorMessage != null) {
                item {
                    Surface(
                        color = AlertRedBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = AlertRed)
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = AlertRed
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search student, reg ID, or hostel code") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("warden_apps_clear_search")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warden_apps_search_input")
                )
            }

            if (isLoading && filteredApps.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (filteredApps.isEmpty()) {
                item {
                    val activeTabLabel = stringResource(selectedStatusTab.labelRes)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.AssignmentTurnedIn, contentDescription = null, tint = SmartCyan, modifier = Modifier.size(34.dp))
                            Text(
                                text = "No $activeTabLabel Room Requests",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (searchQuery.isNotBlank()) {
                                    "No $activeTabLabel requests matched \"$searchQuery\"."
                                } else {
                                    when (selectedStatusTab) {
                                        RequestStatusTab.PENDING -> "All pending requests have been reviewed."
                                        RequestStatusTab.APPROVED -> "No room requests have been approved yet."
                                        RequestStatusTab.REJECTED -> "No room requests have been rejected."
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredApps, key = { it.id }) { app ->
                    val isPending = app.status in PENDING_STATUSES
                    val recommendedRoom = roomById[app.recommendedRoomId]
                        ?.takeIf { it.status == "available" && it.availableBeds > 0L }
                    val (statusBg, statusFg) = when (app.status) {
                        "approved" -> AvailableGreenBg to AvailableGreen
                        "rejected" -> AlertRedBg to AlertRed
                        else -> WarningAmberBg to WarningAmber
                    }
                    val statusLabel = when (app.status) {
                        "pending_review" -> "PENDING"
                        "change_requested" -> "TRANSFER"
                        "waitlisted" -> "WAITLISTED"
                        "approved" -> "APPROVED"
                        "rejected" -> "REJECTED"
                        else -> app.status.uppercase()
                    }

                    Card(
                        onClick = { onSelectApplication(app) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("warden_request_card_${app.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${app.studentName} (${app.registrationId.ifBlank { "No Reg ID" }})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = app.studentEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(color = statusBg, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = statusLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusFg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = "Requested: ${app.gender} • ${app.acPreference} ${app.seaterPreference}-Seater • Floor ${app.preferredFloor}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Habits: ${app.studyEnvironment} Study • ${app.sleepSchedule} • ${app.cleanlinessLevel} Tidiness",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (app.recommendedHostelCode.isNotBlank()) {
                                Text(
                                    text = "SmartMatch AI: ${app.recommendedHostelCode} Rm ${app.recommendedRoomNumber} (${app.matchScore}% match)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SmartCyan
                                )
                            }
                            if (app.assignedHostelCode.isNotBlank()) {
                                Text(
                                    text = "Confirmed Allotment: ${app.assignedHostelCode} Rm ${app.assignedRoomNumber} (${app.assignedBedNumber})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AvailableGreen
                                )
                            }
                            if (app.specialRequirements.isNotBlank()) {
                                Text(
                                    text = "Student Notes: ${app.specialRequirements}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (app.adminNotes.isNotBlank()) {
                                Text(
                                    text = "Warden Note: ${app.adminNotes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "View Preferences & Compatibility",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "View request details",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            if (isPending && recommendedRoom != null) {
                                Button(
                                    onClick = {
                                        onApproveAllocation(
                                            app,
                                            recommendedRoom,
                                            "Bed-A",
                                            "Approved AI recommended room (${recommendedRoom.hostelCode} Rm ${recommendedRoom.roomNumber})."
                                        )
                                    },
                                    enabled = !isSubmitting,
                                    colors = ButtonDefaults.buttonColors(containerColor = AvailableGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("warden_quick_approve_${app.id}")
                                ) {
                                    Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Approve AI Pick (${recommendedRoom.hostelCode} Rm ${recommendedRoom.roomNumber})")
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { reviewTarget = app },
                                    enabled = !isSubmitting,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("warden_review_assign_${app.id}")
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (app.status == "approved") "Modify Allotment" else "Assign Room & Bed")
                                }
                                if (isPending) {
                                    OutlinedButton(
                                        onClick = { declineTarget = app },
                                        enabled = !isSubmitting,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("warden_reject_${app.id}")
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reject")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
