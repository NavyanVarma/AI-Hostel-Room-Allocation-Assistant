package com.example.ui.warden

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.UiState
import com.example.data.model.WardenDirectoryEntry
import com.example.data.seed.CampusCatalog
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmartCyan
import com.example.ui.theme.SmartCyanLight
import com.example.ui.viewmodel.WardenViewModel

private enum class WardenTab(
    val label: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    OVERVIEW("Home", "Warden Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "warden_nav_overview"),
    APPROVALS("Approvals", "Allocation Approvals", Icons.Filled.FactCheck, Icons.Outlined.FactCheck, "warden_nav_approvals"),
    INVENTORY("Inventory", "Room & Bed Inventory", Icons.Filled.Apartment, Icons.Outlined.Apartment, "warden_nav_inventory"),
    RESIDENTS("Residents", "Residents & Logs", Icons.Filled.Groups, Icons.Outlined.Groups, "warden_nav_residents")
}

@Composable
fun WardenPortalScreen(
    viewModel: WardenViewModel,
    activeWarden: WardenDirectoryEntry? = null,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenStudentApp: () -> Unit,
    onSignOutClick: () -> Unit
) {
    var currentWarden by remember(activeWarden) { mutableStateOf(activeWarden) }
    var activeTab by remember { mutableStateOf(WardenTab.OVERVIEW) }
    var selectedApplicationId by remember { mutableStateOf<String?>(null) }
    var inventoryBlockFilter by remember(currentWarden?.hostelCode) {
        mutableStateOf(currentWarden?.hostelCode ?: "All")
    }
    var residentsInitialSubTab by remember { mutableIntStateOf(0) }

    val hostelsState by viewModel.hostelsState.collectAsStateWithLifecycle()
    val roomsState by viewModel.roomsState.collectAsStateWithLifecycle()
    val appsState by viewModel.applicationsState.collectAsStateWithLifecycle()
    val studentsState by viewModel.studentsState.collectAsStateWithLifecycle()
    val auditLogsState by viewModel.auditLogsState.collectAsStateWithLifecycle()
    val roommateProfilesState by viewModel.roommateProfilesState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatStreaming by viewModel.isChatStreaming.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val actionStatus by viewModel.actionStatus.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val hostels = (hostelsState as? UiState.Success)?.data?.ifEmpty { CampusCatalog.sampleHostels }
        ?: CampusCatalog.sampleHostels
    val rooms = (roomsState as? UiState.Success)?.data?.ifEmpty { CampusCatalog.sampleRooms }
        ?: CampusCatalog.sampleRooms
    val applications = (appsState as? UiState.Success)?.data ?: emptyList()
    val students = (studentsState as? UiState.Success)?.data ?: emptyList()
    val auditLogs = (auditLogsState as? UiState.Success)?.data ?: emptyList()
    val roommateProfiles = (roommateProfilesState as? UiState.Success)?.data ?: CampusCatalog.sampleRoommates

    val selectedApplication = remember(applications, selectedApplicationId) {
        selectedApplicationId?.let { id -> applications.firstOrNull { it.id == id } }
    }

    val pendingBadge = applications.count {
        it.status in listOf("pending_review", "change_requested", "waitlisted")
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionStatus) {
        val msg = actionStatus
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionStatus()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 760.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (!isWide) {
                    val headerBrand = if (currentWarden != null) {
                        "${currentWarden!!.name} • ${currentWarden!!.hostelCode}"
                    } else {
                        "Hostel Warden"
                    }
                    WardenTopBar(
                        brandTitle = headerBrand,
                        pageTitle = if (selectedApplication != null) "Request Details" else activeTab.title,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onOpenStudentApp = onOpenStudentApp,
                        onSignOutClick = onSignOutClick
                    )
                }
            },
            bottomBar = {
                if (!isWide && selectedApplication == null) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        WardenTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    selectedApplicationId = null
                                    activeTab = tab
                                },
                                icon = {
                                    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
                                    if (tab == WardenTab.APPROVALS && pendingBadge > 0) {
                                        BadgedBox(badge = { Badge { Text(pendingBadge.toString()) } }) {
                                            Icon(icon, contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(icon, contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    WardenSidebar(
                        activeTab = activeTab,
                        pendingBadge = pendingBadge,
                        wardenTitle = currentWarden?.let { "${it.name} (${it.hostelCode})" } ?: "Authorized Warden",
                        wardenEmail = currentWarden?.let { "ID ${it.id} • ${viewModel.currentUserEmail}" }
                            ?: viewModel.currentUserEmail,
                        isDarkTheme = isDarkTheme,
                        onSelectTab = {
                            selectedApplicationId = null
                            activeTab = it
                        },
                        onToggleTheme = onToggleTheme,
                        onOpenStudentApp = onOpenStudentApp,
                        onSignOutClick = onSignOutClick
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 1280.dp)
                            .fillMaxSize()
                    ) {
                        if (selectedApplication != null) {
                            val studentProfile = remember(students, selectedApplication.userId) {
                                students.firstOrNull { it.userId == selectedApplication.userId }
                            }
                            WardenRequestDetailScreen(
                                application = selectedApplication,
                                studentProfile = studentProfile,
                                rooms = rooms,
                                roommateProfiles = roommateProfiles,
                                auditLogs = auditLogs,
                                isSubmitting = isSubmitting,
                                onBack = { selectedApplicationId = null },
                                onApproveAllocation = { app, room, bed, notes ->
                                    viewModel.approveAllocation(app, room, bed, notes)
                                },
                                onRejectApplication = { app, reason ->
                                    viewModel.rejectApplication(app, reason)
                                }
                            )
                        } else {
                            when (activeTab) {
                                WardenTab.OVERVIEW -> WardenOverviewTab(
                                    activeWarden = currentWarden,
                                    wardenDisplayName = viewModel.currentUserName,
                                    hostels = hostels,
                                    rooms = rooms,
                                    applications = applications,
                                    students = students,
                                    isSubmitting = isSubmitting,
                                    onSelectWardenProfile = { currentWarden = it },
                                    onSelectApplication = { selectedApplicationId = it.id },
                                    onSyncCatalog = { viewModel.syncCatalogToCloud() },
                                    onOpenApprovals = { activeTab = WardenTab.APPROVALS },
                                    onManageBlock = { blockCode ->
                                        inventoryBlockFilter = blockCode
                                        activeTab = WardenTab.INVENTORY
                                    },
                                    onOpenAiOps = {
                                        residentsInitialSubTab = 2
                                        activeTab = WardenTab.RESIDENTS
                                    }
                                )
                                WardenTab.APPROVALS -> WardenApprovalsTab(
                                    applications = applications,
                                    rooms = rooms,
                                    isLoading = appsState is UiState.Loading,
                                    errorMessage = (appsState as? UiState.Error)?.message,
                                    isSubmitting = isSubmitting,
                                    onSelectApplication = { selectedApplicationId = it.id },
                                    onApproveAllocation = { app, room, bed, notes ->
                                        viewModel.approveAllocation(app, room, bed, notes)
                                    },
                                    onRejectApplication = { app, reason ->
                                        viewModel.rejectApplication(app, reason)
                                    }
                                )
                            WardenTab.INVENTORY -> WardenInventoryScreen(
                                hostels = hostels,
                                rooms = rooms,
                                initialBlockFilter = inventoryBlockFilter,
                                isSubmitting = isSubmitting,
                                onUpdateRoom = { room, occupied, status, quietZone ->
                                    viewModel.updateRoomInventory(room, occupied, status, quietZone)
                                }
                            )
                                WardenTab.RESIDENTS -> WardenResidentsScreen(
                                    students = students,
                                    auditLogs = auditLogs,
                                    chatMessages = chatMessages,
                                    isChatStreaming = isChatStreaming,
                                    chatError = chatError,
                                    isSubmitting = isSubmitting,
                                    initialSubTab = residentsInitialSubTab,
                                    onSendNotice = { uid, name, title, msg ->
                                        viewModel.sendStudentNotice(uid, name, title, msg)
                                    },
                                    onSendAiMessage = { viewModel.sendWardenAiMessage(it) }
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
private fun WardenTopBar(
    brandTitle: String,
    pageTitle: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenStudentApp: () -> Unit,
    onSignOutClick: () -> Unit
) {
    Surface(
        color = NavyDeep,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                AsyncImage(
                    model = R.drawable.ic_hostel_logo,
                    contentDescription = "Hostel Warden Logo",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = brandTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pageTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = SmartCyanLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenStudentApp, modifier = Modifier.testTag("warden_topbar_student_app")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open Student App",
                        tint = SmartCyanLight
                    )
                }
                IconButton(onClick = onToggleTheme, modifier = Modifier.testTag("warden_theme_toggle")) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Toggle theme",
                        tint = PureWhite
                    )
                }
                IconButton(onClick = onSignOutClick, modifier = Modifier.testTag("warden_sign_out_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign out",
                        tint = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun WardenSidebar(
    activeTab: WardenTab,
    pendingBadge: Int,
    wardenTitle: String,
    wardenEmail: String,
    isDarkTheme: Boolean,
    onSelectTab: (WardenTab) -> Unit,
    onToggleTheme: () -> Unit,
    onOpenStudentApp: () -> Unit,
    onSignOutClick: () -> Unit
) {
    Surface(
        color = NavyDeep,
        modifier = Modifier
            .width(248.dp)
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.ic_hostel_logo,
                        contentDescription = "Hostel Warden",
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Hostel Warden",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Operations Console",
                            style = MaterialTheme.typography.labelSmall,
                            color = SmartCyanLight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                WardenTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { onSelectTab(tab) },
                        color = if (selected) SmartCyan else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(tab.tag)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite
                                )
                            }
                            if (tab == WardenTab.APPROVALS && pendingBadge > 0) {
                                Surface(color = PureWhite, shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        text = pendingBadge.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NavyDeep,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = PureWhite.copy(alpha = 0.14f))
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    onClick = onOpenStudentApp,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = SmartCyanLight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Open Student App", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                    }
                }
                Surface(
                    onClick = onToggleTheme,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(if (isDarkTheme) "Light Theme" else "Dark Theme", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                    }
                }
            }

            Surface(
                color = NavyContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(wardenTitle, style = MaterialTheme.typography.labelMedium, color = PureWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(wardenEmail, style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.75f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = onSignOutClick) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = PureWhite)
                    }
                }
            }
        }
    }
}
