package com.example.ui.warden

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AllocationApplication
import com.example.data.model.Room
import com.example.ui.theme.AlertRed
import com.example.ui.theme.SmartCyan
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WardenAssignRoomDialog(
    target: AllocationApplication,
    rooms: List<Room>,
    initialRoomId: String,
    initialBedNumber: String,
    initialNotes: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Room, String, String) -> Unit
) {
    var selectedRoomId by remember(target.id, initialRoomId) { mutableStateOf(initialRoomId) }
    var bedNumber by remember(target.id, initialBedNumber) {
        mutableStateOf(initialBedNumber.ifBlank { "Bed-A" })
    }
    var adminNotes by remember(target.id, initialNotes) { mutableStateOf(initialNotes) }

    val compatibleRooms = remember(rooms, target) {
        rooms.filter {
            it.category.equals(target.gender, ignoreCase = true) &&
                it.status == "available" &&
                it.availableBeds > 0L
        }.sortedWith(
            compareByDescending<Room> { it.id == target.recommendedRoomId }
                .thenByDescending { it.floor == target.preferredFloor }
                .thenBy { abs(it.floor - target.preferredFloor) }
                .thenBy { it.hostelCode }
                .thenBy { it.roomNumber.toIntOrNull() ?: Int.MAX_VALUE }
        )
    }

    val activeRoom = compatibleRooms.firstOrNull { it.id == selectedRoomId }
        ?: compatibleRooms.firstOrNull { it.id == target.recommendedRoomId }
        ?: compatibleRooms.firstOrNull()

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("Confirm Student Allotment") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${target.studentName} • ${target.gender} Wing • ${target.acPreference} ${target.seaterPreference}S",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lifestyle: ${target.studyEnvironment} • ${target.sleepSchedule} • ${target.cleanlinessLevel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (target.recommendedHostelCode.isNotBlank()) {
                    Text(
                        text = "AI SmartMatch: ${target.recommendedHostelCode} Rm ${target.recommendedRoomNumber} (${target.matchScore}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = SmartCyan
                    )
                }
                if (compatibleRooms.isEmpty()) {
                    Text(
                        text = "No available rooms in ${target.gender} wing right now.",
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Text("Select / Override Room:", style = MaterialTheme.typography.labelLarge)
                    compatibleRooms.take(8).forEach { room ->
                        FilterChip(
                            selected = activeRoom?.id == room.id,
                            onClick = { selectedRoomId = room.id },
                            label = {
                                Text("${room.hostelCode} Rm ${room.roomNumber} (F${room.floor} • ${room.acType} ${room.seater}S • ${room.availableBeds} open)")
                            }
                        )
                    }

                    val bedOptions = remember(activeRoom?.seater) {
                        val count = (activeRoom?.seater ?: 2L).coerceIn(1L, 6L).toInt()
                        (0 until count).map { idx -> "Bed-${'A' + idx}" }
                    }
                    Text("Assign Bed Slot:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        bedOptions.forEach { slot ->
                            FilterChip(
                                selected = bedNumber == slot,
                                onClick = { bedNumber = slot },
                                label = { Text(slot) }
                            )
                        }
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
                        label = { Text("Warden Verification Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (activeRoom != null) {
                        onConfirm(activeRoom, bedNumber, adminNotes)
                    }
                },
                enabled = activeRoom != null && !isSubmitting,
                modifier = Modifier.testTag("warden_confirm_approve_button")
            ) {
                Text(if (isSubmitting) "Saving..." else "Confirm Allotment")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WardenRejectRequestDialog(
    target: AllocationApplication,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var declineReason by remember(target.id) {
        mutableStateOf("Declined after Warden capacity review.")
    }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("Reject Room Request") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select or enter a rejection reason for ${target.studentName}:",
                    style = MaterialTheme.typography.bodySmall
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "Requested room tier currently full.",
                        "Pending hostel fee / document clearance.",
                        "Wing mismatch — please resubmit."
                    ).forEach { template ->
                        AssistChip(
                            onClick = { declineReason = template },
                            label = { Text(template) }
                        )
                    }
                }
                OutlinedTextField(
                    value = declineReason,
                    onValueChange = { declineReason = it },
                    label = { Text("Rejection Reason") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warden_reject_reason_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(declineReason.trim().ifBlank { "Declined after Warden capacity review." })
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                modifier = Modifier.testTag("warden_confirm_reject_button")
            ) {
                Text(if (isSubmitting) "Updating..." else "Confirm Reject")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) { Text("Cancel") }
        }
    )
}
