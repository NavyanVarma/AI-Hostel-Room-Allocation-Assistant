package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.RoomMatchCandidate
import com.example.data.model.RoomPreferenceInput
import com.example.data.model.SmartMatchResult
import com.example.data.model.UiState
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmartCyan
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartMatchScreen(
    preferenceInput: RoomPreferenceInput,
    smartMatchState: UiState<SmartMatchResult>?,
    aiInsightState: UiState<String>,
    isSubmitting: Boolean,
    defaultRegistrationId: String,
    onUpdatePrefs: ((RoomPreferenceInput) -> RoomPreferenceInput) -> Unit,
    onRunSmartMatch: () -> Unit,
    onSubmitApplication: (String, RoomMatchCandidate?) -> Unit
) {
    var registrationId by remember(defaultRegistrationId) { mutableStateOf(defaultRegistrationId) }

    val availableFacilities = listOf(
        "High-Speed Wi-Fi",
        "Study Table & Chair",
        "Studio Apartment (AC)",
        "Attached Washroom",
        "Geyser & Almirah",
        "In-House Mess",
        "Tuck Shop & Laundry",
        "24x7 Power Backup",
        "Elevator Access"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideWeb = maxWidth >= 860.dp

        if (isWideWeb) {
            // Desktop / PC 2-Column Split Workspace
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SmartMatchWebHeader()

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SmartMatchPreferenceCard(
                            preferenceInput = preferenceInput,
                            registrationId = registrationId,
                            availableFacilities = availableFacilities,
                            onRegistrationIdChange = { registrationId = it },
                            onUpdatePrefs = onUpdatePrefs,
                            onRunSmartMatch = onRunSmartMatch
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (smartMatchState is UiState.Success) {
                            SmartMatchResultCard(
                                result = smartMatchState.data,
                                aiInsightState = aiInsightState,
                                isSubmitting = isSubmitting,
                                onSubmitApplication = { chosen -> onSubmitApplication(registrationId, chosen) }
                            )
                        } else {
                            SmartMatchPlaceholderPanel(onRunSmartMatch = onRunSmartMatch)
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
                item { SmartMatchWebHeader() }
                item {
                    SmartMatchPreferenceCard(
                        preferenceInput = preferenceInput,
                        registrationId = registrationId,
                        availableFacilities = availableFacilities,
                        onRegistrationIdChange = { registrationId = it },
                        onUpdatePrefs = onUpdatePrefs,
                        onRunSmartMatch = onRunSmartMatch
                    )
                }
                if (smartMatchState is UiState.Success) {
                    item {
                        SmartMatchResultCard(
                            result = smartMatchState.data,
                            aiInsightState = aiInsightState,
                            isSubmitting = isSubmitting,
                            onSubmitApplication = { chosen -> onSubmitApplication(registrationId, chosen) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartMatchWebHeader() {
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
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = SmartCyan
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SmartMatch AI Room Assistant",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Configure your wing, cooling, seater capacity, floor (1–10), and study routine. SmartMatch AI checks live capacity, never recommends full rooms, and sends your selection for Admin approval.",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.88f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartMatchPreferenceCard(
    preferenceInput: RoomPreferenceInput,
    registrationId: String,
    availableFacilities: List<String>,
    onRegistrationIdChange: (String) -> Unit,
    onUpdatePrefs: ((RoomPreferenceInput) -> RoomPreferenceInput) -> Unit,
    onRunSmartMatch: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "1. Room & Wing Preferences",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text("Hostel Wing", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Boys", "Girls").forEach { wing ->
                    FilterChip(
                        selected = preferenceInput.gender == wing,
                        onClick = { onUpdatePrefs { it.copy(gender = wing) } },
                        label = { Text("$wing Hostel") }
                    )
                }
            }

            Text("Climate Control", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("AC" to "AC (Free Unit Slab)", "Non-AC" to "Air-Cooled / Non-AC").forEach { (ac, label) ->
                    FilterChip(
                        selected = preferenceInput.acPreference == ac,
                        onClick = {
                            val defaultSeater = if (ac == "Non-AC" && preferenceInput.seaterPreference < 3) 4 else preferenceInput.seaterPreference
                            onUpdatePrefs { it.copy(acPreference = ac, seaterPreference = defaultSeater) }
                        },
                        label = { Text(label) }
                    )
                }
            }

            Text(
                text = if (preferenceInput.acPreference == "Non-AC") "Occupancy (Air-Cooled: 2, 3, 4 & 5–8/6-Seater)" else "Occupancy (AC Standard & Studio Apartments)",
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val seaterOptions = if (preferenceInput.acPreference == "Non-AC") listOf(2, 3, 4, 6) else listOf(1, 2, 3, 4)
                seaterOptions.forEach { seater ->
                    FilterChip(
                        selected = preferenceInput.seaterPreference == seater,
                        onClick = { onUpdatePrefs { it.copy(seaterPreference = seater) } },
                        label = { Text("$seater-Seater") }
                    )
                }
            }

            val floorNum = preferenceInput.preferredFloor.coerceIn(1, 10)
            val startRoom = floorNum * 100 + 1
            val endRoom = floorNum * 100 + 25
            Text(
                text = if (floorNum == 10) {
                    "Preferred Floor: Floor 10 (Studio Apartments $startRoom–$endRoom)"
                } else {
                    "Preferred Floor: Floor $floorNum (Rooms $startRoom–$endRoom)"
                },
                style = MaterialTheme.typography.labelLarge
            )
            Slider(
                value = floorNum.toFloat(),
                onValueChange = { v -> onUpdatePrefs { it.copy(preferredFloor = v.roundToInt().coerceIn(1, 10)) } },
                valueRange = 1f..10f,
                steps = 8
            )

            Text("Room Facilities", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                availableFacilities.forEach { facility ->
                    val selected = facility in preferenceInput.desiredFacilities
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onUpdatePrefs { current ->
                                val next = if (selected) current.desiredFacilities - facility else current.desiredFacilities + facility
                                current.copy(desiredFacilities = next)
                            }
                        },
                        label = { Text(facility, style = MaterialTheme.typography.bodySmall) }
                    )
                }
            }

            Text(
                text = "2. Study & Lifestyle Preferences",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text("Study Environment", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Silent", "Moderate", "Group").forEach { env ->
                    FilterChip(
                        selected = preferenceInput.studyEnvironment == env,
                        onClick = { onUpdatePrefs { it.copy(studyEnvironment = env) } },
                        label = { Text(env) }
                    )
                }
            }

            Text("Sleep Schedule", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Early Bird", "Balanced", "Night Owl").forEach { sleep ->
                    FilterChip(
                        selected = preferenceInput.sleepSchedule == sleep,
                        onClick = { onUpdatePrefs { it.copy(sleepSchedule = sleep) } },
                        label = { Text(sleep) }
                    )
                }
            }

            Text("Cleanliness Standard", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("High", "Moderate", "Relaxed").forEach { clean ->
                    FilterChip(
                        selected = preferenceInput.cleanlinessLevel == clean,
                        onClick = { onUpdatePrefs { it.copy(cleanlinessLevel = clean) } },
                        label = { Text(clean) }
                    )
                }
            }

            OutlinedTextField(
                value = registrationId,
                onValueChange = onRegistrationIdChange,
                label = { Text("University Registration ID (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = preferenceInput.roommatePreference,
                onValueChange = { text -> onUpdatePrefs { it.copy(roommatePreference = text) } },
                label = { Text("Roommate Preferences") },
                placeholder = { Text("e.g. B.Tech CSE peer, quiet after 10 PM") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = preferenceInput.specialRequirements,
                onValueChange = { text -> onUpdatePrefs { it.copy(specialRequirements = text) } },
                label = { Text("Other Accommodation Requirements") },
                placeholder = { Text("e.g. Ground/lower floor medical need, near mess") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onRunSmartMatch,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("run_smartmatch_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Run SmartMatch AI Engine")
            }
        }
    }
}

@Composable
private fun SmartMatchPlaceholderPanel(onRunSmartMatch: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = SmartCyan,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Text(
                text = "SmartMatch Recommendation Output",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Adjust your room filters on the left and run the SmartMatch AI Engine to compare all 1,500 rooms across 6 blocks (10 floors each), choose your preferred room from the matched options, and submit for Admin approval.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onRunSmartMatch,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Generate Room Recommendations")
            }
        }
    }
}

@Composable
private fun SmartMatchResultCard(
    result: SmartMatchResult,
    aiInsightState: UiState<String>,
    isSubmitting: Boolean,
    onSubmitApplication: (RoomMatchCandidate?) -> Unit
) {
    var selectedCandidate by remember(result) { mutableStateOf(result.primaryCandidate) }

    val (badgeBg, badgeColor, badgeLabel) = when (result.matchTier) {
        "exact" -> Triple(AvailableGreenBg, AvailableGreen, "EXACT MATCH AVAILABLE")
        "alternative" -> Triple(WarningAmberBg, WarningAmber, "SMART ALTERNATIVE FINDER")
        else -> Triple(WarningAmberBg, WarningAmber, "WAITLIST RECOMMENDED")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("smartmatch_result_card"),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, SmartCyan.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = badgeBg, shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Text(
                text = result.summaryExplanation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (result.primaryCandidate != null) {
                Text(
                    text = "Tap any room below to choose it for your application:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                CandidateRoomBox(
                    candidate = result.primaryCandidate,
                    isTopMatch = true,
                    isSelected = selectedCandidate?.room?.id == result.primaryCandidate.room.id,
                    onSelect = { selectedCandidate = result.primaryCandidate }
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = SmartCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Gemini SmartMatch Explanation",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    when (aiInsightState) {
                        is UiState.Loading -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generating personalized room rationale...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        is UiState.Success -> {
                            Text(
                                text = aiInsightState.data.ifBlank { result.summaryExplanation },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        is UiState.Error -> {
                            Text(
                                text = aiInsightState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            if (result.alternatives.isNotEmpty()) {
                Text(
                    text = "Other Matching & Alternative Rooms (${result.alternatives.size} options)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                result.alternatives.forEach { alt ->
                    CandidateRoomBox(
                        candidate = alt,
                        isTopMatch = false,
                        isSelected = selectedCandidate?.room?.id == alt.room.id,
                        onSelect = { selectedCandidate = alt }
                    )
                }
            }

            if (result.waitlistAdvice.isNotBlank()) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = WarningAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = result.waitlistAdvice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.HourglassTop,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedCandidate != null) {
                            "Selected room: ${selectedCandidate!!.room.hostelCode} Room ${selectedCandidate!!.room.roomNumber} (Floor ${selectedCandidate!!.room.floor}). Final allocation requires Hostel Admin approval."
                        } else {
                            "AI suggestions are provisional. Final room & bed allocation requires Hostel Admin approval."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = { onSubmitApplication(selectedCandidate) },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_allocation_application_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = PureWhite)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submitting...")
                } else {
                    Icon(Icons.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        when {
                            result.matchTier == "waitlist" -> "Join Priority Waitlist"
                            selectedCandidate != null -> "Submit ${selectedCandidate!!.room.hostelCode} Room ${selectedCandidate!!.room.roomNumber} for Admin Approval"
                            else -> "Submit for Admin Approval"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CandidateRoomBox(
    candidate: RoomMatchCandidate,
    isTopMatch: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val room = candidate.room
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("candidate_room_${room.hostelCode}_${room.roomNumber}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) SmartCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = if (isSelected) "Selected room" else "Choose room",
                        tint = if (isSelected) SmartCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val isApartment = room.facilities.any {
                            it.contains("Apartment", ignoreCase = true) || it.contains("Studio", ignoreCase = true)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isApartment) "${room.hostelCode} • Studio ${room.roomNumber}" else "${room.hostelCode} • Room ${room.roomNumber}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (isTopMatch) {
                                Surface(color = AvailableGreenBg, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = "TOP MATCH",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AvailableGreen,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${if (room.acType == "Non-AC") "Air-Cooled" else "AC"} • ${room.seater}-Seater • Floor ${room.floor} • INR ${room.monthlyFee * 10L}/session • ${room.availableBeds} open",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(color = SmartCyan, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "${candidate.score}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = if (isSelected) "Selected" else "Choose",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) SmartCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
            if (candidate.reasons.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = AvailableGreen, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = candidate.reasons.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = AvailableGreen
                    )
                }
            }
            if (!candidate.isExactMatch) {
                Text(
                    text = "Difference: ${candidate.differenceNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarningAmber
                )
            }
        }
    }
}
