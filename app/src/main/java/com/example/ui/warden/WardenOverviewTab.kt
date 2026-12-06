package com.example.ui.warden

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AllocationApplication
import com.example.data.model.Hostel
import com.example.data.model.Room
import com.example.data.model.StudentProfile
import com.example.data.model.WardenDirectoryEntry
import com.example.data.seed.CampusCatalog
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmartCyan
import com.example.ui.theme.SmartCyanLight
import com.example.ui.theme.WarningAmber

private val HOME_PENDING_STATUSES = setOf("pending_review", "change_requested", "waitlisted")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WardenOverviewTab(
    activeWarden: WardenDirectoryEntry?,
    wardenDisplayName: String,
    hostels: List<Hostel>,
    rooms: List<Room>,
    applications: List<AllocationApplication>,
    students: List<StudentProfile>,
    isSubmitting: Boolean,
    onSelectWardenProfile: (WardenDirectoryEntry) -> Unit,
    onSelectApplication: (AllocationApplication) -> Unit,
    onSyncCatalog: () -> Unit,
    onOpenApprovals: () -> Unit,
    onManageBlock: (String) -> Unit,
    onOpenAiOps: () -> Unit
) {
    var showHostelSwitcher by remember(activeWarden) { mutableStateOf(activeWarden == null) }

    val assignedHostel = remember(hostels, activeWarden) {
        activeWarden?.let { w -> hostels.firstOrNull { it.code.equals(w.hostelCode, ignoreCase = true) } }
    }
    val assignedRooms = remember(rooms, activeWarden) {
        if (activeWarden == null) emptyList()
        else rooms.filter { it.hostelCode.equals(activeWarden.hostelCode, ignoreCase = true) }
    }

    val allPendingApps = remember(applications) {
        applications.filter { it.status in HOME_PENDING_STATUSES }
            .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
    }
    val hostelPendingApps = remember(allPendingApps, activeWarden) {
        if (activeWarden == null) emptyList()
        else allPendingApps.filter { app ->
            app.recommendedHostelCode.equals(activeWarden.hostelCode, ignoreCase = true) ||
                app.assignedHostelCode.equals(activeWarden.hostelCode, ignoreCase = true) ||
                (app.recommendedHostelCode.isBlank() && app.gender.equals(activeWarden.category, ignoreCase = true))
        }
    }

    var filterToAssignedHostel by remember(activeWarden?.id, hostelPendingApps.size) {
        mutableStateOf(activeWarden != null && hostelPendingApps.isNotEmpty())
    }
    val displayedPendingApps = remember(filterToAssignedHostel, hostelPendingApps, allPendingApps) {
        if (filterToAssignedHostel) hostelPendingApps else allPendingApps
    }

    val pendingReviewCount = allPendingApps.count { it.status == "pending_review" }
    val transferCount = allPendingApps.count { it.status == "change_requested" }
    val waitlistCount = allPendingApps.count { it.status == "waitlisted" }
    val approvedCount = applications.count { it.status == "approved" }
    val totalOpenBeds = rooms.sumOf { it.availableBeds }
    val maintenanceRooms = rooms.count { it.status == "maintenance" }

    val orderedHostels = remember(hostels, activeWarden) {
        if (activeWarden == null) hostels
        else hostels.sortedByDescending { it.code.equals(activeWarden.hostelCode, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Personalized Warden Home Banner
        item {
            Surface(
                color = NavyDeep,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("warden_home_hero_card")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = NavyContainer,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = activeWarden?.let {
                                    "${it.hostelCode} · ${it.category.uppercase()} HOSTEL WARDEN"
                                } ?: "WARDEN HOME CONSOLE",
                                style = MaterialTheme.typography.labelSmall,
                                color = SmartCyanLight,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Button(
                            onClick = onSyncCatalog,
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(containerColor = SmartCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("warden_sync_db_button")
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync Catalog")
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Warden Badge",
                            tint = SmartCyanLight,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "Welcome, ${activeWarden?.name ?: wardenDisplayName.ifBlank { "Hostel Warden" }}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            Text(
                                text = activeWarden?.let {
                                    "Warden ID ${it.id} · @${it.username} · ${it.experienceYears} yrs experience"
                                } ?: "Select your assigned hostel below to pin its rooms and queue.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Text(
                        text = "${allPendingApps.size} pending requests ($pendingReviewCount new, $transferCount transfers, $waitlistCount waitlisted) · $maintenanceRooms rooms in maintenance",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.8f)
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenApprovals,
                            colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = NavyDeep),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("warden_home_review_pending_button")
                        ) {
                            Text("Review Queue (${allPendingApps.size})")
                        }
                        OutlinedButton(
                            onClick = onOpenAiOps,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SmartCyanLight),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SmartCyanLight, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Warden AI", color = PureWhite)
                        }
                        TextButton(
                            onClick = { showHostelSwitcher = !showHostelSwitcher },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("warden_home_switch_hostel_button")
                        ) {
                            Text(
                                text = if (activeWarden == null) "Choose Hostel" else "Switch Hostel",
                                color = SmartCyanLight,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (showHostelSwitcher) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CampusCatalog.wardenDirectory.forEach { entry ->
                                FilterChip(
                                    selected = activeWarden?.id == entry.id,
                                    onClick = {
                                        onSelectWardenProfile(entry)
                                        showHostelSwitcher = false
                                    },
                                    label = { Text("${entry.hostelCode} · ${entry.name}") },
                                    modifier = Modifier.testTag("warden_home_select_${entry.hostelCode.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Specific Assigned Hostel Card (e.g. BH-13)
        if (activeWarden != null) {
            item {
                AssignedHostelDetailCard(
                    warden = activeWarden,
                    hostel = assignedHostel,
                    blockRooms = assignedRooms,
                    onManageInventory = { onManageBlock(activeWarden.hostelCode) }
                )
            }
        }

        // 3. Pending Student Room Allotment Requests Summary
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pending Room Allotment Requests",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "$pendingReviewCount new · $transferCount room changes · $waitlistCount waitlisted",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = onOpenApprovals,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("warden_home_view_all_pending_button")
                    ) {
                        Text("View All")
                    }
                }

                if (activeWarden != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = filterToAssignedHostel,
                            onClick = { filterToAssignedHostel = true },
                            label = { Text("${activeWarden.hostelCode} (${hostelPendingApps.size})") },
                            modifier = Modifier.testTag("warden_home_pending_scope_hostel")
                        )
                        FilterChip(
                            selected = !filterToAssignedHostel,
                            onClick = { filterToAssignedHostel = false },
                            label = { Text("All Hostels (${allPendingApps.size})") },
                            modifier = Modifier.testTag("warden_home_pending_scope_all")
                        )
                    }
                }
            }
        }

        if (displayedPendingApps.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(color = AvailableGreenBg, shape = RoundedCornerShape(12.dp)) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "No pending requests",
                                tint = AvailableGreen,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (filterToAssignedHostel && activeWarden != null) {
                                    "No pending requests for ${activeWarden.hostelCode}"
                                } else {
                                    "All room allotment requests reviewed"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (filterToAssignedHostel && allPendingApps.isNotEmpty()) {
                                    "${allPendingApps.size} pending request(s) exist in other hostel blocks."
                                } else {
                                    "New student SmartMatch submissions appear here automatically."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            items(displayedPendingApps.take(5), key = { "home_pending_${it.id}" }) { app ->
                WardenPendingSummaryCard(
                    application = app,
                    onClick = { onSelectApplication(app) }
                )
            }
        }

        // 4. Campus KPI Tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WardenStatTile(
                        label = "Pending Queue",
                        value = allPendingApps.size.toString(),
                        icon = Icons.Filled.PendingActions,
                        accent = WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                    WardenStatTile(
                        label = "Open Beds",
                        value = totalOpenBeds.toString(),
                        icon = Icons.Filled.Bed,
                        accent = SmartCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WardenStatTile(
                        label = "Approved",
                        value = approvedCount.toString(),
                        icon = Icons.Filled.CheckCircle,
                        accent = AvailableGreen,
                        modifier = Modifier.weight(1f)
                    )
                    WardenStatTile(
                        label = "Students",
                        value = students.size.toString(),
                        icon = Icons.Filled.People,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. All Campus Hostels Occupancy Breakdown
        item {
            Text(
                text = "Campus Hostels Occupancy Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        items(orderedHostels, key = { it.id }) { hostel ->
            val isMyHostel = activeWarden?.hostelCode.equals(hostel.code, ignoreCase = true)
            val blockRooms = rooms.filter { it.hostelId == hostel.id }
            val totalBeds = blockRooms.sumOf { it.totalBeds }.coerceAtLeast(1L)
            val openBeds = blockRooms.sumOf { it.availableBeds }
            val occupiedBeds = (totalBeds - openBeds).coerceAtLeast(0L)
            val occupancyRatio = (occupiedBeds.toFloat() / totalBeds.toFloat()).coerceIn(0f, 1f)
            val maintCount = blockRooms.count { it.status == "maintenance" }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = if (isMyHostel) 1.5.dp else 1.dp,
                    color = if (isMyHostel) SmartCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Apartment, contentDescription = null, tint = SmartCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = hostel.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (isMyHostel) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "YOUR HOSTEL",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${hostel.category} Wing • ${hostel.wardenName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { onManageBlock(hostel.code) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Inventory")
                        }
                    }

                    LinearProgressIndicator(
                        progress = { occupancyRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = SmartCyan,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$occupiedBeds / $totalBeds beds occupied ($openBeds open)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (maintCount > 0) {
                            Text(
                                text = "$maintCount maint.",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber
                            )
                        }
                    }
                }
            }
        }

        if (transferCount > 0) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = WarningAmber)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "$transferCount Room Change Requests",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Students awaiting manual room transfer review.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(onClick = onOpenApprovals, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("Open")
                        }
                    }
                }
            }
        }
    }
}
