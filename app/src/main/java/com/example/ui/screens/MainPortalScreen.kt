package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.model.Hostel
import com.example.data.model.UiState
import com.example.data.seed.CampusCatalog
import com.example.ui.theme.CampusBackground
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmartCyan
import com.example.ui.theme.SmartCyanContainer
import com.example.ui.theme.SmartCyanLight
import com.example.ui.viewmodel.HostelViewModel

private enum class PortalTab(
    val label: String,
    val webTitle: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    EXPLORE("Explore", "Explore Hostels", Icons.Filled.Apartment, Icons.Outlined.Apartment, "nav_explore"),
    SMARTMATCH("SmartMatch", "SmartMatch AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_smartmatch"),
    ROOMMATES("Roommates", "Roommate Finder", Icons.Filled.Groups, Icons.Outlined.Groups, "nav_roommates"),
    COMPANION("AI Chat", "Hostel AI Companion", Icons.Filled.Chat, Icons.Outlined.Chat, "nav_ai_chat"),
    DASHBOARD("Dashboard", "Student Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard")
}

@Composable
fun MainPortalScreen(
    viewModel: HostelViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSignOutClick: () -> Unit
) {
    var activeTab by remember { mutableStateOf(PortalTab.EXPLORE) }
    var selectedHostel by remember { mutableStateOf<Hostel?>(null) }
    var showAdminPortal by remember { mutableStateOf(false) }
    var showUserProfile by remember { mutableStateOf(false) }

    val hostelsState by viewModel.hostelsState.collectAsStateWithLifecycle()
    val roomsState by viewModel.roomsState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val myAppsState by viewModel.myApplicationsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val adminAppsState by viewModel.adminApplicationsState.collectAsStateWithLifecycle()
    val auditLogsState by viewModel.auditLogsState.collectAsStateWithLifecycle()

    val preferenceInput by viewModel.preferenceInput.collectAsStateWithLifecycle()
    val smartMatchState by viewModel.smartMatchState.collectAsStateWithLifecycle()
    val aiInsightState by viewModel.aiInsightState.collectAsStateWithLifecycle()
    val roommateMatches by viewModel.roommateMatches.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatStreaming by viewModel.isChatStreaming.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val actionStatus by viewModel.actionStatus.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val hostels = (hostelsState as? UiState.Success)?.data ?: CampusCatalog.sampleHostels
    val rooms = (roomsState as? UiState.Success)?.data ?: CampusCatalog.sampleRooms
    val profile = (profileState as? UiState.Success)?.data
    val myApps = (myAppsState as? UiState.Success)?.data ?: emptyList()
    val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()
    val unreadCount = notifications.count { !it.read }
    val adminApps = (adminAppsState as? UiState.Success)?.data ?: emptyList()
    val auditLogs = (auditLogsState as? UiState.Success)?.data ?: emptyList()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionStatus) {
        val msg = actionStatus
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionStatus()
        }
    }

    val currentPageTitle = when {
        showAdminPortal && viewModel.isAdmin -> "Staff Admin Approval Portal"
        showUserProfile -> "Student Profile & Academic Bio"
        selectedHostel != null -> "${selectedHostel!!.code} • ${selectedHostel!!.name}"
        else -> activeTab.webTitle
    }

    val displayUserName = profile?.fullName?.ifBlank { viewModel.currentUserName }
        ?: viewModel.currentUserName.ifBlank { "Student" }
    val userInitials = displayUserName
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "ST" }

    val openBedsTotal = remember(rooms) { rooms.sumOf { it.availableBeds } }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isDesktopWeb = maxWidth >= 760.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                // Crisp SaaS Web Header Bar (for mobile/tablet; desktop renders sidebar + top breadcrumb bar)
                if (!isDesktopWeb) {
                    WebTopNavbar(
                        isDesktopWeb = false,
                        pageTitle = currentPageTitle,
                        openBedsTotal = openBedsTotal,
                        isAdmin = viewModel.isAdmin,
                        isDarkTheme = isDarkTheme,
                        userInitials = userInitials,
                        onToggleTheme = onToggleTheme,
                        onBrandClick = {
                            showAdminPortal = false
                            showUserProfile = false
                            selectedHostel = null
                            activeTab = PortalTab.EXPLORE
                        },
                        onOpenAdmin = {
                            selectedHostel = null
                            showUserProfile = false
                            showAdminPortal = true
                        },
                        onOpenProfile = {
                            showAdminPortal = false
                            selectedHostel = null
                            showUserProfile = true
                        },
                        onSignOutClick = onSignOutClick
                    )
                }
            },
            bottomBar = {
                if (!isDesktopWeb && selectedHostel == null && !showAdminPortal && !showUserProfile) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        PortalTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = {
                                    selectedHostel = null
                                    showAdminPortal = false
                                    showUserProfile = false
                                    activeTab = tab
                                },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = activeTab == tab,
                                        unreadCount = unreadCount
                                    )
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
                // Persistent Deep-Navy SaaS Web Sidebar on PC / Tablet screens
                if (isDesktopWeb) {
                    WebPortalSidebar(
                        activeTab = activeTab,
                        isShowingSubScreen = selectedHostel != null || showAdminPortal || showUserProfile,
                        showUserProfile = showUserProfile,
                        showAdminPortal = showAdminPortal,
                        isAdmin = viewModel.isAdmin,
                        isDarkTheme = isDarkTheme,
                        unreadCount = unreadCount,
                        userName = displayUserName,
                        userInitials = userInitials,
                        userSubtitle = listOfNotNull(
                            profile?.department?.takeIf { it.isNotBlank() },
                            profile?.year?.takeIf { it.isNotBlank() }
                        ).joinToString(" • ").ifBlank { viewModel.currentUserEmail },
                        onSelectTab = { tab ->
                            selectedHostel = null
                            showAdminPortal = false
                            showUserProfile = false
                            activeTab = tab
                        },
                        onOpenProfile = {
                            showAdminPortal = false
                            selectedHostel = null
                            showUserProfile = true
                        },
                        onOpenAdmin = {
                            selectedHostel = null
                            showUserProfile = false
                            showAdminPortal = true
                        },
                        onToggleTheme = onToggleTheme,
                        onSignOutClick = onSignOutClick
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (isDesktopWeb) {
                        WebTopNavbar(
                            isDesktopWeb = true,
                            pageTitle = currentPageTitle,
                            openBedsTotal = openBedsTotal,
                            isAdmin = viewModel.isAdmin,
                            isDarkTheme = isDarkTheme,
                            userInitials = userInitials,
                            onToggleTheme = onToggleTheme,
                            onBrandClick = {
                                showAdminPortal = false
                                showUserProfile = false
                                selectedHostel = null
                                activeTab = PortalTab.EXPLORE
                            },
                            onOpenAdmin = {
                                selectedHostel = null
                                showUserProfile = false
                                showAdminPortal = true
                            },
                            onOpenProfile = {
                                showAdminPortal = false
                                selectedHostel = null
                                showUserProfile = true
                            },
                            onSignOutClick = onSignOutClick
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 1280.dp)
                                .fillMaxSize()
                        ) {
                            when {
                                showAdminPortal && viewModel.isAdmin -> {
                                    AdminPortalScreen(
                                        applications = adminApps,
                                        rooms = rooms,
                                        auditLogs = auditLogs,
                                        isSubmitting = isSubmitting,
                                        onBack = { showAdminPortal = false },
                                        onSyncCatalog = { viewModel.syncCatalogToCloud() },
                                        onApproveAllocation = { app, room, bed, notes ->
                                            viewModel.adminApproveAllocation(app, room, bed, notes)
                                        },
                                        onRejectApplication = { app, reason ->
                                            viewModel.adminRejectApplication(app, reason)
                                        }
                                    )
                                }
                                showUserProfile -> {
                                    UserProfileScreen(
                                        currentUserName = viewModel.currentUserName,
                                        currentUserEmail = viewModel.currentUserEmail,
                                        isAdmin = viewModel.isAdmin,
                                        profile = profile,
                                        isSubmitting = isSubmitting,
                                        onBack = { showUserProfile = false },
                                        onSaveProfile = { name, phone, reg, g, prog, dept, yr, bio, study, sleep, clean ->
                                            viewModel.saveStudentProfile(
                                                fullName = name,
                                                phone = phone,
                                                registrationId = reg,
                                                gender = g,
                                                program = prog,
                                                department = dept,
                                                year = yr,
                                                bio = bio,
                                                studyEnvironment = study,
                                                sleepSchedule = sleep,
                                                cleanlinessLevel = clean
                                            )
                                        }
                                    )
                                }
                                selectedHostel != null -> {
                                    HostelDetailScreen(
                                        hostel = selectedHostel!!,
                                        rooms = rooms,
                                        onBack = { selectedHostel = null },
                                        onFindRoomWithAi = { wing ->
                                            viewModel.updatePreferenceInput { it.copy(gender = wing) }
                                            selectedHostel = null
                                            activeTab = PortalTab.SMARTMATCH
                                        }
                                    )
                                }
                                else -> {
                                    when (activeTab) {
                                        PortalTab.EXPLORE -> ExploreHostelsScreen(
                                            hostels = hostels,
                                            rooms = rooms,
                                            onHostelClick = { selectedHostel = it },
                                            onLaunchSmartMatch = { activeTab = PortalTab.SMARTMATCH },
                                            onOpenAiCompanion = { activeTab = PortalTab.COMPANION }
                                        )
                                        PortalTab.SMARTMATCH -> SmartMatchScreen(
                                            preferenceInput = preferenceInput,
                                            smartMatchState = smartMatchState,
                                            aiInsightState = aiInsightState,
                                            isSubmitting = isSubmitting,
                                            defaultRegistrationId = profile?.registrationId.orEmpty(),
                                            onUpdatePrefs = { viewModel.updatePreferenceInput(it) },
                                            onRunSmartMatch = { viewModel.runSmartMatch() },
                                            onSubmitApplication = { regId, selectedRoomCandidate ->
                                                viewModel.submitApplicationFromMatch(regId, selectedRoomCandidate)
                                            }
                                        )
                                        PortalTab.ROOMMATES -> RoommatesScreen(
                                            defaultDisplayName = profile?.fullName?.ifBlank { viewModel.currentUserName } ?: viewModel.currentUserName,
                                            matches = roommateMatches,
                                            isSubmitting = isSubmitting,
                                            onComputeMatches = { g, ac, s, study, sleep, clean ->
                                                viewModel.computeRoommateMatches(g, ac, s, study, sleep, clean)
                                            },
                                            onPublishProfile = { name, g, prog, ac, s, study, sleep, clean, bio ->
                                                viewModel.publishRoommateProfile(name, g, prog, ac, s, study, sleep, clean, bio)
                                            }
                                        )
                                        PortalTab.COMPANION -> AiCompanionScreen(
                                            messages = chatMessages,
                                            isStreaming = isChatStreaming,
                                            chatError = chatError,
                                            onSendMessage = { viewModel.sendChatMessage(it) }
                                        )
                                        PortalTab.DASHBOARD -> DashboardScreen(
                                            currentUserName = viewModel.currentUserName,
                                            currentUserEmail = viewModel.currentUserEmail,
                                            isAdmin = viewModel.isAdmin,
                                            profile = profile,
                                            applications = myApps,
                                            notifications = notifications,
                                            isSubmitting = isSubmitting,
                                            onSaveProfile = { name, phone, reg, g, prog, study, sleep, clean ->
                                                viewModel.saveStudentProfile(
                                                    fullName = name,
                                                    phone = phone,
                                                    registrationId = reg,
                                                    gender = g,
                                                    program = prog,
                                                    department = profile?.department.orEmpty(),
                                                    year = profile?.year.orEmpty(),
                                                    bio = profile?.bio.orEmpty(),
                                                    studyEnvironment = study,
                                                    sleepSchedule = sleep,
                                                    cleanlinessLevel = clean
                                                )
                                            },
                                            onRequestRoomChange = { id, reason ->
                                                viewModel.requestRoomChange(id, reason)
                                            },
                                            onMarkNotificationRead = { viewModel.markNotificationRead(it) },
                                            onOpenAdminPortal = { showAdminPortal = true },
                                            onOpenUserProfile = { showUserProfile = true }
                                        )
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

@Composable
private fun WebTopNavbar(
    isDesktopWeb: Boolean,
    pageTitle: String,
    openBedsTotal: Long,
    isAdmin: Boolean,
    isDarkTheme: Boolean,
    userInitials: String,
    onToggleTheme: () -> Unit,
    onBrandClick: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignOutClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = if (isDesktopWeb) {
            Modifier.fillMaxWidth()
        } else {
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        }
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isDesktopWeb) 24.dp else 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isDesktopWeb) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Portal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable(onClick = onBrandClick)
                        )
                        Text(
                            text = "  /  ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = pageTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "$openBedsTotal Open Beds Live",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onBrandClick)
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_hostel_logo,
                            contentDescription = "Hostel SmartMatch Logo",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Hostel SmartMatch",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = pageTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = SmartCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isDesktopWeb && isAdmin) {
                        OutlinedButton(
                            onClick = onOpenAdmin,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("topbar_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Admin Portal")
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isAdmin) "ADMIN" else "STUDENT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to Light Theme" else "Switch to Dark Theme",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Surface(
                        onClick = onOpenProfile,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("open_user_profile_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                start = 6.dp,
                                end = if (isDesktopWeb) 12.dp else 6.dp,
                                top = 5.dp,
                                bottom = 5.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(NavyPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = userInitials,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite
                                )
                            }
                            if (isDesktopWeb) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Profile",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onSignOutClick,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
        }
    }
}

@Composable
private fun WebPortalSidebar(
    activeTab: PortalTab,
    isShowingSubScreen: Boolean,
    showUserProfile: Boolean,
    showAdminPortal: Boolean,
    isAdmin: Boolean,
    isDarkTheme: Boolean,
    unreadCount: Int,
    userName: String,
    userInitials: String,
    userSubtitle: String,
    onSelectTab: (PortalTab) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAdmin: () -> Unit,
    onToggleTheme: () -> Unit,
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
                // Brand block
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.ic_hostel_logo,
                        contentDescription = "Hostel SmartMatch",
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Hostel SmartMatch",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "LPU Residence Portal",
                            style = MaterialTheme.typography.labelSmall,
                            color = SmartCyanLight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "NAVIGATION",
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite.copy(alpha = 0.52f),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )

                PortalTab.entries.forEach { tab ->
                    val selected = activeTab == tab && !isShowingSubScreen
                    SidebarNavItem(
                        label = tab.webTitle,
                        icon = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        selected = selected,
                        badgeCount = if (tab == PortalTab.DASHBOARD) unreadCount else 0,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier.testTag(tab.tag)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = PureWhite.copy(alpha = 0.12f))
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "ACCOUNT & STAFF",
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite.copy(alpha = 0.52f),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )

                SidebarNavItem(
                    label = "Student Profile",
                    icon = Icons.Filled.AccountCircle,
                    selected = showUserProfile,
                    badgeCount = 0,
                    onClick = onOpenProfile,
                    modifier = Modifier.testTag("sidebar_user_profile_button")
                )

                if (isAdmin) {
                    SidebarNavItem(
                        label = "Admin Approvals",
                        icon = Icons.Filled.AdminPanelSettings,
                        selected = showAdminPortal,
                        badgeCount = 0,
                        onClick = onOpenAdmin,
                        modifier = Modifier.testTag("sidebar_admin_button")
                    )
                }

                SidebarNavItem(
                    label = if (isDarkTheme) "Light Theme" else "Dark Theme",
                    icon = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    selected = false,
                    badgeCount = 0,
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("sidebar_theme_toggle_button")
                )
            }

            // Bottom User Summary Web Card
            Surface(
                color = NavyContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenProfile)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SmartCyan),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userInitials,
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userName,
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = userSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onSignOutClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                            tint = PureWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = if (selected) SmartCyan else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) PureWhite else PureWhite.copy(alpha = 0.78f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) PureWhite else PureWhite.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeCount > 0) {
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: PortalTab,
    selected: Boolean,
    unreadCount: Int
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab == PortalTab.DASHBOARD && unreadCount > 0) {
        BadgedBox(
            badge = { Badge { Text(unreadCount.toString()) } }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
