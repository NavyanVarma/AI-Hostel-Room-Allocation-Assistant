package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.RoommateCompatibilityMatch
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmartCyan
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoommatesScreen(
    defaultDisplayName: String,
    matches: List<RoommateCompatibilityMatch>,
    isSubmitting: Boolean,
    onComputeMatches: (String, String, Int, String, String, String) -> Unit,
    onPublishProfile: (String, String, String, String, Int, String, String, String, String) -> Unit
) {
    var displayName by remember(defaultDisplayName) { mutableStateOf(defaultDisplayName.ifBlank { "Student" }) }
    var gender by remember { mutableStateOf("Boys") }
    var program by remember { mutableStateOf("B.Tech CSE - Year 2") }
    var acPref by remember { mutableStateOf("AC") }
    var seater by remember { mutableIntStateOf(2) }
    var studyEnv by remember { mutableStateOf("Silent") }
    var sleepSchedule by remember { mutableStateOf("Early Bird") }
    var cleanliness by remember { mutableStateOf("High") }
    var bio by remember { mutableStateOf("") }

    LaunchedEffect(gender, acPref, seater, studyEnv, sleepSchedule, cleanliness) {
        onComputeMatches(gender, acPref, seater, studyEnv, sleepSchedule, cleanliness)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideWeb = maxWidth >= 860.dp

        if (isWideWeb) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RoommatesWebHeader()

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        RoommateProfileBuilderCard(
                            displayName = displayName,
                            onDisplayNameChange = { displayName = it },
                            gender = gender,
                            onGenderChange = { gender = it },
                            program = program,
                            onProgramChange = { program = it },
                            acPref = acPref,
                            onAcPrefChange = { acPref = it },
                            studyEnv = studyEnv,
                            onStudyEnvChange = { studyEnv = it },
                            sleepSchedule = sleepSchedule,
                            onSleepScheduleChange = { sleepSchedule = it },
                            cleanliness = cleanliness,
                            onCleanlinessChange = { cleanliness = it },
                            bio = bio,
                            onBioChange = { bio = it },
                            isSubmitting = isSubmitting,
                            onRecalculate = { onComputeMatches(gender, acPref, seater, studyEnv, sleepSchedule, cleanliness) },
                            onPublish = { onPublishProfile(displayName, gender, program, acPref, seater, studyEnv, sleepSchedule, cleanliness, bio) }
                        )
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Compatible Roommate Matches (${matches.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(matches, key = { it.profile.userId.ifBlank { it.profile.id } }) { match ->
                            RoommateMatchCard(match)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { RoommatesWebHeader() }
                item {
                    RoommateProfileBuilderCard(
                        displayName = displayName,
                        onDisplayNameChange = { displayName = it },
                        gender = gender,
                        onGenderChange = { gender = it },
                        program = program,
                        onProgramChange = { program = it },
                        acPref = acPref,
                        onAcPrefChange = { acPref = it },
                        studyEnv = studyEnv,
                        onStudyEnvChange = { studyEnv = it },
                        sleepSchedule = sleepSchedule,
                        onSleepScheduleChange = { sleepSchedule = it },
                        cleanliness = cleanliness,
                        onCleanlinessChange = { cleanliness = it },
                        bio = bio,
                        onBioChange = { bio = it },
                        isSubmitting = isSubmitting,
                        onRecalculate = { onComputeMatches(gender, acPref, seater, studyEnv, sleepSchedule, cleanliness) },
                        onPublish = { onPublishProfile(displayName, gender, program, acPref, seater, studyEnv, sleepSchedule, cleanliness, bio) }
                    )
                }
                item {
                    Text(
                        text = "Compatible Roommate Matches (${matches.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(matches, key = { it.profile.userId.ifBlank { it.profile.id } }) { match ->
                    RoommateMatchCard(match)
                }
            }
        }
    }
}

@Composable
private fun RoommatesWebHeader() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(NavyDeep, NavyContainer)))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Groups,
                    contentDescription = null,
                    tint = SmartCyan
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Roommate Compatibility Engine",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Compare study habits, sleep schedules, and cleanliness standards to find compatible roommates—without exposing private contact PII.",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.88f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoommateProfileBuilderCard(
    displayName: String,
    onDisplayNameChange: (String) -> Unit,
    gender: String,
    onGenderChange: (String) -> Unit,
    program: String,
    onProgramChange: (String) -> Unit,
    acPref: String,
    onAcPrefChange: (String) -> Unit,
    studyEnv: String,
    onStudyEnvChange: (String) -> Unit,
    sleepSchedule: String,
    onSleepScheduleChange: (String) -> Unit,
    cleanliness: String,
    onCleanlinessChange: (String) -> Unit,
    bio: String,
    onBioChange: (String) -> Unit,
    isSubmitting: Boolean,
    onRecalculate: () -> Unit,
    onPublish: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Your Lifestyle Profile",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Boys", "Girls").forEach { wing ->
                    FilterChip(
                        selected = gender == wing,
                        onClick = { onGenderChange(wing) },
                        label = { Text("$wing Wing") }
                    )
                }
                listOf("AC", "Non-AC").forEach { ac ->
                    FilterChip(
                        selected = acPref == ac,
                        onClick = { onAcPrefChange(ac) },
                        label = { Text(if (ac == "Non-AC") "Air-Cooled" else "AC") }
                    )
                }
            }

            Text("Study Environment", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Silent", "Moderate", "Group").forEach { env ->
                    FilterChip(selected = studyEnv == env, onClick = { onStudyEnvChange(env) }, label = { Text(env) })
                }
            }

            Text("Sleep Schedule", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Early Bird", "Balanced", "Night Owl").forEach { sleep ->
                    FilterChip(selected = sleepSchedule == sleep, onClick = { onSleepScheduleChange(sleep) }, label = { Text(sleep) })
                }
            }

            Text("Cleanliness", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("High", "Moderate", "Relaxed").forEach { clean ->
                    FilterChip(selected = cleanliness == clean, onClick = { onCleanlinessChange(clean) }, label = { Text(clean) })
                }
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = onDisplayNameChange,
                label = { Text("Display Name (Public Alias)") },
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
            OutlinedTextField(
                value = bio,
                onValueChange = onBioChange,
                label = { Text("Short Lifestyle Bio") },
                placeholder = { Text("e.g. Early riser, uses headphones, enjoys tidy study desk") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRecalculate,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Recalculate")
                }
                Button(
                    onClick = onPublish,
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("publish_roommate_profile_button")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publish")
                }
            }
        }
    }
}

@Composable
private fun RoommateMatchCard(match: RoommateCompatibilityMatch) {
    val profile = match.profile
    val scoreColor = when {
        match.compatibilityScore >= 80 -> AvailableGreen
        match.compatibilityScore >= 60 -> SmartCyan
        else -> WarningAmber
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${profile.program.ifBlank { "University Student" }} • ${profile.acPreference} ${profile.seaterPreference}-Seater",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(color = AvailableGreenBg, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "${match.compatibilityScore}% Match",
                        style = MaterialTheme.typography.labelLarge,
                        color = scoreColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (profile.bio.isNotBlank()) {
                Text(
                    text = "\"${profile.bio}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = match.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            match.sharedHighlights.forEach { highlight ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = AvailableGreen, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = highlight, style = MaterialTheme.typography.bodySmall, color = AvailableGreen)
                }
            }
            match.watchOuts.forEach { watch ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = watch, style = MaterialTheme.typography.bodySmall, color = WarningAmber)
                }
            }
        }
    }
}
