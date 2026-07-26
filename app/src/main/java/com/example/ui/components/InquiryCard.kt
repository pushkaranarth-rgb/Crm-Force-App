package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InquiryCard(
    inquiry: Inquiry,
    onCardClick: () -> Unit,
    onQuickStatusAdvance: (() -> Unit)? = null,
    onEditClick: (() -> Unit)? = null,
    onVoiceNoteClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("inquiry_card_${inquiry.id}")
            .clickable { onCardClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Status & Priority
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(status = inquiry.status)
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PriorityBadge(priority = inquiry.priority)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currencyFormat.format(inquiry.estimatedValue),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title & Client Name
            Text(
                text = inquiry.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Business,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${inquiry.clientName} • ${inquiry.projectType} • Source: ${inquiry.inquirySource.displayName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (inquiry.location.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = inquiry.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Status Progress Bar
            val (progressFraction, progressText, progressColor) = when (inquiry.status) {
                InquiryStatus.NEW -> Triple(0.16f, "Stage 1 of 6 • New Inquiry", MaterialTheme.colorScheme.primary)
                InquiryStatus.QUALIFIED -> Triple(0.33f, "Stage 2 of 6 • Qualified", MaterialTheme.colorScheme.primary)
                InquiryStatus.PROPOSAL_SENT -> Triple(0.50f, "Stage 3 of 6 • Proposal Sent", AmberGold)
                InquiryStatus.TECH_REVIEW -> Triple(0.66f, "Stage 4 of 6 • Tech Review", Color(0xFFA855F7))
                InquiryStatus.NEGOTIATION -> Triple(0.83f, "Stage 5 of 6 • Negotiation", Color(0xFFF97316))
                InquiryStatus.WON -> Triple(1.0f, "Stage 6 of 6 • Deal Won 🎉", EmeraldGreen)
                InquiryStatus.LOST -> Triple(0.0f, "Closed • Deal Lost", CrimsonRed)
                InquiryStatus.ON_HOLD -> Triple(0.5f, "Paused • On Hold", Color.Gray)
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Status Progress",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = progressText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = progressColor
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = progressColor,
                    trackColor = progressColor.copy(alpha = 0.15f),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stakeholders Chips Row (GC, Consultant, Contractor, PMC)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (inquiry.gcCompany.isNotBlank()) {
                    StakeholderPill(label = "GC", value = inquiry.gcCompany)
                }
                if (inquiry.pmcCompany.isNotBlank()) {
                    StakeholderPill(label = "PMC", value = inquiry.pmcCompany)
                }
                if (inquiry.consultantCompany.isNotBlank()) {
                    StakeholderPill(label = "Consultant", value = inquiry.consultantCompany)
                }
                if (inquiry.subContractorCompany.isNotBlank()) {
                    StakeholderPill(label = "Contractor", value = inquiry.subContractorCompany)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Footer: Date and Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Updated ${dateFormat.format(Date(inquiry.updatedAt))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onEditClick != null) {
                        IconButton(
                            onClick = onEditClick,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("edit_inquiry_button_${inquiry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Inquiry",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Call primary GC/PMC contact
                    val primaryPhone = inquiry.gcPhone.ifBlank { inquiry.pmcPhone.ifBlank { inquiry.consultantPhone } }
                    if (primaryPhone.isNotBlank()) {
                        IconButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$primaryPhone"))
                                context.startActivity(intent)
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("call_contact_button_${inquiry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call Contact",
                                tint = CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (onVoiceNoteClick != null) {
                        IconButton(
                            onClick = { onVoiceNoteClick() },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("voice_note_button_${inquiry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = "Voice Note",
                                tint = CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (onQuickStatusAdvance != null && inquiry.status != InquiryStatus.WON && inquiry.status != InquiryStatus.LOST) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clickable { onQuickStatusAdvance() }
                                .padding(start = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Advance Stage",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Advance Stage",
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: InquiryStatus) {
    val (backgroundColor, textColor) = when (status) {
        InquiryStatus.NEW -> CyanAccent.copy(alpha = 0.15f) to CyanAccent
        InquiryStatus.QUALIFIED -> RoyalBlue.copy(alpha = 0.15f) to RoyalBlue
        InquiryStatus.PROPOSAL_SENT -> AmberGold.copy(alpha = 0.15f) to AmberGold
        InquiryStatus.TECH_REVIEW -> Color(0xFF7C3AED).copy(alpha = 0.15f) to Color(0xFF7C3AED)
        InquiryStatus.NEGOTIATION -> Color(0xFFEA580C).copy(alpha = 0.15f) to Color(0xFFEA580C)
        InquiryStatus.WON -> EmeraldGreen.copy(alpha = 0.15f) to EmeraldGreen
        InquiryStatus.LOST -> CrimsonRed.copy(alpha = 0.15f) to CrimsonRed
        InquiryStatus.ON_HOLD -> Color.Gray.copy(alpha = 0.15f) to Color.DarkGray
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.displayName,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = textColor
        )
    }
}

@Composable
fun PriorityBadge(priority: InquiryPriority) {
    val (color, prefix) = when (priority) {
        InquiryPriority.URGENT -> Color(0xFF9C27B0) to "🔥 "
        InquiryPriority.HIGH -> CrimsonRed to "🔴 "
        InquiryPriority.MEDIUM -> AmberGold to "🟡 "
        InquiryPriority.LOW -> EmeraldGreen to "🟢 "
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$prefix${priority.displayName}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}

@Composable
fun StakeholderPill(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label: ",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableInquiryCard(
    inquiry: Inquiry,
    onCardClick: () -> Unit,
    onQuickStatusAdvance: (() -> Unit)? = null,
    onEditClick: (() -> Unit)? = null,
    onVoiceNoteClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primaryPhone = inquiry.gcPhone.ifBlank {
        inquiry.pmcPhone.ifBlank {
            inquiry.consultantPhone.ifBlank { inquiry.referrerPhone }
        }
    }

    val isAdvanceable = onQuickStatusAdvance != null &&
            inquiry.status != InquiryStatus.WON &&
            inquiry.status != InquiryStatus.LOST

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    if (primaryPhone.isNotBlank()) {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$primaryPhone"))
                        context.startActivity(intent)
                    }
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    if (isAdvanceable) {
                        onQuickStatusAdvance?.invoke()
                    }
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = primaryPhone.isNotBlank(),
        enableDismissFromEndToStart = isAdvanceable,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val color = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> EmeraldGreen
                SwipeToDismissBoxValue.EndToStart -> RoyalBlue
                SwipeToDismissBoxValue.Settled -> Color.Transparent
            }
            val alignment = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                SwipeToDismissBoxValue.Settled -> Alignment.Center
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(color)
                    .padding(horizontal = 20.dp),
                contentAlignment = alignment
            ) {
                if (direction == SwipeToDismissBoxValue.StartToEnd) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Quick Call",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Call Contact",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                } else if (direction == SwipeToDismissBoxValue.EndToStart) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Advance Stage",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Advance Stage",
                            tint = Color.White
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) {
        InquiryCard(
            inquiry = inquiry,
            onCardClick = onCardClick,
            onQuickStatusAdvance = onQuickStatusAdvance,
            onEditClick = onEditClick,
            onVoiceNoteClick = onVoiceNoteClick
        )
    }
}
