package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Hostel
import com.example.data.model.Room
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBg
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmartCyan

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HostelDetailScreen(
    hostel: Hostel,
    rooms: List<Room>,
    onBack: () -> Unit,
    onFindRoomWithAi: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedFloor by remember { mutableIntStateOf(1) } // 0 = All floors, 1..10 = specific floor
    var onlyAvailable by remember { mutableStateOf(false) }

    val hostelRooms = remember(rooms, hostel.code) {
        rooms.filter { it.hostelCode.equals(hostel.code, ignoreCase = true) }
            .sortedWith(compareBy({ it.floor }, { it.roomNumber.toIntOrNull() ?: Int.MAX_VALUE }, { it.roomNumber }))
    }
    val displayedRooms = remember(hostelRooms, selectedFloor, onlyAvailable) {
        hostelRooms.filter { room ->
            val floorMatch = selectedFloor == 0 || room.floor.toInt() == selectedFloor
            val availMatch = !onlyAvailable || (room.status == "available" && room.availableBeds > 0L)
            floorMatch && availMatch
        }
    }
    val imageRes = when (hostel.imageKey) {
        "boys" -> R.drawable.img_boys_hostel
        "girls" -> R.drawable.img_girls_hostel
        else -> R.drawable.img_campus_hero
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideWeb = maxWidth >= 860.dp
        val roomColumns = if (maxWidth >= 700.dp) 2 else 1
        val displayedRoomRows = remember(displayedRooms, roomColumns) {
            displayedRooms.chunked(roomColumns)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(if (isWideWeb) 24.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Header Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isWideWeb) 220.dp else 200.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    AsyncImage(
                        model = imageRes,
                        contentDescription = hostel.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(NavyDeep.copy(alpha = 0.45f), NavyDeep.copy(alpha = 0.92f))
                                )
                            )
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PureWhite.copy(alpha = 0.2f))
                            .testTag("hostel_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to hostels",
                            tint = PureWhite
                        )
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Surface(color = SmartCyan, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "${hostel.category.uppercase()} RESIDENCE • ${hostel.code} • 10 FLOORS",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = hostel.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = Color(0xFFBAE6FD),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = hostel.location,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE0F2FE)
                            )
                        }
                    }
                }
            }

            // Metrics Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricBox(
                        label = "Total Rooms",
                        value = hostel.totalRooms.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "Open Rooms",
                        value = hostel.availableRooms.toString(),
                        accentColor = AvailableGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "Open Beds",
                        value = hostel.availableBeds.toString(),
                        accentColor = SmartCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "Occupied Beds",
                        value = "${hostel.occupiedBeds}/${hostel.totalBeds}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Web 2-Column Info Grid (Warden + Room Types & Facilities + Inclusions + Rules)
            item {
                if (isWideWeb) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            WardenCard(hostel)
                            RoomTypesAndFacilitiesCard(hostel)
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            RoomInclusionsCard()
                            HostelRulesCard(hostel)
                            Button(
                                onClick = { onFindRoomWithAi(hostel.category) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("hostel_detail_smartmatch_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Run SmartMatch AI for ${hostel.category} Wing")
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        WardenCard(hostel)
                        RoomTypesAndFacilitiesCard(hostel)
                        RoomInclusionsCard()
                        HostelRulesCard(hostel)
                        Button(
                            onClick = { onFindRoomWithAi(hostel.category) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("hostel_detail_smartmatch_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Run SmartMatch AI for ${hostel.category} Wing")
                        }
                    }
                }
            }

            // 10-Floor Directory Header & Floor Tabs
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "10-Floor Room Directory (${displayedRooms.size}/${hostelRooms.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FilterChip(
                                selected = onlyAvailable,
                                onClick = { onlyAvailable = !onlyAvailable },
                                label = { Text("Open Only") }
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedFloor == 0,
                                onClick = { selectedFloor = 0 },
                                label = { Text("All Floors") },
                                modifier = Modifier.testTag("floor_chip_all")
                            )
                            for (floor in 1..10) {
                                val startRoom = floor * 100 + 1
                                val endRoom = floor * 100 + 25
                                FilterChip(
                                    selected = selectedFloor == floor,
                                    onClick = { selectedFloor = floor },
                                    label = {
                                        Text(
                                            if (floor == 10) "F10 ($startRoom–$endRoom Studio)"
                                            else "F$floor ($startRoom–$endRoom)"
                                        )
                                    },
                                    modifier = Modifier.testTag("floor_chip_$floor")
                                )
                            }
                        }
                    }
                }
            }

            // Room Inventory Grid (1 or 2 columns)
            items(
                displayedRoomRows,
                key = { row -> row.joinToString("_") { it.id.ifBlank { "${it.hostelCode}_${it.roomNumber}" } } }
            ) { rowRooms ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowRooms.forEach { room ->
                        RoomInventoryCard(room, modifier = Modifier.weight(1f))
                    }
                    repeat(roomColumns - rowRooms.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun WardenCard(hostel: Hostel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Warden & Block Office",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = SmartCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = hostel.wardenName, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Call, contentDescription = null, tint = SmartCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = hostel.wardenPhone,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoomTypesAndFacilitiesCard(hostel: Hostel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Room Types & Facilities",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                hostel.roomCategories.forEach { cat ->
                    AssistChip(onClick = {}, label = { Text(cat) })
                }
                hostel.facilities.forEach { facility ->
                    AssistChip(
                        onClick = {},
                        label = { Text(facility) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = AvailableGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomInclusionsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Chair, contentDescription = null, tint = SmartCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Room Inclusions, Fees & Mess Plans",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "• Furnished with bed (without mattress), study table, chair, almirah, geyser & AC or air cooler.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.Bolt, contentDescription = null, tint = SmartCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Free electricity unit quota included per room; excess usage is billed on actuals and split equally among roommates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "• Standard Rooms (~10-mo session): INR 70k–1.53L/yr | Studio Apartments (Floor 10): INR 1.00L–1.90L/yr (EDB INR 7k–10k off).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "• Separate Mess & Laundry: Basic Mess (3 meals) ~INR 30k–44k/yr, Standard Mess (4 meals) ~INR 40k–48k/yr, Regional/À la carte ~INR 50k/yr; Laundry ~INR 5,400/yr.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HostelRulesCard(hostel: Hostel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Security, Curfew & Hostel Rules",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            hostel.rules.forEach { rule ->
                Text(
                    text = "• $rule",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RoomInventoryCard(
    room: Room,
    modifier: Modifier = Modifier
) {
    val isAvailable = room.status == "available" && room.availableBeds > 0L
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                AsyncImage(
                    model = R.drawable.img_smart_room,
                    contentDescription = "Room ${room.roomNumber}",
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    val isApartment = room.facilities.any {
                        it.contains("Apartment", ignoreCase = true) || it.contains("Studio", ignoreCase = true)
                    }
                    val sessionFee = room.monthlyFee * 10L
                    Text(
                        text = if (isApartment) "Studio ${room.roomNumber} • Floor ${room.floor}" else "Room ${room.roomNumber} • Floor ${room.floor}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${if (room.acType == "Non-AC") "Air-Cooled" else "AC"} • ${room.seater}-Seater • INR $sessionFee/session",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val highlights = buildList {
                        if (isApartment) add("Studio Suite")
                        if (room.quietZone) add("Quiet Study Zone")
                        addAll(room.facilities.filter {
                            it.contains("Washroom", ignoreCase = true) || it.contains("Geyser", ignoreCase = true)
                        }.take(2))
                    }.distinct()
                    if (highlights.isNotEmpty()) {
                        Text(
                            text = highlights.joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = SmartCyan
                        )
                    }
                }
            }
            Surface(
                color = if (isAvailable) AvailableGreenBg else AlertRedBg,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (isAvailable) "${room.availableBeds} Bed(s)" else "Full",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isAvailable) AvailableGreen else AlertRed,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
