package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Inquiry
import com.example.data.model.InquiryPriority
import com.example.data.model.InquiryStatus
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import kotlin.math.roundToInt

enum class RegionZone(val displayName: String, val centerLatRel: Float, val centerLngRel: Float) {
    ALL("All India Map", 0.5f, 0.5f),
    NORTH("North (Delhi/NCR/PB/RJ)", 0.3f, 0.35f),
    WEST("West (Mumbai/Pune/GJ)", 0.45f, 0.65f),
    SOUTH("South (BLR/HYD/MAA)", 0.75f, 0.70f),
    EAST("East (Kolkata/OD/WB)", 0.70f, 0.40f)
}

data class MapMarkerPoint(
    val inquiry: Inquiry,
    val relX: Float, // 0.0 to 1.0 on canvas
    val relY: Float  // 0.0 to 1.0 on canvas
)

@Composable
fun InquiryMapView(
    inquiries: List<Inquiry>,
    onInquiryClick: (Long) -> Unit,
    onQuickStatusAdvance: ((Inquiry) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedZone by remember { mutableStateOf(RegionZone.ALL) }
    var selectedInquiry by remember { mutableStateOf<Inquiry?>(null) }

    var zoomScale by remember { mutableFloatStateOf(1.0f) }
    var panOffsetX by remember { mutableFloatStateOf(0f) }
    var panOffsetY by remember { mutableFloatStateOf(0f) }

    val animatedZoom by animateFloatAsState(targetValue = zoomScale, label = "zoomAnim")

    // Generate Map Marker Points based on location string or pseudo-coordinates
    val mapMarkers = remember(inquiries) {
        inquiries.map { inquiry ->
            val loc = inquiry.location.lowercase()
            val (rx, ry) = when {
                loc.contains("delhi") || loc.contains("ncr") || loc.contains("gurgaon") || loc.contains("noida") -> 0.35f to 0.28f
                loc.contains("chandigarh") || loc.contains("punjab") -> 0.30f to 0.20f
                loc.contains("jaipur") || loc.contains("rajasthan") -> 0.25f to 0.35f
                loc.contains("mumbai") || loc.contains("thane") || loc.contains("navi mumbai") -> 0.22f to 0.62f
                loc.contains("pune") || loc.contains("maharashtra") -> 0.28f to 0.68f
                loc.contains("ahmedabad") || loc.contains("surat") || loc.contains("gujarat") -> 0.18f to 0.48f
                loc.contains("bengaluru") || loc.contains("bangalore") || loc.contains("karnataka") -> 0.42f to 0.82f
                loc.contains("hyderabad") || loc.contains("telangana") || loc.contains("andhra") -> 0.48f to 0.70f
                loc.contains("chennai") || loc.contains("tamil") -> 0.52f to 0.88f
                loc.contains("kochi") || loc.contains("kerala") -> 0.38f to 0.92f
                loc.contains("kolkata") || loc.contains("bengal") -> 0.75f to 0.45f
                loc.contains("bhubaneswar") || loc.contains("odisha") -> 0.68f to 0.55f
                else -> {
                    // Hash-based deterministic coordinate spread across map center canvas
                    val hash = (inquiry.title + inquiry.id).hashCode()
                    val offsetX = (hash % 40) / 100f
                    val offsetY = ((hash / 40) % 40) / 100f
                    (0.35f + offsetX) to (0.35f + offsetY)
                }
            }
            MapMarkerPoint(inquiry, rx, ry)
        }
    }

    val totalValue = inquiries.sumOf { it.estimatedValue }
    val uniqueLocations = inquiries.map { it.location.ifBlank { "Unassigned" } }.distinct().size

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimary.copy(alpha = 0.02f))
    ) {
        // Map Top Bar Controls & Stats
        Card(
            colors = CardDefaults.cardColors(containerColor = NavyPrimary),
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(CyanAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = "Map View",
                                tint = CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Geographic Pipeline Map",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "$uniqueLocations Hotspot Zones • ${inquiries.size} Active Markers",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyanAccent.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "₹${"%.1f".format(totalValue / 100000.0)}L Total",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyanAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Region Zone Selector Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RegionZone.entries.forEach { zone ->
                        FilterChip(
                            selected = selectedZone == zone,
                            onClick = {
                                selectedZone = zone
                                when (zone) {
                                    RegionZone.ALL -> {
                                        zoomScale = 1.0f
                                        panOffsetX = 0f
                                        panOffsetY = 0f
                                    }
                                    RegionZone.NORTH -> {
                                        zoomScale = 1.5f
                                        panOffsetX = 120f
                                        panOffsetY = 150f
                                    }
                                    RegionZone.WEST -> {
                                        zoomScale = 1.5f
                                        panOffsetX = 180f
                                        panOffsetY = -100f
                                    }
                                    RegionZone.SOUTH -> {
                                        zoomScale = 1.5f
                                        panOffsetX = -50f
                                        panOffsetY = -220f
                                    }
                                    RegionZone.EAST -> {
                                        zoomScale = 1.5f
                                        panOffsetX = -200f
                                        panOffsetY = 0f
                                    }
                                }
                            },
                            label = {
                                Text(
                                    text = zone.displayName,
                                    fontSize = 11.sp,
                                    fontWeight = if (selectedZone == zone) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanAccent,
                                selectedLabelColor = NavyPrimary,
                                containerColor = Color.White.copy(alpha = 0.12f),
                                labelColor = Color.White
                            ),
                            modifier = Modifier.testTag("zone_chip_${zone.name}")
                        )
                    }
                }
            }
        }

        // Interactive Map Canvas Layer
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        zoomScale = (zoomScale * zoom).coerceIn(0.8f, 3.0f)
                        panOffsetX += pan.x
                        panOffsetY += pan.y
                    }
                }
        ) {
            // Map Vector Grid Canvas Background
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // Dark/Navy Grid Theme
                drawRect(color = Color(0xFF0F172A))

                // Grid lines
                val gridSpacing = 60.dp.toPx()
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

                var x = 0f
                while (x < canvasWidth) {
                    drawLine(
                        color = Color(0xFF334155),
                        start = Offset(x, 0f),
                        end = Offset(x, canvasHeight),
                        strokeWidth = 1f,
                        pathEffect = dashEffect
                    )
                    x += gridSpacing
                }

                var y = 0f
                while (y < canvasHeight) {
                    drawLine(
                        color = Color(0xFF334155),
                        start = Offset(0f, y),
                        end = Offset(canvasWidth, y),
                        strokeWidth = 1f,
                        pathEffect = dashEffect
                    )
                    y += gridSpacing
                }

                // Region outlines radar circles
                drawCircle(
                    color = Color(0xFF0284C7).copy(alpha = 0.15f),
                    center = Offset(canvasWidth * 0.35f, canvasHeight * 0.3f),
                    radius = 120.dp.toPx(),
                    style = Stroke(width = 2f, pathEffect = dashEffect)
                )
                drawCircle(
                    color = Color(0xFF0284C7).copy(alpha = 0.15f),
                    center = Offset(canvasWidth * 0.25f, canvasHeight * 0.65f),
                    radius = 130.dp.toPx(),
                    style = Stroke(width = 2f, pathEffect = dashEffect)
                )
                drawCircle(
                    color = Color(0xFF0284C7).copy(alpha = 0.15f),
                    center = Offset(canvasWidth * 0.45f, canvasHeight * 0.8f),
                    radius = 140.dp.toPx(),
                    style = Stroke(width = 2f, pathEffect = dashEffect)
                )
            }

            // Map Pins Overlay
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                mapMarkers.forEach { marker ->
                    val isSelected = selectedInquiry?.id == marker.inquiry.id

                    val (badgeColor, prefix) = when (marker.inquiry.priority) {
                        InquiryPriority.URGENT -> Color(0xFF9C27B0) to "🔥"
                        InquiryPriority.HIGH -> CrimsonRed to "🔴"
                        InquiryPriority.MEDIUM -> AmberGold to "🟡"
                        InquiryPriority.LOW -> EmeraldGreen to "🟢"
                    }

                    // Calculate position on screen box
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = ((marker.relX * 800 + panOffsetX) * animatedZoom).roundToInt(),
                                    y = ((marker.relY * 800 + panOffsetY) * animatedZoom).roundToInt()
                                )
                            }
                            .clickable { selectedInquiry = marker.inquiry }
                            .testTag("map_marker_${marker.inquiry.id}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            // Marker Label Bubble
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) CyanAccent else NavyPrimary,
                                shadowElevation = if (isSelected) 8.dp else 4.dp,
                                modifier = Modifier.border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = badgeColor,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = prefix,
                                        fontSize = 10.sp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = marker.inquiry.location.ifBlank { "Site" },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        color = if (isSelected) NavyPrimary else Color.White
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "₹${"%.1f".format(marker.inquiry.estimatedValue / 100000.0)}L",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (isSelected) RoyalBlue else CyanAccent
                                    )
                                }
                            }

                            // Pin Pointer Icon
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Pin",
                                tint = badgeColor,
                                modifier = Modifier.size(if (isSelected) 32.dp else 24.dp)
                            )
                        }
                    }
                }
            }

            // Map Zoom Floating Controls
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = NavyPrimary.copy(alpha = 0.9f),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(36.dp)
                ) {
                    IconButton(
                        onClick = { zoomScale = (zoomScale + 0.3f).coerceAtMost(3.0f) },
                        modifier = Modifier.testTag("map_zoom_in")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Zoom In",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = NavyPrimary.copy(alpha = 0.9f),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(36.dp)
                ) {
                    IconButton(
                        onClick = { zoomScale = (zoomScale - 0.3f).coerceAtLeast(0.8f) },
                        modifier = Modifier.testTag("map_zoom_out")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Zoom Out",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = NavyPrimary.copy(alpha = 0.9f),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(36.dp)
                ) {
                    IconButton(
                        onClick = {
                            zoomScale = 1.0f
                            panOffsetX = 0f
                            panOffsetY = 0f
                            selectedZone = RegionZone.ALL
                        },
                        modifier = Modifier.testTag("map_recenter")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CenterFocusStrong,
                            contentDescription = "Recenter",
                            tint = CyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Selected Pin Popup Detail Card
        AnimatedVisibility(
            visible = selectedInquiry != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            selectedInquiry?.let { inquiry ->
                val primaryPhone = inquiry.gcPhone.ifBlank {
                    inquiry.pmcPhone.ifBlank {
                        inquiry.consultantPhone.ifBlank { inquiry.referrerPhone }
                    }
                }

                val (badgeColor, prefix) = when (inquiry.priority) {
                    InquiryPriority.URGENT -> Color(0xFF9C27B0) to "🔥 URGENT"
                    InquiryPriority.HIGH -> CrimsonRed to "🔴 HIGH"
                    InquiryPriority.MEDIUM -> AmberGold to "🟡 MEDIUM"
                    InquiryPriority.LOW -> EmeraldGreen to "🟢 LOW"
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = badgeColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = prefix,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = badgeColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = RoyalBlue.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = inquiry.status.displayName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = RoyalBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { selectedInquiry = null },
                                    modifier = Modifier.size(28.dp).testTag("close_map_pin_card")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = inquiry.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Business,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = inquiry.clientName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = "₹${"%.2f".format(inquiry.estimatedValue / 100000.0)} Lakhs",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldGreen
                                )
                            )
                        }

                        if (inquiry.location.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = CrimsonRed
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = inquiry.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Quick Action Buttons on Map Pin Bottom Card
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onInquiryClick(inquiry.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("map_view_details_button")
                            ) {
                                Text("View Details", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }

                            if (primaryPhone.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$primaryPhone"))
                                        context.startActivity(intent)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("map_call_contact_button")
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = "Call",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Call Lead", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                }
                            }

                            if (onQuickStatusAdvance != null && inquiry.status != InquiryStatus.WON && inquiry.status != InquiryStatus.LOST) {
                                Button(
                                    onClick = { onQuickStatusAdvance(inquiry) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("map_advance_stage_button")
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Advance", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Advance",
                                            modifier = Modifier.size(12.dp)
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
