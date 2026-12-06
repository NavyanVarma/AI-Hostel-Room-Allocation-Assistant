package com.example.ui.warden

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Hostel
import com.example.data.model.Room
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBg
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.SmartCyan
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg

@Composable
fun WardenInventoryScreen(
    hostels: List<Hostel>,
    rooms: List<Room>,
    initialBlockFilter: String,
    isSubmitting: Boolean,
    onUpdateRoom: (Room, Long, String, Boolean) -> Unit
) {
    var selectedBlock by remember(initialBlockFilter) { mutableStateOf(initialBlockFilter) }
    var selectedStatus by remember { mutableStateOf("All") }
    var roomQuery by remember { mutableStateOf("") }

    var editingRoom by remember { mutableStateOf<Room?>(null) }
    var editOccupiedBeds by remember { mutableLongStateOf(0L) }
    var editStatus by remember { mutableStateOf("available") }
    var editQuietZone by remember { mutableStateOf(false) }

    if (editingRoom != null) {
        val room = editingRoom!!
        AlertDialog(
            onDismissRequest = { editingRoom = null },
            title = { Text("Manage ${room.hostelCode} Room ${room.roomNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "${room.acType} • ${room.seater}-Seater • Floor ${room.floor} • INR ${room.monthlyFee}/mo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text("Occupied Beds (${editOccupiedBeds}/${room.totalBeds})", style = MaterialTheme.typography.labelLarge)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { editOccupiedBeds = (editOccupiedBeds - 1L).coerceAtLeast(0L) },
                            enabled = editOccupiedBeds > 0L,
                            modifier = Modifier.size(48.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease occupied beds")
                        }
                        Text(
                            text = "$editOccupiedBeds occupied • ${(room.totalBeds - editOccupiedBeds).coerceAtLeast(0L)} open",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { editOccupiedBeds = (editOccupiedBeds + 1L).coerceAtMost(room.totalBeds) },
                            enabled = editOccupiedBeds < room.totalBeds,
                            modifier = Modifier.size(48.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase occupied beds")
                        }
                    }

                    Text("Room Operational Status", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("available", "full", "maintenance").forEach { st ->
                            FilterChip(
                                selected = editStatus == st,
                                onClick = {
                                    editStatus = st
                                    if (st == "full") {
                                        editOccupiedBeds = room.totalBeds
                                    } else if (st == "available" && editOccupiedBeds >= room.totalBeds) {
                                        editOccupiedBeds = (room.totalBeds - 1L).coerceAtLeast(0L)
                                    }
                                },
                                label = { Text(st.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Quiet Study Zone", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "Enforce silent study hours after 10 PM",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = editQuietZone,
                            onCheckedChange = { editQuietZone = it }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateRoom(room, editOccupiedBeds, editStatus, editQuietZone)
                        editingRoom = null
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier.testTag("warden_save_room_button")
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingRoom = null }) { Text("Cancel") }
            }
        )
    }

    val filteredRooms = remember(rooms, selectedBlock, selectedStatus, roomQuery) {
        val q = roomQuery.trim().lowercase()
        rooms.filter { r ->
            val blockOk = selectedBlock == "All" || r.hostelCode.equals(selectedBlock, ignoreCase = true)
            val statusOk = when (selectedStatus) {
                "Available" -> r.status == "available" && r.availableBeds > 0L
                "Full" -> r.status == "full" || (r.status == "available" && r.availableBeds == 0L)
                "Maintenance" -> r.status == "maintenance"
                else -> true
            }
            val queryOk = q.isEmpty() ||
                r.roomNumber.lowercase().contains(q) ||
                r.hostelCode.lowercase().contains(q) ||
                "f${r.floor}".contains(q)
            blockOk && statusOk && queryOk
        }.take(120)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Room & Bed Inventory Control",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = roomQuery,
                        onValueChange = { roomQuery = it },
                        label = { Text("Search Room # or Floor (e.g. 304, F3)") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("warden_room_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedBlock == "All",
                                onClick = { selectedBlock = "All" },
                                label = { Text("All Blocks") }
                            )
                        }
                        items(hostels, key = { it.id }) { hostel ->
                            FilterChip(
                                selected = selectedBlock == hostel.code,
                                onClick = { selectedBlock = hostel.code },
                                label = { Text(hostel.code) }
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("All", "Available", "Full", "Maintenance")) { st ->
                            FilterChip(
                                selected = selectedStatus == st,
                                onClick = { selectedStatus = st },
                                label = { Text(st) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    Text(
                        text = "Showing ${filteredRooms.size} rooms (capped at 120 per filter for speed)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(filteredRooms, key = { it.id }) { room ->
            WardenRoomCard(
                room = room,
                isSubmitting = isSubmitting,
                onManageClick = {
                    editingRoom = room
                    editOccupiedBeds = room.occupiedBeds
                    editStatus = room.status
                    editQuietZone = room.quietZone
                }
            )
        }
    }
}

@Composable
private fun WardenRoomCard(
    room: Room,
    isSubmitting: Boolean,
    onManageClick: () -> Unit
) {
    val (bg, fg) = when (room.status) {
        "available" -> AvailableGreenBg to AvailableGreen
        "maintenance" -> AlertRedBg to AlertRed
        else -> WarningAmberBg to WarningAmber
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${room.hostelCode} • Rm ${room.roomNumber}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = room.status.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = fg,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (room.quietZone) {
                        Icon(
                            imageVector = Icons.Filled.VolumeOff,
                            contentDescription = "Quiet Zone",
                            tint = SmartCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "Floor ${room.floor} • ${room.acType} • ${room.seater}-Seater • ${room.category} Wing",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Bed,
                        contentDescription = null,
                        tint = SmartCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${room.occupiedBeds}/${room.totalBeds} occupied • ${room.availableBeds} open",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))
            OutlinedButton(
                onClick = onManageClick,
                enabled = !isSubmitting,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Manage")
            }
        }
    }
}
