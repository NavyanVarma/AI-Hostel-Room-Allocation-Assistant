package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.WardenActivity
import com.example.data.firebase.GoogleSignInButton
import com.example.data.model.WardenDirectoryEntry
import com.example.data.seed.CampusCatalog
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SmartCyan

@Composable
fun AuthScreen(
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onRegistrationDraftReady: (RegistrationDraft) -> Unit = {},
    onAuthSuccess: () -> Unit
) {
    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Student Login, 1 = Warden Login, 2 = Register
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Warden Login identifier
    var wardenIdentifier by remember { mutableStateOf("") }

    // Pre-sign-in Registration fields
    var regFullName by remember { mutableStateOf("") }
    var regId by remember { mutableStateOf("") }
    var regProgram by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regGender by remember { mutableStateOf("Boys") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // PC Webpage Header Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = R.drawable.ic_hostel_logo,
                        contentDescription = "Hostel SmartMatch Logo",
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Hostel SmartMatch",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "University Residence & Allocation Portal",
                            style = MaterialTheme.typography.labelSmall,
                            color = SmartCyan
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("auth_theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to Light Theme" else "Switch to Dark Theme",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = SmartCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Campus ID + Google Auth",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

        // Responsive Split-Pane Webpage Body
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val isWidePcLayout = maxWidth >= 700.dp

            if (isWidePcLayout) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 1120.dp)
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Web Portal Showcase Pane
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyDeep)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = R.drawable.img_campus_hero,
                                contentDescription = "University hostel campus",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                NavyDeep.copy(alpha = 0.45f),
                                                NavyDeep.copy(alpha = 0.94f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(28.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(color = SmartCyan, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "6 CAMPUS HOSTELS · BH 13–15 & GH 6–8",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Text(
                                    text = "AI Hostel Room Allocation Assistant",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Explore BH & GH residences, compute SmartMatch AI room scores, compare compatible roommates, and track Admin-verified bed assignments.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE0F2FE)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FeatureHighlightRow(
                                    icon = Icons.Filled.AutoAwesome,
                                    title = "SmartMatch AI Scoring",
                                    subtitle = "AC/Non-AC, seater, floor & quiet zones — zero full rooms.",
                                    lightMode = false
                                )
                                FeatureHighlightRow(
                                    icon = Icons.Filled.Groups,
                                    title = "Roommate Compatibility",
                                    subtitle = "Match study habits, sleep cycle & cleanliness.",
                                    lightMode = false
                                )
                                FeatureHighlightRow(
                                    icon = Icons.Filled.Shield,
                                    title = "Warden-Verified Allotments",
                                    subtitle = "Dedicated wardens across BH-13, BH-14, BH-15 & GH-6, GH-7, GH-8.",
                                    lightMode = false
                                )
                            }
                        }
                    }

                    // Right Login / Registration Card
                    Box(
                        modifier = Modifier
                            .weight(0.95f)
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        AuthFormCard(
                            selectedMode = selectedMode,
                            onModeChange = {
                                selectedMode = it
                                errorMessage = null
                            },
                            wardenIdentifier = wardenIdentifier,
                            onWardenIdentifierChange = {
                                wardenIdentifier = it
                                if (errorMessage != null) errorMessage = null
                            },
                            regFullName = regFullName,
                            onRegFullNameChange = { regFullName = it },
                            regId = regId,
                            onRegIdChange = { regId = it },
                            regProgram = regProgram,
                            onRegProgramChange = { regProgram = it },
                            regPhone = regPhone,
                            onRegPhoneChange = { regPhone = it },
                            regGender = regGender,
                            onRegGenderChange = { regGender = it },
                            errorMessage = errorMessage,
                            onClearError = { errorMessage = null },
                            onAuthSuccess = {
                                errorMessage = null
                                if (selectedMode == 2) {
                                    onRegistrationDraftReady(
                                        RegistrationDraft(
                                            fullName = regFullName.trim(),
                                            registrationId = regId.trim(),
                                            phone = regPhone.trim(),
                                            program = regProgram.trim(),
                                            gender = regGender
                                        )
                                    )
                                }
                                onAuthSuccess()
                            },
                            onAuthError = { errorMessage = it }
                        )
                    }
                }
            } else {
                // Compact / Portrait Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(20.dp))
                    ) {
                        AsyncImage(
                            model = R.drawable.img_campus_hero,
                            contentDescription = "University hostel campus",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, NavyDeep.copy(alpha = 0.9f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "HOSTEL SMARTMATCH · 6 HOSTELS",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF7DD3FC)
                            )
                            Text(
                                text = "AI Room Allocation Portal",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    AuthFormCard(
                        selectedMode = selectedMode,
                        onModeChange = {
                            selectedMode = it
                            errorMessage = null
                        },
                        wardenIdentifier = wardenIdentifier,
                        onWardenIdentifierChange = {
                            wardenIdentifier = it
                            if (errorMessage != null) errorMessage = null
                        },
                        regFullName = regFullName,
                        onRegFullNameChange = { regFullName = it },
                        regId = regId,
                        onRegIdChange = { regId = it },
                        regProgram = regProgram,
                        onRegProgramChange = { regProgram = it },
                        regPhone = regPhone,
                        onRegPhoneChange = { regPhone = it },
                        regGender = regGender,
                        onRegGenderChange = { regGender = it },
                        errorMessage = errorMessage,
                        onClearError = { errorMessage = null },
                        onAuthSuccess = {
                            errorMessage = null
                            if (selectedMode == 2) {
                                onRegistrationDraftReady(
                                    RegistrationDraft(
                                        fullName = regFullName.trim(),
                                        registrationId = regId.trim(),
                                        phone = regPhone.trim(),
                                        program = regProgram.trim(),
                                        gender = regGender
                                    )
                                )
                            }
                            onAuthSuccess()
                        },
                        onAuthError = { errorMessage = it },
                        modifier = Modifier.widthIn(max = 560.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AuthFormCard(
    selectedMode: Int,
    onModeChange: (Int) -> Unit,
    wardenIdentifier: String,
    onWardenIdentifierChange: (String) -> Unit,
    regFullName: String,
    onRegFullNameChange: (String) -> Unit,
    regId: String,
    onRegIdChange: (String) -> Unit,
    regProgram: String,
    onRegProgramChange: (String) -> Unit,
    regPhone: String,
    onRegPhoneChange: (String) -> Unit,
    regGender: String,
    onRegGenderChange: (String) -> Unit,
    errorMessage: String?,
    onClearError: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val matchedWarden = remember(wardenIdentifier) {
        CampusCatalog.findWarden(wardenIdentifier)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val tabItems = listOf(
                Triple(0, stringResource(R.string.student_login), "tab_student_login"),
                Triple(1, stringResource(R.string.warden_login), "tab_warden_login"),
                Triple(2, "Register", "tab_register")
            )
            PrimaryTabRow(
                selectedTabIndex = selectedMode,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
            ) {
                tabItems.forEach { (index, label, tag) ->
                    Tab(
                        selected = selectedMode == index,
                        onClick = { onModeChange(index) },
                        modifier = Modifier.testTag(tag),
                        text = {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (selectedMode == index) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            when (selectedMode) {
                0 -> {
                    RoleHeaderRow(
                        icon = Icons.Filled.School,
                        title = stringResource(R.string.student_login),
                        subtitle = "Hostel SmartMatch · Direct Google Sign-In",
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Students sign in directly with Google—no Warden ID required. First-time students complete their profile and registration details right after signing in.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    RoleAccessScopeCard(
                        title = "What Student Login Unlocks",
                        bullets = listOf(
                            "Browse all 6 hostels (BH-13, BH-14, BH-15 & GH-6, GH-7, GH-8)",
                            "Compute SmartMatch AI room scores & view compatible roommates",
                            "Submit room requests and track Warden-verified bed allotments"
                        ),
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                }

                1 -> {
                    RoleHeaderRow(
                        icon = Icons.Filled.AdminPanelSettings,
                        title = stringResource(R.string.warden_login),
                        subtitle = "Hostel Warden Console · Staff ID + Google Auth",
                        accentColor = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Wardens enter their assigned Warden ID (12501–12506) or username (e.g. arjun.bh13), then verify with an authorized Warden Google account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = wardenIdentifier,
                        onValueChange = onWardenIdentifierChange,
                        label = { Text("Warden ID or Username") },
                        placeholder = { Text("e.g. 12501 or arjun.bh13") },
                        leadingIcon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("warden_id_input")
                    )

                    Text(
                        text = "Campus Wardens Directory",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CampusCatalog.wardenDirectory.forEach { warden ->
                            FilterChip(
                                selected = matchedWarden?.id == warden.id,
                                onClick = {
                                    onWardenIdentifierChange(warden.id)
                                    onClearError()
                                },
                                label = { Text("${warden.hostelCode} · ${warden.id}") },
                                modifier = Modifier.testTag("warden_chip_${warden.id}")
                            )
                        }
                    }

                    if (matchedWarden != null) {
                        WardenDirectoryPreviewCard(warden = matchedWarden)
                    }

                    RoleAccessScopeCard(
                        title = "What Warden Login Unlocks",
                        bullets = listOf(
                            "Filter & review Pending, Approved, and Rejected room requests",
                            "Inspect student study habits, preferences & compatibility scores",
                            "Approve or reject allotments, assign beds & manage rooms"
                        ),
                        accentColor = MaterialTheme.colorScheme.secondary
                    )
                }

                else -> {
                    Text(
                        text = "New Student Registration",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Enter your student details below, then verify your email via Google Sign-In to create your campus profile.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = regFullName,
                            onValueChange = onRegFullNameChange,
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_reg_name_input")
                        )
                        OutlinedTextField(
                            value = regId,
                            onValueChange = onRegIdChange,
                            label = { Text("Registration ID") },
                            leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_reg_id_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = regProgram,
                            onValueChange = onRegProgramChange,
                            label = { Text("Program & Year") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = regPhone,
                            onValueChange = onRegPhoneChange,
                            label = { Text("Phone Number") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Wing:", style = MaterialTheme.typography.labelLarge)
                        listOf("Boys", "Girls").forEach { wing ->
                            FilterChip(
                                selected = regGender == wing,
                                onClick = { onRegGenderChange(wing) },
                                label = { Text("$wing Hostels") }
                            )
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = SmartCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Student Login opens the Student Portal directly with Google. Warden Login verifies your Warden ID (12501–12506) + authorized staff Google account to open the Hostel Warden console.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            when (selectedMode) {
                0 -> {
                    GoogleSignInButton(
                        onBeforeClick = {
                            onClearError()
                            true
                        },
                        onAuthSuccess = onAuthSuccess,
                        onAuthError = onAuthError,
                        label = "${stringResource(R.string.student_login)} with Google",
                        icon = Icons.Filled.School,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        buttonTestTag = "student_login_button"
                    )
                }

                1 -> {
                    GoogleSignInButton(
                        onBeforeClick = {
                            if (matchedWarden == null) {
                                onAuthError("Enter a valid Warden ID (12501–12506) or username (e.g. arjun.bh13).")
                                false
                            } else {
                                onClearError()
                                true
                            }
                        },
                        onAuthSuccess = {
                            val activeWarden = CampusCatalog.findWarden(wardenIdentifier)
                            onAuthSuccess()
                            context.startActivity(
                                Intent(context, WardenActivity::class.java).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    activeWarden?.let { putExtra(WardenActivity.EXTRA_WARDEN_ID, it.id) }
                                }
                            )
                        },
                        onAuthError = onAuthError,
                        label = stringResource(R.string.warden_login),
                        icon = Icons.Filled.AdminPanelSettings,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        buttonTestTag = "warden_login_button"
                    )
                }

                else -> {
                    GoogleSignInButton(
                        onBeforeClick = {
                            if (regFullName.trim().length < 2 || regId.trim().length < 4) {
                                onAuthError("Enter your Full Name and valid Registration ID (at least 4 characters).")
                                false
                            } else {
                                onClearError()
                                true
                            }
                        },
                        onAuthSuccess = onAuthSuccess,
                        onAuthError = onAuthError,
                        label = "Register & ${stringResource(R.string.student_login)}",
                        icon = Icons.Filled.School,
                        buttonTestTag = "student_register_login_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleHeaderRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun RoleAccessScopeCard(
    title: String,
    bullets: List<String>,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accentColor.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            bullets.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun WardenDirectoryPreviewCard(
    warden: WardenDirectoryEntry,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("warden_directory_preview_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Apartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = warden.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "${warden.designation} · ${warden.hostelCode} (${warden.category} Hostel) · ${warden.department}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Warden ID: ${warden.id} · @${warden.username} · ${warden.experienceYears} yrs exp · ${warden.assignedFloors} floors · ${warden.assignedRooms} rooms",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FeatureHighlightRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    lightMode: Boolean
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (lightMode) SmartCyan.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (lightMode) SmartCyan else Color(0xFF7DD3FC),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (lightMode) MaterialTheme.colorScheme.onSurface else Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (lightMode) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFFCBD5E1)
            )
        }
    }
}
