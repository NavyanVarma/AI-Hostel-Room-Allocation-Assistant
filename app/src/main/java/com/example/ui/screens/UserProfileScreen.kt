package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.StudentProfile
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmartCyan

private val DepartmentSuggestions = listOf(
    "Computer Science & Engineering",
    "Electronics & Communication",
    "Mechanical Engineering",
    "School of Business",
    "Biotechnology",
    "Civil Engineering"
)

private val YearOptions = listOf(
    "1st Year",
    "2nd Year",
    "3rd Year",
    "4th Year",
    "Postgraduate"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserProfileScreen(
    currentUserName: String,
    currentUserEmail: String,
    isAdmin: Boolean,
    profile: StudentProfile?,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onSaveProfile: (
        fullName: String,
        phone: String,
        registrationId: String,
        gender: String,
        program: String,
        department: String,
        year: String,
        bio: String,
        studyEnvironment: String,
        sleepSchedule: String,
        cleanlinessLevel: String
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    var isEditing by remember { mutableStateOf(false) }
    var awaitingSaveResult by remember { mutableStateOf(false) }

    val resolvedName = profile?.fullName?.ifBlank { currentUserName } ?: currentUserName
    val resolvedEmail = profile?.email?.ifBlank { currentUserEmail } ?: currentUserEmail

    var fullName by remember(profile?.fullName, currentUserName) { mutableStateOf(resolvedName) }
    var phone by remember(profile?.phone) { mutableStateOf(profile?.phone.orEmpty()) }
    var registrationId by remember(profile?.registrationId) { mutableStateOf(profile?.registrationId.orEmpty()) }
    var gender by remember(profile?.gender) { mutableStateOf(profile?.gender?.ifBlank { "Boys" } ?: "Boys") }
    var program by remember(profile?.program) { mutableStateOf(profile?.program.orEmpty()) }
    var department by remember(profile?.department) { mutableStateOf(profile?.department.orEmpty()) }
    var year by remember(profile?.year) { mutableStateOf(profile?.year.orEmpty()) }
    var bio by remember(profile?.bio) { mutableStateOf(profile?.bio.orEmpty()) }
    var studyEnv by remember(profile?.studyEnvironment) {
        mutableStateOf(profile?.studyEnvironment?.ifBlank { "Silent" } ?: "Silent")
    }
    var sleepSchedule by remember(profile?.sleepSchedule) {
        mutableStateOf(profile?.sleepSchedule?.ifBlank { "Balanced" } ?: "Balanced")
    }
    var cleanliness by remember(profile?.cleanlinessLevel) {
        mutableStateOf(profile?.cleanlinessLevel?.ifBlank { "High" } ?: "High")
    }

    LaunchedEffect(isSubmitting) {
        if (awaitingSaveResult && !isSubmitting) {
            awaitingSaveResult = false
            isEditing = false
        }
    }

    fun resetDraft() {
        fullName = profile?.fullName?.ifBlank { currentUserName } ?: currentUserName
        phone = profile?.phone.orEmpty()
        registrationId = profile?.registrationId.orEmpty()
        gender = profile?.gender?.ifBlank { "Boys" } ?: "Boys"
        program = profile?.program.orEmpty()
        department = profile?.department.orEmpty()
        year = profile?.year.orEmpty()
        bio = profile?.bio.orEmpty()
        studyEnv = profile?.studyEnvironment?.ifBlank { "Silent" } ?: "Silent"
        sleepSchedule = profile?.sleepSchedule?.ifBlank { "Balanced" } ?: "Balanced"
        cleanliness = profile?.cleanlinessLevel?.ifBlank { "High" } ?: "High"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header bar with Back and Edit/Cancel action
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("user_profile_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to portal"
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Student Profile",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Academic details, bio & hostel preferences",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!isEditing) {
                        Button(
                            onClick = { isEditing = true },
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Profile")
                        }
                    } else {
                        TextButton(
                            onClick = {
                                resetDraft()
                                isEditing = false
                            },
                            enabled = !isSubmitting,
                            modifier = Modifier.testTag("cancel_edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cancel")
                        }
                    }
                }
            }

            // Hero Identity Banner
            item {
                val initials = resolvedName
                    .trim()
                    .split(Regex("\\s+"))
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercaseChar().toString() }
                    .ifBlank { "ST" }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(NavyDeep, NavyContainer)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(SmartCyan),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = resolvedName.ifBlank { "Campus Student" },
                                            style = MaterialTheme.typography.titleLarge,
                                            color = PureWhite
                                        )
                                        Surface(
                                            color = if (isAdmin) SmartCyan else AvailableGreenBg,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (isAdmin) "ADMIN" else "VERIFIED",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isAdmin) PureWhite else AvailableGreen,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = resolvedEmail.ifBlank { "student@campus.edu" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IdentityBadge(
                                    icon = Icons.Filled.School,
                                    text = profile?.department?.ifBlank { "Department not set" } ?: "Department not set"
                                )
                                IdentityBadge(
                                    icon = Icons.Filled.CalendarMonth,
                                    text = profile?.year?.ifBlank { "Year not set" } ?: "Year not set"
                                )
                                if (!profile?.registrationId.isNullOrBlank()) {
                                    IdentityBadge(
                                        icon = Icons.Filled.Badge,
                                        text = "Reg: ${profile?.registrationId}"
                                    )
                                }
                                IdentityBadge(
                                    icon = Icons.Filled.Apartment,
                                    text = "${profile?.gender?.ifBlank { "Boys" } ?: "Boys"} Wing"
                                )
                            }
                        }
                    }
                }
            }

            if (!isEditing) {
                // Read-only details + short bio view
                item {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            AcademicDetailsCard(
                                profile = profile,
                                email = resolvedEmail,
                                modifier = Modifier.weight(1f)
                            )
                            BioAndPreferencesCard(
                                profile = profile,
                                onEditClick = { isEditing = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            BioAndPreferencesCard(
                                profile = profile,
                                onEditClick = { isEditing = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                            AcademicDetailsCard(
                                profile = profile,
                                email = resolvedEmail,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                // Interactive Edit Mode Card (persisted to Firestore /users/{uid})
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Edit Student Details",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (isWide) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = fullName,
                                        onValueChange = { fullName = it.take(100) },
                                        label = { Text("Full Name *") },
                                        singleLine = true,
                                        isError = fullName.isBlank(),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("profile_fullname_input")
                                    )
                                    OutlinedTextField(
                                        value = registrationId,
                                        onValueChange = { registrationId = it.take(40) },
                                        label = { Text("University Registration ID") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("profile_regid_input")
                                    )
                                }
                            } else {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it.take(100) },
                                    label = { Text("Full Name *") },
                                    singleLine = true,
                                    isError = fullName.isBlank(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("profile_fullname_input")
                                )
                                OutlinedTextField(
                                    value = registrationId,
                                    onValueChange = { registrationId = it.take(40) },
                                    label = { Text("University Registration ID") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("profile_regid_input")
                                )
                            }

                            // Department input + quick suggestions
                            Text(
                                text = "Department",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = department,
                                onValueChange = { department = it.take(100) },
                                label = { Text("Academic Department / School") },
                                placeholder = { Text("e.g., Computer Science & Engineering") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_department_input")
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DepartmentSuggestions.forEach { dept ->
                                    FilterChip(
                                        selected = department.equals(dept, ignoreCase = true),
                                        onClick = { department = dept },
                                        label = { Text(dept) }
                                    )
                                }
                            }

                            // Academic Year selector + custom input
                            Text(
                                text = "Academic Year",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                YearOptions.forEach { option ->
                                    FilterChip(
                                        selected = year.equals(option, ignoreCase = true),
                                        onClick = { year = option },
                                        label = { Text(option) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = year,
                                onValueChange = { year = it.take(30) },
                                label = { Text("Year of Study") },
                                placeholder = { Text("e.g., 2nd Year") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_year_input")
                            )

                            // Short Bio
                            Text(
                                text = "Short Bio",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = bio,
                                onValueChange = { bio = it.take(300) },
                                label = { Text("About You") },
                                placeholder = {
                                    Text("Share your study interests, hobbies, or roommate expectations...")
                                },
                                minLines = 3,
                                maxLines = 5,
                                supportingText = {
                                    Text("${bio.length}/300 characters")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_bio_input")
                            )

                            HorizontalDivider()

                            if (isWide) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = program,
                                        onValueChange = { program = it.take(100) },
                                        label = { Text("Degree / Program") },
                                        placeholder = { Text("e.g., B.Tech CSE (Hons)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { phone = it.take(30) },
                                        label = { Text("Contact Phone") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                OutlinedTextField(
                                    value = program,
                                    onValueChange = { program = it.take(100) },
                                    label = { Text("Degree / Program") },
                                    placeholder = { Text("e.g., B.Tech CSE (Hons)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it.take(30) },
                                    label = { Text("Contact Phone") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Text(
                                text = "Hostel Wing & Lifestyle",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Boys", "Girls").forEach { wing ->
                                    FilterChip(
                                        selected = gender == wing,
                                        onClick = { gender = wing },
                                        label = { Text("$wing Hostel") }
                                    )
                                }
                            }

                            Text(
                                text = "Study Environment",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Silent", "Moderate", "Group").forEach { option ->
                                    FilterChip(
                                        selected = studyEnv == option,
                                        onClick = { studyEnv = option },
                                        label = { Text(option) }
                                    )
                                }
                            }

                            Text(
                                text = "Sleep Schedule",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Early Bird", "Balanced", "Night Owl").forEach { option ->
                                    FilterChip(
                                        selected = sleepSchedule == option,
                                        onClick = { sleepSchedule = option },
                                        label = { Text(option) }
                                    )
                                }
                            }

                            Text(
                                text = "Cleanliness Preference",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("High", "Moderate", "Relaxed").forEach { option ->
                                    FilterChip(
                                        selected = cleanliness == option,
                                        onClick = { cleanliness = option },
                                        label = { Text(option) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        resetDraft()
                                        isEditing = false
                                    },
                                    enabled = !isSubmitting,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Cancel")
                                }
                                Button(
                                    onClick = {
                                        awaitingSaveResult = true
                                        onSaveProfile(
                                            fullName,
                                            phone,
                                            registrationId,
                                            gender,
                                            program,
                                            department,
                                            year,
                                            bio,
                                            studyEnv,
                                            sleepSchedule,
                                            cleanliness
                                        )
                                    },
                                    enabled = !isSubmitting && fullName.isNotBlank(),
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .testTag("save_user_profile_button")
                                ) {
                                    if (isSubmitting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Saving...")
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Save to Firestore")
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
private fun IdentityBadge(
    icon: ImageVector,
    text: String
) {
    Surface(
        color = PureWhite.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = PureWhite
            )
        }
    }
}

@Composable
private fun AcademicDetailsCard(
    profile: StudentProfile?,
    email: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Academic & Contact Details",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            ProfileDetailRow(
                icon = Icons.Filled.School,
                label = "Department",
                value = profile?.department?.ifBlank { "Not specified yet" } ?: "Not specified yet"
            )
            ProfileDetailRow(
                icon = Icons.Filled.CalendarMonth,
                label = "Academic Year",
                value = profile?.year?.ifBlank { "Not specified yet" } ?: "Not specified yet"
            )
            ProfileDetailRow(
                icon = Icons.Filled.MenuBook,
                label = "Degree / Program",
                value = profile?.program?.ifBlank { "Not specified yet" } ?: "Not specified yet"
            )
            ProfileDetailRow(
                icon = Icons.Filled.Badge,
                label = "Registration ID",
                value = profile?.registrationId?.ifBlank { "Not specified yet" } ?: "Not specified yet"
            )
            ProfileDetailRow(
                icon = Icons.Filled.Phone,
                label = "Contact Phone",
                value = profile?.phone?.ifBlank { "Not specified yet" } ?: "Not specified yet"
            )
            ProfileDetailRow(
                icon = Icons.Filled.Email,
                label = "University Email",
                value = email.ifBlank { "Not specified yet" }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BioAndPreferencesCard(
    profile: StudentProfile?,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = SmartCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "About & Bio",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                TextButton(onClick = onEditClick) {
                    Text("Edit")
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = profile?.bio?.ifBlank {
                        "No bio added yet. Tap Edit Profile to introduce yourself—your interests, study habits, and what you look for in a hostel wing."
                    } ?: "No bio added yet. Tap Edit Profile to add a short bio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(14.dp)
                )
            }

            HorizontalDivider()

            Text(
                text = "Hostel Lifestyle Profile",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PreferenceTag("Study: ${profile?.studyEnvironment?.ifBlank { "Silent" } ?: "Silent"}")
                PreferenceTag("Sleep: ${profile?.sleepSchedule?.ifBlank { "Balanced" } ?: "Balanced"}")
                PreferenceTag("Cleanliness: ${profile?.cleanlinessLevel?.ifBlank { "High" } ?: "High"}")
            }
        }
    }
}

@Composable
private fun ProfileDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SmartCyan,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PreferenceTag(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
