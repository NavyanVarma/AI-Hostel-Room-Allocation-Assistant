package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.WardenActivity
import com.example.data.model.AllocationApplication
import com.example.data.model.AuditLog
import com.example.data.model.Room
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

@Composable
fun AdminPortalScreen(
    applications: List<AllocationApplication>,
    rooms: List<Room>,
    auditLogs: List<AuditLog>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onSyncCatalog: () -> Unit,
    onApproveAllocation: (AllocationApplication, Room, String, String) -> Unit,
    onRejectApplication: (AllocationApplication, String) -> Unit
) {
    BackHandler(onBack = onBack)

    var reviewTarget by remember { mutableStateOf<AllocationApplication?>(null) }
    var selectedRoomId by remember { mutableStateOf("") }
    var bedNumber by remember { mutableStateOf("Bed-A") }
    var adminNotes by remember { mutableStateOf("") }

    if (reviewTarget != null) {
        val target = reviewTarget!!
        val compatibleRooms = rooms.filter {
            it.category.equals(target.gender, ignoreCase = true) && it.status == "available" && it.availableBeds > 0L
        }.sortedWith(
            compareByDescending<Room> { it.id == target.recommendedRoomId }
                .thenByDescending { it.floor == target.preferredFloor }
                .thenBy { kotlin.math.abs(it.floor - target.preferredFloor) }
                .thenBy { it.hostelCode }
                .thenBy { it.roomNumber.toIntOrNull() ?: Int.MAX_VALUE }
        )
        val activeRoom = compatibleRooms.firstOrNull { it.id == selectedRoomId }
            ?: compatibleRooms.firstOrNull { it.id == target.recommendedRoomId }
            ?: compatibleRooms.firstOrNull()

        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            title = { Text("Manual Room Approval") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${target.studentName} • AI Suggested: ${target.recommendedHostelCode} ${target.recommendedRoomNumber} (${target.matchScore}%)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (compatibleRooms.isEmpty()) {
                        Text(
                            text = "No available rooms in ${target.gender} wing right now.",
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text("Select / Override Room:", style = MaterialTheme.typography.labelLarge)
                        compatibleRooms.take(6).forEach { room ->
                            FilterChip(
                                selected = activeRoom?.id == room.id,
                                onClick = { selectedRoomId = room.id },
                                label = {
                                    Text("${room.hostelCode} Rm ${room.roomNumber} (F${room.floor} • ${room.acType} ${room.seater}S • ${room.availableBeds} open)")
                                }
                            )
                        }
                        OutlinedTextField(
                            value = bedNumber,
                            onValueChange = { bedNumber = it },
                            label = { Text("Bed Label (e.g. Bed-A, Bed-B)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = adminNotes,
                            onValueChange = { adminNotes = it },
                            label = { Text("Admin Verification Notes") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (activeRoom != null) {
                            onApproveAllocation(target, activeRoom, bedNumber, adminNotes)
                            reviewTarget = null
                        }
                    },
                    enabled = activeRoom != null && !isSubmitting
                ) {
                    Text("Confirm Allocation")
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewTarget = null }) { Text("Cancel") }
            }
        )
    }

    val pendingCount = applications.count { it.status in listOf("pending_review", "waitlisted", "change_requested") }
    val approvedCount = applications.count { it.status == "approved" }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideWeb = maxWidth >= 860.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = if (isWideWeb) 24.dp else 16.dp,
                vertical = if (isWideWeb) 20.dp else 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Navy Admin Web Banner
            item {
                Surface(
                    color = NavyDeep,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("admin_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Dashboard",
                                    tint = PureWhite
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Surface(
                                    color = NavyContainer,
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(
                                        text = "WARDEN & STAFF CONSOLE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SmartCyanLight,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Hostel Admin Approval Portal",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Manual allocation verification, bed override & real-time audit log",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.78f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        val context = LocalContext.current
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onSyncCatalog,
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = SmartCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("admin_sync_catalog_button")
                            ) {
                                Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync DB")
                            }
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(
                                        Intent(context, WardenActivity::class.java).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SmartCyanLight),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("open_dedicated_warden_app_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = SmartCyanLight, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Warden App", color = PureWhite)
                            }
                        }
                    }
                }
            }

            // 4-Card KPI Summary Bar
            item {
                AdminKpiBar(
                    isWideWeb = isWideWeb,
                    totalRequests = applications.size,
                    pendingQueue = pendingCount,
                    approvedCount = approvedCount,
                    auditCount = auditLogs.size
                )
            }

            if (isWideWeb) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.2f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ApplicationsQueueSection(
                                applications = applications,
                                isSubmitting = isSubmitting,
                                onReviewClick = { app ->
                                    selectedRoomId = app.recommendedRoomId
                                    bedNumber = app.assignedBedNumber.ifBlank { "Bed-A" }
                                    adminNotes = app.adminNotes
                                    reviewTarget = app
                                },
                                onDeclineClick = { app ->
                                    onRejectApplication(app, "Declined after Warden capacity review.")
                                }
                            )
                        }
                        Column(
                            modifier = Modifier.weight(0.8f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AuditHistorySection(auditLogs = auditLogs)
                        }
                    }
                }
            } else {
                item {
                    ApplicationsQueueSection(
                        applications = applications,
                        isSubmitting = isSubmitting,
                        onReviewClick = { app ->
                            selectedRoomId = app.recommendedRoomId
                            bedNumber = app.assignedBedNumber.ifBlank { "Bed-A" }
                            adminNotes = app.adminNotes
                            reviewTarget = app
                        },
                        onDeclineClick = { app ->
                            onRejectApplication(app, "Declined after Warden capacity review.")
                        }
                    )
                }
                item {
                    AuditHistorySection(auditLogs = auditLogs)
                }
            }
        }
    }
}

