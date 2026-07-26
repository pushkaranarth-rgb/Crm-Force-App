package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Inquiry
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NavyPrimary
import com.example.ui.viewmodel.SalesViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    viewModel: SalesViewModel,
    modifier: Modifier = Modifier
) {
    val reminders by viewModel.allReminders.collectAsStateWithLifecycle()
    val inquiries by viewModel.inquiries.collectAsStateWithLifecycle()
    val dateFormat = SimpleDateFormat("MMM dd, yyyy • h:mm a", Locale.getDefault())

    var showScheduleDialog by remember { mutableStateOf(false) }

    val pendingReminders = reminders.filter { !it.isCompleted }
    val completedReminders = reminders.filter { it.isCompleted }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Push Notifications & Reminders", fontWeight = FontWeight.Bold)
                        Text("Local System Scheduler & Live Alerts", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showScheduleDialog = true },
                containerColor = CyanAccent,
                contentColor = NavyPrimary,
                modifier = Modifier.testTag("schedule_reminder_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.AddAlert, contentDescription = "Schedule Alert")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Schedule Task Alert", fontWeight = FontWeight.Bold)
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Push Notification Simulator Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("push_simulator_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null, tint = AmberGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Live Push Notification Simulator",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Text(
                            text = "Test instant system status bar notifications for stakeholder alerts:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.simulateStakeholderPushNotification(
                                        stakeholderType = "PMC Approval",
                                        actionText = "Turner & Townsend PMC approved facade structural calculations for Grand Horizon Tower!"
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("simulate_pmc_push_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Simulate PMC Structural Approval Alert")
                            }

                            Button(
                                onClick = {
                                    viewModel.simulateStakeholderPushNotification(
                                        stakeholderType = "GC Quotation Request",
                                        actionText = "Larsen & Build GC requested revised quotation V3 for Metro Rail Junction HVAC package."
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("simulate_gc_push_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Simulate GC Urgent Quote Revision Push")
                            }
                        }
                    }
                }
            }

            // Pending Reminders Header
            item {
                Text(
                    text = "Pending Follow-Up Alerts (${pendingReminders.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            if (pendingReminders.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No pending follow-up alerts scheduled.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(pendingReminders, key = { it.id }) { reminder ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_card_${reminder.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = reminder.isCompleted,
                                onCheckedChange = { viewModel.toggleReminderCompletion(reminder) },
                                modifier = Modifier.testTag("toggle_reminder_${reminder.id}")
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = CyanAccent.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = reminder.stakeholderType,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CyanAccent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = dateFormat.format(Date(reminder.scheduledTime)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = reminder.inquiryTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = reminder.reminderNote,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            // Completed Reminders Header
            if (completedReminders.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Completed Reminders (${completedReminders.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(completedReminders, key = { it.id }) { reminder ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = reminder.isCompleted,
                                onCheckedChange = { viewModel.toggleReminderCompletion(reminder) }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reminder.inquiryTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = TextDecoration.LineThrough
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = reminder.reminderNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showScheduleDialog) {
            ScheduleReminderDialog(
                inquiries = inquiries,
                onDismiss = { showScheduleDialog = false },
                onSave = { selectedInquiryId, selectedInquiryTitle, stakeholderType, note, minutesOrHours, isMinutes ->
                    val customTime = if (isMinutes) System.currentTimeMillis() + (minutesOrHours * 60 * 1000L) else null
                    val hours = if (isMinutes) 1 else minutesOrHours
                    viewModel.addFollowUpReminder(
                        inquiryId = selectedInquiryId,
                        inquiryTitle = selectedInquiryTitle,
                        stakeholderType = stakeholderType,
                        reminderNote = note,
                        hoursFromNow = hours,
                        customScheduledTime = customTime
                    )
                    showScheduleDialog = false
                }
            )
        }
    }
}

@Composable
fun ScheduleReminderDialog(
    inquiries: List<Inquiry>,
    onDismiss: () -> Unit,
    onSave: (Long, String, String, String, Int, Boolean) -> Unit
) {
    var selectedInquiry by remember { mutableStateOf(inquiries.firstOrNull()) }
    var inquiryDropdownExpanded by remember { mutableStateOf(false) }
    var stakeholderType by remember { mutableStateOf("GC") }
    var note by remember { mutableStateOf("") }
    var selectedTimePreset by remember { mutableIntStateOf(1) } // 1: 1 Min Test, 2: 1 Hour, 3: 4 Hours, 4: 24 Hours
    var customTimeMinutesOrHours by remember { mutableIntStateOf(1) }
    var isMinutesOption by remember { mutableStateOf(true) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AddAlert, contentDescription = null, tint = CyanAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Schedule Follow-Up Task Alert",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Text(
                    text = "Pick an inquiry from your pipeline to attach a scheduled system notification:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Inquiry Selector Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { inquiryDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedInquiry?.title ?: "Select Inquiry...",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text("▼", fontSize = 12.sp)
                        }
                    }

                    DropdownMenu(
                        expanded = inquiryDropdownExpanded,
                        onDismissRequest = { inquiryDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {
                        if (inquiries.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No active inquiries found") },
                                onClick = { inquiryDropdownExpanded = false }
                            )
                        } else {
                            inquiries.forEach { inq ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(inq.title, fontWeight = FontWeight.Bold)
                                            Text("${inq.clientName} • ${inq.status.displayName}", style = MaterialTheme.typography.labelSmall)
                                        }
                                    },
                                    onClick = {
                                        selectedInquiry = inq
                                        inquiryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Stakeholder Type Selector
                Text(text = "Stakeholder Contact:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("GC", "PMC", "Consultant", "Contractor", "Client").forEach { st ->
                        Button(
                            onClick = { stakeholderType = st },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (stakeholderType == st) CyanAccent else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(2.dp)
                        ) {
                            Text(
                                text = st,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (stakeholderType == st) NavyPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Task / Action Note
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Follow-up Action Note") },
                    placeholder = { Text("e.g. Call GC project lead to confirm HVAC installation schedule") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scheduler_note_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                // Schedule Time Presets
                Text(text = "Schedule Notification Timer:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val timePresets = listOf(
                        Triple(1, "⚡ 1 Min Test", Pair(1, true)),
                        Triple(2, "1 Hour", Pair(1, false)),
                        Triple(3, "4 Hours", Pair(4, false)),
                        Triple(4, "24 Hours", Pair(24, false))
                    )

                    timePresets.forEach { (id, label, timeData) ->
                        Button(
                            onClick = {
                                selectedTimePreset = id
                                customTimeMinutesOrHours = timeData.first
                                isMinutesOption = timeData.second
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedTimePreset == id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(2.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selectedTimePreset == id) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val inq = selectedInquiry
                            if (inq != null && note.isNotBlank()) {
                                onSave(inq.id, inq.title, stakeholderType, note, customTimeMinutesOrHours, isMinutesOption)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("confirm_schedule_task_btn")
                    ) {
                        Icon(imageVector = Icons.Default.AddAlert, contentDescription = null, tint = NavyPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Schedule System Alarm", color = NavyPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
