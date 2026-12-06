package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.CampusBackground
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SmartCyan

data class RegistrationDraft(
    val fullName: String = "",
    val registrationId: String = "",
    val phone: String = "",
    val program: String = "",
    val gender: String = "Boys",
    val studyEnvironment: String = "Silent",
    val sleepSchedule: String = "Balanced",
    val cleanlinessLevel: String = "High"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegistrationScreen(
    email: String,
    isEmailVerified: Boolean,
    initialDraft: RegistrationDraft,
    isSubmitting: Boolean,
    errorMessage: String?,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onCompleteRegistration: (RegistrationDraft) -> Unit,
    onSignOut: () -> Unit
) {
    var fullName by remember(initialDraft.fullName) { mutableStateOf(initialDraft.fullName) }
    var registrationId by remember(initialDraft.registrationId) { mutableStateOf(initialDraft.registrationId) }
    var phone by remember(initialDraft.phone) { mutableStateOf(initialDraft.phone) }
    var program by remember(initialDraft.program) { mutableStateOf(initialDraft.program) }
    var gender by remember(initialDraft.gender) { mutableStateOf(initialDraft.gender) }
    var studyEnv by remember(initialDraft.studyEnvironment) { mutableStateOf(initialDraft.studyEnvironment) }
    var sleepSchedule by remember(initialDraft.sleepSchedule) { mutableStateOf(initialDraft.sleepSchedule) }
    var cleanliness by remember(initialDraft.cleanlinessLevel) { mutableStateOf(initialDraft.cleanlinessLevel) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // PC Webpage Top Navbar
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
                            .size(36.dp)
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
                            text = "Student Onboarding & Registration",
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
                        modifier = Modifier.testTag("registration_theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to Light Theme" else "Switch to Dark Theme",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("registration_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Switch Google Account",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Switch Account")
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val isWideWebLayout = maxWidth >= 720.dp

            Row(
                modifier = Modifier
                    .widthIn(max = 1080.dp)
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isWideWebLayout) {
                    // Left Web Hero Panel
                    Card(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyDeep)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = R.drawable.img_campus_hero,
                                contentDescription = "Campus Hostel Residences",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                NavyDeep.copy(alpha = 0.55f),
                                                NavyDeep.copy(alpha = 0.94f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(28.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(color = SmartCyan, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "STEP 2 OF 2 • PROFILE VERIFICATION",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Text(
                                    text = "Complete Your Campus Housing Profile",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Your registration details configure SmartMatch AI room eligibility, hostel wing filtering, and roommate compatibility.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE0F2FE)
                                )
                            }
                        }
                    }
                }

                // Right Registration Form Card
                Card(
                    modifier = Modifier
                        .weight(1.1f)
                        .widthIn(max = 620.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Student Registration",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Verified Google Email Banner
                        Surface(
                            color = AvailableGreenBg.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isEmailVerified) Icons.Filled.CheckCircle else Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = AvailableGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isEmailVerified) "Verified Email (Google Auth)" else "Authenticated Account",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AvailableGreen
                                    )
                                    Text(
                                        text = email.ifBlank { "student@campus.edu" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        if (errorMessage != null) {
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name *") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reg_fullname_input")
                            )
                            OutlinedTextField(
                                value = registrationId,
                                onValueChange = { registrationId = it },
                                label = { Text("Registration ID *") },
                                leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reg_id_input")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = program,
                                onValueChange = { program = it },
                                label = { Text("Program & Year") },
                                leadingIcon = { Icon(Icons.Filled.School, contentDescription = null) },
                                placeholder = { Text("B.Tech CSE - Y2") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Phone Number") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text("Hostel Wing Eligibility *", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Boys", "Girls").forEach { wing ->
                                FilterChip(
                                    selected = gender == wing,
                                    onClick = { gender = wing },
                                    label = { Text("$wing Hostels") }
                                )
                            }
                        }

                        Text("Study & Sleep Preferences", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Silent", "Moderate", "Group").forEach { env ->
                                FilterChip(
                                    selected = studyEnv == env,
                                    onClick = { studyEnv = env },
                                    label = { Text("$env Study") }
                                )
                            }
                            listOf("Early Bird", "Balanced", "Night Owl").forEach { sleep ->
                                FilterChip(
                                    selected = sleepSchedule == sleep,
                                    onClick = { sleepSchedule = sleep },
                                    label = { Text(sleep) }
                                )
                            }
                        }

                        Text("Cleanliness Standard", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("High", "Moderate", "Relaxed").forEach { clean ->
                                FilterChip(
                                    selected = cleanliness == clean,
                                    onClick = { cleanliness = clean },
                                    label = { Text(clean) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                onCompleteRegistration(
                                    RegistrationDraft(
                                        fullName = fullName.trim(),
                                        registrationId = registrationId.trim(),
                                        phone = phone.trim(),
                                        program = program.trim(),
                                        gender = gender,
                                        studyEnvironment = studyEnv,
                                        sleepSchedule = sleepSchedule,
                                        cleanlinessLevel = cleanliness
                                    )
                                )
                            },
                            enabled = !isSubmitting && fullName.isNotBlank() && registrationId.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("complete_registration_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Saving Registration...")
                            } else {
                                Text("Save & Enter Hostel Portal")
                            }
                        }
                    }
                }
            }
        }
    }
}
