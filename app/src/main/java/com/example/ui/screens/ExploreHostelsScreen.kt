package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Hostel
import com.example.data.model.Room
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenBg
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SmartCyan
import com.example.ui.theme.SmartCyanLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreHostelsScreen(
    hostels: List<Hostel>,
    rooms: List<Room>,
    onHostelClick: (Hostel) -> Unit,
    onLaunchSmartMatch: () -> Unit,
    onOpenAiCompanion: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var acFilter by remember { mutableStateOf("All") }

    val filteredHostels = remember(hostels, searchQuery, selectedCategory, acFilter) {
        hostels.filter { hostel ->
            val matchesSearch = searchQuery.isBlank() ||
                hostel.name.contains(searchQuery, ignoreCase = true) ||
                hostel.code.contains(searchQuery, ignoreCase = true) ||
                hostel.location.contains(searchQuery, ignoreCase = true) ||
                hostel.facilities.any { it.contains(searchQuery, ignoreCase = true) } ||
                hostel.roomCategories.any { it.contains(searchQuery, ignoreCase = true) }

            val matchesCategory = selectedCategory == "All" ||
                hostel.category.equals(selectedCategory, ignoreCase = true)

            val matchesAc = when (acFilter) {
                "AC" -> hostel.roomCategories.any { it.startsWith("AC", ignoreCase = true) }
                "Non-AC" -> hostel.roomCategories.any {
                    it.contains("Non-AC", ignoreCase = true) || it.contains("Air-Cooled", ignoreCase = true)
                }
                "Apartment" -> hostel.roomCategories.any {
                    it.contains("Apartment", ignoreCase = true) || it.contains("Studio", ignoreCase = true)
                } || hostel.facilities.any {
                    it.contains("Apartment", ignoreCase = true) || it.contains("Studio", ignoreCase = true)
                }
                else -> true
            }
            matchesSearch && matchesCategory && matchesAc
        }
    }

    val totalOpenBeds = remember(rooms) { rooms.sumOf { it.availableBeds } }
    val totalOpenRooms = remember(rooms) { rooms.count { it.availableBeds > 0L && it.status == "available" } }
    val totalRoomsCount = remember(rooms) { rooms.size }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideWeb = maxWidth >= 820.dp
        val columns = when {
            maxWidth >= 1060.dp -> 3
            maxWidth >= 660.dp -> 2
            else -> 1
        }
        val hostelRows = remember(filteredHostels, columns) {
            filteredHostels.chunked(columns)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(if (isWideWeb) 24.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Website Hero Section
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_smartmatch_banner"),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(NavyDeep, NavyContainer)))
                            .padding(if (isWideWeb) 28.dp else 18.dp)
                    ) {
                        if (isWideWeb) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1.15f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = SmartCyan,
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text(
                                            text = "LIVE CAMPUS RESIDENCE PORTAL",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                    Text(
                                        text = "Explore University Hostels & Smart Room Matching",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Browse 6 residential blocks with 10 floors and 25 rooms per floor (101–1025). Compare Standard AC/Air-Cooled rooms and Floor-10 Studio Apartments before requesting Admin allocation.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFE0F2FE)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Button(
                                            onClick = onLaunchSmartMatch,
                                            colors = ButtonDefaults.buttonColors(containerColor = SmartCyan),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Launch SmartMatch AI")
                                        }
                                        OutlinedButton(
                                            onClick = onOpenAiCompanion,
                                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.45f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Ask Hostel AI")
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(0.85f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AsyncImage(
                                        model = R.drawable.img_campus_hero,
                                        contentDescription = "University hostel campus view",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        HeroStatTile("$totalRoomsCount", "Total Rooms", Modifier.weight(1f))
                                        HeroStatTile("$totalOpenRooms", "Open Rooms", Modifier.weight(1f))
                                        HeroStatTile("$totalOpenBeds", "Open Beds", Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(color = SmartCyan, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "LIVE AVAILABILITY TRACKER",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "Find Your Ideal Hostel Room",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$totalOpenRooms open rooms & $totalOpenBeds open beds across ${hostels.size} blocks (10 floors each)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE0F2FE)
                                )
                                Row(
                                    modifier = Modifier.clickable(onClick = onLaunchSmartMatch),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Launch SmartMatch AI",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SmartCyanLight
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Launch SmartMatch AI",
                                        tint = SmartCyanLight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Campus Living Highlights Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CampusHighlightPill(
                        icon = Icons.Filled.Apartment,
                        title = "10 Floors • 25 Rooms/Floor",
                        subtitle = "Rooms 101–125 up to 1001–1025"
                    )
                    CampusHighlightPill(
                        icon = Icons.Filled.Security,
                        title = "RFID & 24x7 Security",
                        subtitle = "Biometric gates & CCTV"
                    )
                    CampusHighlightPill(
                        icon = Icons.Filled.Restaurant,
                        title = "Mess & Regional Plans",
                        subtitle = "Basic/Std mess & tuck shops"
                    )
                    CampusHighlightPill(
                        icon = Icons.Filled.LocalLaundryService,
                        title = "Laundry & Utilities",
                        subtitle = "Optional ~INR 5,400/yr & geysers"
                    )
                    CampusHighlightPill(
                        icon = Icons.Filled.MedicalServices,
                        title = "24x7 Hospital & Ambulance",
                        subtitle = "Campus medical & sports"
                    )
                }
            }

            // 3. Website Filter & Search Toolbar Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isWideWeb) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Search BH-13, GH-6, Studio Apartment, Mess...") },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("hostel_search_input")
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("All", "Boys", "Girls").forEach { category ->
                                        FilterChip(
                                            selected = selectedCategory == category,
                                            onClick = { selectedCategory = category },
                                            label = { Text(if (category == "All") "All Wings" else "$category") }
                                        )
                                    }
                                    listOf(
                                        "All" to "Any Room",
                                        "AC" to "AC",
                                        "Non-AC" to "Air-Cooled",
                                        "Apartment" to "Studios"
                                    ).forEach { (key, label) ->
                                        FilterChip(
                                            selected = acFilter == key,
                                            onClick = { acFilter = key },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search BH-13, GH-6, Studio Apartment, Mess...") },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hostel_search_input")
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("All", "Boys", "Girls").forEach { category ->
                                    FilterChip(
                                        selected = selectedCategory == category,
                                        onClick = { selectedCategory = category },
                                        label = { Text(if (category == "All") "All Hostels" else "$category Hostels") }
                                    )
                                }
                                listOf(
                                    "All" to "Any Room",
                                    "AC" to "AC Rooms",
                                    "Non-AC" to "Air-Cooled / Non-AC",
                                    "Apartment" to "Studio Apartments"
                                ).forEach { (key, label) ->
                                    FilterChip(
                                        selected = acFilter == key,
                                        onClick = { acFilter = key },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Multi-Column Webpage Directory Grid
            if (filteredHostels.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Apartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No matching hostel blocks", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Try clearing your search or switching category filters.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(hostelRows, key = { row -> row.joinToString("_") { it.id.ifBlank { it.code } } }) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        rowItems.forEach { hostel ->
                            HostelCard(
                                hostel = hostel,
                                onClick = { onHostelClick(hostel) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 5. Webpage Portal Footer
            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hostel SmartMatch • University Residence Portal (6 Blocks • 10 Floors Each • 1,500 Rooms)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PureWhite.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun HostelCard(
    hostel: Hostel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageRes = when (hostel.imageKey) {
        "boys" -> R.drawable.img_boys_hostel
        "girls" -> R.drawable.img_girls_hostel
        else -> R.drawable.img_campus_hero
    }
    val occupancyFraction = if (hostel.totalBeds > 0L) {
        (hostel.occupiedBeds.toFloat() / hostel.totalBeds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("hostel_card_${hostel.code}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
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
                                listOf(Color.Transparent, NavyDeep.copy(alpha = 0.78f))
                            )
                        )
                )
                Surface(
                    color = NavyPrimary,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${hostel.category.uppercase()} • ${hostel.code}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = AvailableGreenBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${hostel.availableBeds} Beds Open",
                        style = MaterialTheme.typography.labelSmall,
                        color = AvailableGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = hostel.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = SmartCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = hostel.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Bed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${hostel.availableRooms}/${hostel.totalRooms} rooms open",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "${(occupancyFraction * 100).toInt()}% occupied",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { occupancyFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = SmartCyan,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hostel.roomCategories.take(3).forEach { cat ->
                        AssistChip(
                            onClick = onClick,
                            label = { Text(cat, style = MaterialTheme.typography.bodySmall) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Wifi,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CampusHighlightPill(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SmartCyan,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