@Composable
private fun AdminKpiBar(
    isWideWeb: Boolean,
    totalRequests: Int,
    pendingQueue: Int,
    approvedCount: Int,
    auditCount: Int
) {
    if (isWideWeb) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AdminKpiCard("Total Requests", totalRequests.toString(), Icons.Filled.Assignment, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            AdminKpiCard("Pending / Waitlist", pendingQueue.toString(), Icons.Filled.PendingActions, WarningAmber, Modifier.weight(1f))
            AdminKpiCard("Approved Rooms", approvedCount.toString(), Icons.Filled.CheckCircle, AvailableGreen, Modifier.weight(1f))
            AdminKpiCard("Audit Entries", auditCount.toString(), Icons.Filled.History, SmartCyan, Modifier.weight(1f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiCard("Total Requests", totalRequests.toString(), Icons.Filled.Assignment, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                AdminKpiCard("Pending / Waitlist", pendingQueue.toString(), Icons.Filled.PendingActions, WarningAmber, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiCard("Approved Rooms", approvedCount.toString(), Icons.Filled.CheckCircle, AvailableGreen, Modifier.weight(1f))
                AdminKpiCard("Audit Entries", auditCount.toString(), Icons.Filled.History, SmartCyan, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier
                        .padding(9.dp)
                        .size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ApplicationsQueueSection(
    applications: List<AllocationApplication>,
    isSubmitting: Boolean,
    onReviewClick: (AllocationApplication) -> Unit,
    onDeclineClick: (AllocationApplication) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Student Applications (${applications.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            if (applications.isEmpty()) {
                Text(
                    text = "No student applications queued yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                applications.forEach { app ->
                    AdminApplicationCard(
                        app = app,
                        isSubmitting = isSubmitting,
                        onReviewClick = { onReviewClick(app) },
                        onDeclineClick = { onDeclineClick(app) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuditHistorySection(auditLogs: List<AuditLog>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, contentDescription = null, tint = SmartCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Allocation Audit History (${auditLogs.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            if (auditLogs.isEmpty()) {
                Text(
                    text = "No allocation audit actions recorded yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                auditLogs.take(15).forEach { log ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = log.action,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = SmartCyan
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = log.details, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "By ${log.adminEmail}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminApplicationCard(
    app: AllocationApplication,
    isSubmitting: Boolean,
    onReviewClick: () -> Unit,
    onDeclineClick: () -> Unit
) {
    val isPending = app.status in listOf("pending_review", "waitlisted", "change_requested")
    val (statusBg, statusFg) = when (app.status) {
        "approved" -> AvailableGreenBg to AvailableGreen
        "rejected" -> AlertRedBg to AlertRed
        else -> WarningAmberBg to WarningAmber
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = app.status.uppercase(),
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
            if (app.recommendedHostelCode.isNotBlank()) {
                Text(
                    text = "AI Recommendation: ${app.recommendedHostelCode} Room ${app.recommendedRoomNumber} (${app.matchScore}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = SmartCyan
                )
            }
            if (app.specialRequirements.isNotBlank()) {
                Text(
                    text = "Notes: ${app.specialRequirements}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onReviewClick,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (app.status == "approved") "Modify Room" else "Select & Approve")
                }
                if (isPending) {
                    OutlinedButton(
                        onClick = onDeclineClick,
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Decline")
                    }
                }
            }
        }
    }
}
