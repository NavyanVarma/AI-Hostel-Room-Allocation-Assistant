package com.example.ui.warden

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AllocationApplication
import com.example.data.model.AuditLog
import com.example.data.model.Room
import com.example.data.model.RoomCompatibilityBreakdown
import com.example.data.model.RoomMatchCandidate
import com.example.data.model.RoommateCompatibilityMatch
import com.example.data.model.StudentProfile
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.SmartCyan
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StudentContextCard(
    application: AllocationApplication,
    studentProfile: StudentProfile?
) {
    SectionCard(title = "Student Profile", icon = Icons.Filled.Person) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InfoPill(label = "Wing", value = "${application.gender} Hostel")
            if (studentProfile?.program?.isNotBlank() == true) {
                InfoPill(label = "Program", value = studentProfile.program)
            }
            if (studentProfile?.department?.isNotBlank() == true) {
                InfoPill(label = "Department", value = studentProfile.department)
            }
            if (studentProfile?.year?.isNotBlank() == true) {
                InfoPill(label = "Year", value = studentProfile.year)
            }
            if (studentProfile?.phone?.isNotBlank() == true) {
                InfoPill(label = "Phone", value = studentProfile.phone)
            }
        }
        if (studentProfile?.bio?.isNotBlank() == true) {
            Text(
                text = studentProfile.bio,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun RoomPreferencesCard(application: AllocationApplication) {
    SectionCard(title = "Room Preferences", icon = Icons.Filled.Hotel) {
        PreferenceRow(
            icon = Icons.Filled.AcUnit,
            label = "Cooling Type",
            value = application.acPreference
        )
        PreferenceRow(
            icon = Icons.Filled.Groups,
            label = "Room Occupancy",
            value = "${application.seaterPreference}-Seater Room"
        )
        PreferenceRow(
            icon = Icons.Filled.Stairs,
            label = "Preferred Floor",
            value = "Floor ${application.preferredFloor}"
        )
        if (application.roommatePreference.isNotBlank()) {
            PreferenceRow(
                icon = Icons.Filled.Person,
                label = "Roommate Request",
                value = application.roommatePreference
            )
        }
        if (application.specialRequirements.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Student Notes & Requirements",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = application.specialRequirements,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
internal fun StudyHabitsCard(application: AllocationApplication) {
    val studyHint = when (application.studyEnvironment) {
        "Silent" -> "Prefers Quiet Zone corridors with minimal hallway noise"
        "Group" -> "Comfortable with collaborative peer study sessions"
        else -> "Balanced study routine with moderate noise tolerance"
    }
    val sleepHint = when (application.sleepSchedule) {
        "Early Bird" -> "Early lights-out and morning routine"
        "Night Owl" -> "Late-evening study and later rest hours"
        else -> "Flexible / standard campus sleep window"
    }
    val cleanHint = when (application.cleanlinessLevel) {
        "High" -> "Strict daily tidiness and shared-desk discipline"
        "Relaxed" -> "Casual room upkeep expectations"
        else -> "Standard weekly room organization"
    }

    SectionCard(title = "Study Habits & Lifestyle", icon = Icons.Filled.MenuBook) {
        LifestyleItem(
            icon = Icons.Filled.MenuBook,
            title = "Study Environment: ${application.studyEnvironment}",
            subtitle = studyHint
        )
        LifestyleItem(
            icon = Icons.Filled.Bedtime,
            title = "Sleep Schedule: ${application.sleepSchedule}",
            subtitle = sleepHint
        )
        LifestyleItem(
            icon = Icons.Filled.CleaningServices,
            title = "Cleanliness Level: ${application.cleanlinessLevel}",
            subtitle = cleanHint
        )
    }
}

@Composable
internal fun CompatibilityBreakdownCard(
    application: AllocationApplication,
    breakdown: RoomCompatibilityBreakdown?,
    smartAlternatives: List<RoomMatchCandidate>,
    onPickAlternative: (Room) -> Unit
) {
    SectionCard(title = "Compatibility Breakdown", icon = Icons.Filled.AutoAwesome) {
        if (application.aiExplanation.isNotBlank()) {
            Text(
                text = application.aiExplanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (application.alternativeNote.isNotBlank()) {
            Text(
                text = application.alternativeNote,
                style = MaterialTheme.typography.bodySmall,
                color = WarningAmber
            )
        }

        if (breakdown != null) {
            Text(
                text = "Evaluated Room: ${breakdown.room.hostelCode} Rm ${breakdown.room.roomNumber} (${breakdown.totalScore}% Fit)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = SmartCyan
            )
            breakdown.criteria.forEach { criterion ->
                val progress = if (criterion.maxPoints > 0) {
                    criterion.earnedPoints.toFloat() / criterion.maxPoints.toFloat()
                } else 0f
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = criterion.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${criterion.earnedPoints}/${criterion.maxPoints} pts",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (criterion.isMatched) AvailableGreen else WarningAmber
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (criterion.isMatched) AvailableGreen else WarningAmber,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                    )
                    Text(
                        text = criterion.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (smartAlternatives.isNotEmpty()) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = "Top Available Compatible Rooms",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            smartAlternatives.forEach { candidate ->
                val room = candidate.room
                Surface(
                    onClick = { onPickAlternative(room) },
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warden_detail_alt_room_${room.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${room.hostelCode} Rm ${room.roomNumber} • Floor ${room.floor}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${room.acType} ${room.seater}S • ${room.availableBeds} open bed(s) • ₹${room.monthlyFee}/mo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (candidate.isExactMatch) AvailableGreenBg else WarningAmberBg,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${candidate.score}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (candidate.isExactMatch) AvailableGreen else WarningAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun RoommateCompatibilityCard(matches: List<RoommateCompatibilityMatch>) {
    SectionCard(title = "Peer Roommate Compatibility", icon = Icons.Filled.Apartment) {
        if (matches.isEmpty()) {
            Text(
                text = "No active peer profiles in this wing right now.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            matches.forEach { match ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${match.profile.displayName} • ${match.profile.program.ifBlank { match.profile.gender }}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(color = AvailableGreenBg, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "${match.compatibilityScore}% Match",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AvailableGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = match.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun WardenAuditHistoryCard(
    application: AllocationApplication,
    logs: List<AuditLog>
) {
    SectionCard(title = "Allotment & Review History", icon = Icons.Filled.History) {
        if (application.assignedHostelCode.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = AvailableGreen, modifier = Modifier.size(18.dp))
                Text(
                    text = "Assigned: ${application.assignedHostelCode} Rm ${application.assignedRoomNumber} (${application.assignedBedNumber})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AvailableGreen
                )
            }
        }
        if (application.adminNotes.isNotBlank()) {
            Text("Warden Notes: ${application.adminNotes}", style = MaterialTheme.typography.bodySmall)
        }
        if (application.reviewedBy.isNotBlank()) {
            Text(
                text = "Reviewed By: ${application.reviewedBy}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        logs.take(5).forEach { log ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = log.action.replace("_", " "),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = log.details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            content()
        }
    }
}

@Composable
private fun InfoPill(label: String, value: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PreferenceRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = SmartCyan, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun LifestyleItem(icon: ImageVector, title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            color = SmartCyan.copy(alpha = 0.14f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = SmartCyan, modifier = Modifier.size(18.dp))
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
