package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AllocationApplication
import com.example.data.model.StudentNotification
import com.example.data.model.StudentProfile
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBg
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmartCyan
import com.example.ui.theme.SmartCyanLight
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg

@Composable
fun DashboardScreen(
    currentUserName: String,
    currentUserEmail: String,
    isAdmin: Boolean,
    profile: StudentProfile?,
    applications: List<AllocationApplication>,
    notifications: List<StudentNotification>,
    isSubmitting: Boolean,
    onSaveProfile: (String, String, String, String, String, String, String, String) -> Unit,
    onRequestRoomChange: (String, String) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onOpenAdminPortal: () -> Unit,
    onOpenUserProfile: () -> Unit
) {
    var fullName by remember(profile?.fullName, currentUserName) {
        mutableStateOf(profile?.fullName?.ifBlank { currentUserName } ?: currentUserName)
    }
    var phone by remember(profile?.phone) { mutableStateOf(profile?.phone.orEmpty()) }
    var regId by remember(profile?.registrationId) { mutableStateOf(profile?.registrationId.orEmpty()) }
    var gender by remember(profile?.gender) { mutableStateOf(profile?.gender?.ifBlank { "Boys" } ?: "Boys") }
    var program by remember(profile?.program) { mutableStateOf(profile?.program.orEmpty()) }
    var studyEnv by remember(profile?.studyEnvironment) { mutableStateOf(profile?.studyEnvironment?.ifBlank { "Silent" } ?: "Silent") }
    var sleepSchedule by remember(profile?.sleepSchedule) { mutableStateOf(profile?.sleepSchedule?.ifBlank { "Balanced" } ?: "Balanced") }
    var cleanliness by remember(profile?.cleanlinessLevel) { mutableStateOf(profile?.cleanlinessLevel?.ifBlank { "High" } ?: "High") }

    var changeDialogAppId by remember { mutableStateOf<String?>(null) }
    var changeReason by remember { mutableStateOf("") }

    if (changeDialogAppId != null) {
        AlertDialog(
            onDismissRequest = { changeDialogAppId = null },
            title = { Text("Request Room Change") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Describe why you need a room or floor transfer for Warden review.")
                    OutlinedTextField(
                        value = changeReason,
                        onValueChange = { changeReason = it },
                        label = { Text("Reason for transfer") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = changeDialogAppId ?: return@Button
                        onRequestRoomChange(id, changeReason)
                        changeReason = ""
                        changeDialogAppId = null
                    },
                    enabled = changeReason.isNotBlank()
                ) {
                    Text("Submit Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { changeDialogAppId = null }) { Text("Cancel") }
            }
        )
    }

    val latestApp = applications.firstOrNull()
    val assignedApp = applications.firstOrNull { it.assignedRoomId.isNotBlank() }
    val unreadAlertsCount = notifications.count { !it.read }
    val latestStatusLabel = when (latestApp?.status) {
        "approved" -> "Approved"
        "rejected" -> "Declined"
        "change_requested" -> "Transfer Req"
        "waitlisted" -> "Waitlisted"
        null -> "No Request"
        else -> "Pending Review"
    }
    val assignedRoomLabel = if (assignedApp != null) {
        "${assignedApp.assignedHostelCode} • ${assignedApp.assignedRoomNumber}"
    } else {
        "Unassigned"
    }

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
            // SaaS Portal Hero Welcome Banner
            item {
                DashboardWebBanner(
                    displayName = fullName.ifBlank { currentUserName },
                    email = currentUserEmail,
                    regId = regId,
                    department = profile?.department.orEmpty(),
                    year = profile?.year.orEmpty(),
                    isAdmin = isAdmin,
                    onOpenAdminPortal = onOpenAdminPortal,
                    onOpenUserProfile = onOpenUserProfile
                )
            }

            // 4-Card KPI Summary Bar
            item {
                DashboardKpiBar(
                    isWideWeb = isWideWeb,
                    applicationsCount = applications.size,
                    latestStatus = latestStatusLabel,
                    assignedRoom = assignedRoomLabel,
                    unreadAlerts = unreadAlertsCount
                )
            }

            if (isWideWeb) {
                // 2-Column SaaS Web Workspace
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            AllocationStatusSection(
                                applications = applications,
                                onRequestChange = { changeDialogAppId = it }
                            )
                            NotificationsSection(
                                notifications = notifications,
                                onMarkRead = onMarkNotificationRead
                            )
                        }
                        Column(
                            modifier = Modifier.weight(0.9f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (isAdmin) {
                                AdminAccessWebCard(onOpenAdminPortal = onOpenAdminPortal)
                            }
                            StudentProfileWebCard(
                                currentUserEmail = currentUserEmail,
                                profile = profile,
                                fullName = fullName,
                                onFullNameChange = { fullName = it },
                                regId = regId,
                                onRegIdChange = { regId = it },
                                phone = phone,
                                onPhoneChange = { phone = it },
                                program = program,
                                onProgramChange = { program = it },
                                gender = gender,
                                onGenderChange = { gender = it },
                                isSubmitting = isSubmitting,
                                onOpenUserProfile = onOpenUserProfile,
                                onSave = {
                                    onSaveProfile(
                                        fullName,
                                        phone,
                                        regId,
                                        gender,
                                        program,
                                        studyEnv,
                                        sleepSchedule,
                                        cleanliness
                                    )
                                }
                            )
                        }
                    }
                }
            } else {
                // Compact Stack Layout
                if (isAdmin) {
                    item {
                        AdminAccessWebCard(onOpenAdminPortal = onOpenAdminPortal)
                    }
                }
                item {
                    AllocationStatusSection(
                        applications = applications,
                        onRequestChange = { changeDialogAppId = it }
                    )
                }
                item {
                    NotificationsSection(
                        notifications = notifications,
                        onMarkRead = onMarkNotificationRead
                    )
                }
                item {
                    StudentProfileWebCard(
                        currentUserEmail = currentUserEmail,
                        profile = profile,
                        fullName = fullName,
                        onFullNameChange = { fullName = it },
                        regId = regId,
                        onRegIdChange = { regId = it },
                        phone = phone,
                        onPhoneChange = { phone = it },
                        program = program,
                        onProgramChange = { program = it },
                        gender = gender,
                        onGenderChange = { gender = it },
                        isSubmitting = isSubmitting,
                        onOpenUserProfile = onOpenUserProfile,
                        onSave = {
                            onSaveProfile(
                                fullName,
                                phone,
                                regId,
                                gender,
                                program,
                                studyEnv,
                                sleepSchedule,
                                cleanliness
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardWebBanner(
    displayName: String,
    email: String,
    regId: String,
    department: String,
    year: String,
    isAdmin: Boolean,
    onOpenAdminPortal: () -> Unit,
    onOpenUserProfile: () -> Unit
) {
    Surface(
        color = NavyDeep,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = NavyContainer,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (isAdmin) "STUDENT & WARDEN PORTAL" else "STUDENT RESIDENCE PORTAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = SmartCyanLight,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Welcome back, ${displayName.ifBlank { "Student" }}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val metaParts = listOfNotNull(
                    email.takeIf { it.isNotBlank() },
                    regId.takeIf { it.isNotBlank() }?.let { "Reg: $it" },
                    listOfNotNull(
                        department.takeIf { it.isNotBlank() },
                        year.takeIf { it.isNotBlank() }
                    ).joinToString(" • ").takeIf { it.isNotBlank() }
                )
                Text(
                    text = metaParts.joinToString("  •  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.78f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenUserProfile,
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Bio")
                }
                if (isAdmin) {
                    Button(
                        onClick = onOpenAdminPortal,
                        colors = ButtonDefaults.buttonColors(containerColor = SmartCyan),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Warden Desk")
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardKpiBar(
    isWideWeb: Boolean,
    applicationsCount: Int,
    latestStatus: String,
    assignedRoom: String,
    unreadAlerts: Int
) {
    if (isWideWeb) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardKpiCard(
                label = "Applications",
                value = applicationsCount.toString(),
                icon = Icons.Filled.Assignment,
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            DashboardKpiCard(
                label = "Latest Status",
                value = latestStatus,
                icon = Icons.Filled.Verified,
                accent = SmartCyan,
                modifier = Modifier.weight(1f)
            )
            DashboardKpiCard(
                label = "Assigned Room",
                value = assignedRoom,
                icon = Icons.Filled.Bed,
                accent = AvailableGreen,
                modifier = Modifier.weight(1f)
            )
            DashboardKpiCard(
                label = "Unread Alerts",
                value = unreadAlerts.toString(),
                icon = Icons.Filled.Notifications,
                accent = if (unreadAlerts > 0) WarningAmber else MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardKpiCard(
                    label = "Applications",
                    value = applicationsCount.toString(),
                    icon = Icons.Filled.Assignment,
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                DashboardKpiCard(
                    label = "Latest Status",
                    value = latestStatus,
                    icon = Icons.Filled.Verified,
                    accent = SmartCyan,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardKpiCard(
                    label = "Assigned Room",
                    value = assignedRoom,
                    icon = Icons.Filled.Bed,
                    accent = AvailableGreen,
                    modifier = Modifier.weight(1f)
                )
                DashboardKpiCard(
                    label = "Unread Alerts",
                    value = unreadAlerts.toString(),
                    icon = Icons.Filled.Notifications,
                    accent = if (unreadAlerts > 0) WarningAmber else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DashboardKpiCard(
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
private fun AdminAccessWebCard(onOpenAdminPortal: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyPrimary),
        border = BorderStroke(1.dp, NavyContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hostel Administration Access",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Review SmartMatch applications, assign beds & inspect allocation audit logs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.82f)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = onOpenAdminPortal,
                colors = ButtonDefaults.buttonColors(containerColor = SmartCyan),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("open_admin_portal_button")
            ) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Admin")
            }
        }
    }
}

@Composable
private fun AllocationStatusSection(
    applications: List<AllocationApplication>,
    onRequestChange: (String) -> Unit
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
                text = "Allocation Status & Confirmed Room",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            if (applications.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "No room application submitted yet.",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Use SmartMatch AI in the sidebar to run a preference match and submit an application for Warden approval.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    applications.forEach { app ->
                        ApplicationStatusCard(
                            app = app,
                            onRequestChange = { onRequestChange(app.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsSection(
    notifications: List<StudentNotification>,
    onMarkRead: (String) -> Unit
) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = SmartCyan, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "${notifications.count { !it.read }} unread",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            if (notifications.isEmpty()) {
                Text(
                    text = "No notifications yet. Warden allocation updates will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                notifications.take(8).forEach { notif ->
                    Surface(
                        color = if (notif.read) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!notif.read) onMarkRead(notif.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = notif.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = notif.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!notif.read) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Filled.MarkEmailRead,
                                    contentDescription = "Mark read",
                                    tint = SmartCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentProfileWebCard(
    currentUserEmail: String,
    profile: StudentProfile?,
    fullName: String,
    onFullNameChange: (String) -> Unit,
    regId: String,
    onRegIdChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    program: String,
    onProgramChange: (String) -> Unit,
    gender: String,
    onGenderChange: (String) -> Unit,
    isSubmitting: Boolean,
    onOpenUserProfile: () -> Unit,
    onSave: () -> Unit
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Student Profile & Preferences",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                TextButton(
                    onClick = onOpenUserProfile,
                    modifier = Modifier.testTag("dashboard_open_user_profile_button")
                ) {
                    Text("Full Profile & Bio")
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            Text(
                text = "Signed in as $currentUserEmail",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!profile?.department.isNullOrBlank() || !profile?.year.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = listOfNotNull(
                            profile?.department?.takeIf { it.isNotBlank() },
                            profile?.year?.takeIf { it.isNotBlank() }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = onFullNameChange,
                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = regId,
                onValueChange = onRegIdChange,
                label = { Text("University Registration ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = onPhoneChange,
                label = { Text("Contact Phone") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = program,
                onValueChange = onProgramChange,
                label = { Text("Academic Program & Year") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Residential Wing",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Boys", "Girls").forEach { wing ->
                        FilterChip(
                            selected = gender == wing,
                            onClick = { onGenderChange(wing) },
                            label = { Text("$wing Hostel") }
                        )
                    }
                }
            }

            Button(
                onClick = onSave,
                enabled = !isSubmitting && fullName.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_student_profile_button")
            ) {
                Text("Save Student Profile")
            }
        }
    }
}

@Composable
private fun ApplicationStatusCard(
    app: AllocationApplication,
    onRequestChange: () -> Unit
) {
    val (bg, fg, label) = when (app.status) {
        "approved" -> Triple(AvailableGreenBg, AvailableGreen, "ADMIN APPROVED")
        "rejected" -> Triple(AlertRedBg, AlertRed, "DECLINED")
        "change_requested" -> Triple(WarningAmberBg, WarningAmber, "CHANGE REQUESTED")
        "waitlisted" -> Triple(WarningAmberBg, WarningAmber, "WAITLISTED")
        else -> Triple(WarningAmberBg, WarningAmber, "PENDING ADMIN REVIEW")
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
                Text(
                    text = "${app.gender} • ${app.acPreference} ${app.seaterPreference}-Seater (Floor ${app.preferredFloor})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (app.recommendedHostelCode.isNotBlank()) {
                Text(
                    text = "SmartMatch Suggestion: ${app.recommendedHostelCode} Room ${app.recommendedRoomNumber} (${app.matchScore}% match)",
                    style = MaterialTheme.typography.bodySmall,
                    color = SmartCyan
                )
            }

            if (app.assignedRoomId.isNotBlank()) {
                Surface(
                    color = AvailableGreenBg.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = AvailableGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Confirmed Room: ${app.assignedHostelCode} • Room ${app.assignedRoomNumber} (${app.assignedBedNumber})",
                                style = MaterialTheme.typography.titleSmall,
                                color = AvailableGreen,
                                fontWeight = FontWeight.Bold
                            )
                            if (app.adminNotes.isNotBlank()) {
                                Text(
                                    text = "Admin Note: ${app.adminNotes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            if (app.status == "approved") {
                OutlinedButton(
                    onClick = onRequestChange,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Request Room Change")
                }
            }
        }
    }
}
