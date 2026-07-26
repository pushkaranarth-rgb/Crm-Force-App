package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.InquiryPriority
import com.example.data.model.InquiryStatus
import com.example.data.model.StakeholderCategory
import com.example.data.model.UpdateType
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StakeholderCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.UpdateTimelineItem
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.viewmodel.SalesViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InquiryDetailScreen(
    inquiryId: Long,
    viewModel: SalesViewModel,
    onBackClick: () -> Unit,
    onEditClick: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(inquiryId) {
        viewModel.selectInquiry(inquiryId)
    }

    val inquiry by viewModel.selectedInquiry.collectAsStateWithLifecycle()
    val updates by viewModel.selectedInquiryUpdates.collectAsStateWithLifecycle()
    val reminders by viewModel.selectedInquiryReminders.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showAddUpdateDialog by remember { mutableStateOf(false) }
    var showAddReminderDialog by remember { mutableStateOf(false) }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = inquiry?.title ?: "Inquiry Details",
                        maxLines = 1,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (onEditClick != null && inquiry != null) {
                        IconButton(
                            onClick = { onEditClick(inquiryId) },
                            modifier = Modifier.testTag("detail_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Inquiry",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        val currentInquiry = inquiry
        if (currentInquiry == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading inquiry details...")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Inquiry Summary Header
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(status = currentInquiry.status)
                            PriorityBadge(priority = currentInquiry.priority)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = currentInquiry.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Client: ${currentInquiry.clientName} • ${currentInquiry.projectType}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "Generated From: ${currentInquiry.inquirySource.displayName}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = RoyalBlue
                        )

                        if (currentInquiry.referrerName.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Brought By: ${currentInquiry.referrerName}" + if (currentInquiry.referrerPhone.isNotBlank()) " (${currentInquiry.referrerPhone})" else "",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = EmeraldGreen
                            )
                        }

                        if (currentInquiry.hvacCompany.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "HVAC Contractor: ${currentInquiry.hvacCompany}" + if (currentInquiry.hvacContact.isNotBlank()) " (${currentInquiry.hvacContact})" else "",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (currentInquiry.location.isNotBlank()) {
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
                                    text = currentInquiry.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Estimated Deal Value",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = currencyFormat.format(currentInquiry.estimatedValue),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmeraldGreen
                                    )
                                )
                            }

                            Button(
                                onClick = { showAddUpdateDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("log_update_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PostAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Log Activity")
                            }
                        }
                    }
                }

                // Tab Header (Stakeholders, Updates, Pipeline, Reminders)
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Stakeholders", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_stakeholders")
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Updates (${updates.size})", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_updates")
                    )
                    Tab(
                        selected = selectedTabIndex == 2,
                        onClick = { selectedTabIndex = 2 },
                        text = { Text("Pipeline", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_pipeline")
                    )
                    Tab(
                        selected = selectedTabIndex == 3,
                        onClick = { selectedTabIndex = 3 },
                        text = { Text("Reminders (${reminders.size})", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_reminders")
                    )
                }

                // Tab Content
                when (selectedTabIndex) {
                    0 -> StakeholdersTab(currentInquiry)
                    1 -> UpdatesTab(updates = updates, onLogUpdateClick = { showAddUpdateDialog = true })
                    2 -> PipelineTrackingTab(inquiry = currentInquiry, onUpdateStatus = { newStatus ->
                        viewModel.updateInquiryStatus(currentInquiry, newStatus)
                    })
                    3 -> RemindersTab(
                        reminders = reminders,
                        onAddReminderClick = { showAddReminderDialog = true },
                        onToggleCompletion = { reminder -> viewModel.toggleReminderCompletion(reminder) }
                    )
                }
            }

            // Dialog for Log New Update
            if (showAddUpdateDialog) {
                AddUpdateDialog(
                    inquiryId = currentInquiry.id,
                    inquiryTitle = currentInquiry.title,
                    onDismiss = { showAddUpdateDialog = false },
                    onSave = { type, title, details ->
                        viewModel.addUpdate(currentInquiry.id, currentInquiry.title, type, title, details)
                        showAddUpdateDialog = false
                    }
                )
            }

            // Dialog for Add Follow-Up Reminder
            if (showAddReminderDialog) {
                AddReminderDialog(
                    inquiryId = currentInquiry.id,
                    inquiryTitle = currentInquiry.title,
                    onDismiss = { showAddReminderDialog = false },
                    onSave = { stakeholder, note, hours, customTime ->
                        viewModel.addFollowUpReminder(
                            inquiryId = currentInquiry.id,
                            inquiryTitle = currentInquiry.title,
                            stakeholderType = stakeholder,
                            reminderNote = note,
                            hoursFromNow = hours,
                            customScheduledTime = customTime
                        )
                        showAddReminderDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun StakeholdersTab(inquiry: com.example.data.model.Inquiry) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Key Project Stakeholders",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Direct contacts for General Contractor, Consultants, Sub-Contractors & PMC",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 1. Inquiry Brought By (Individual Referrer)
        if (inquiry.referrerName.isNotBlank()) {
            item {
                StakeholderCard(
                    category = StakeholderCategory.INDIVIDUAL,
                    companyName = inquiry.referrerName,
                    contactPerson = "Inquiry Referrer",
                    phone = inquiry.referrerPhone,
                    email = inquiry.referrerEmail
                )
            }
        }

        // 2. HVAC Contractor
        if (inquiry.hvacCompany.isNotBlank()) {
            item {
                StakeholderCard(
                    category = StakeholderCategory.HVAC,
                    companyName = inquiry.hvacCompany,
                    contactPerson = inquiry.hvacContact,
                    phone = inquiry.hvacPhone,
                    email = inquiry.hvacEmail
                )
            }
        }

        // 3. GC (General Contractor)
        if (inquiry.gcCompany.isNotBlank() || (inquiry.referrerName.isBlank() && inquiry.hvacCompany.isBlank() && inquiry.pmcCompany.isBlank() && inquiry.consultantCompany.isBlank() && inquiry.subContractorCompany.isBlank())) {
            item {
                StakeholderCard(
                    category = StakeholderCategory.GC,
                    companyName = inquiry.gcCompany,
                    contactPerson = inquiry.gcContact,
                    phone = inquiry.gcPhone,
                    email = inquiry.gcEmail
                )
            }
        }

        // 4. PMC (Project Management Consultant)
        if (inquiry.pmcCompany.isNotBlank()) {
            item {
                StakeholderCard(
                    category = StakeholderCategory.PMC,
                    companyName = inquiry.pmcCompany,
                    contactPerson = inquiry.pmcContact,
                    phone = inquiry.pmcPhone,
                    email = inquiry.pmcEmail
                )
            }
        }

        // 5. Consultant (Design & Specs)
        if (inquiry.consultantCompany.isNotBlank()) {
            item {
                StakeholderCard(
                    category = StakeholderCategory.CONSULTANT,
                    companyName = inquiry.consultantCompany,
                    contactPerson = inquiry.consultantContact,
                    phone = inquiry.consultantPhone,
                    email = inquiry.consultantEmail
                )
            }
        }

        // 6. Sub-Contractor / Contractor
        if (inquiry.subContractorCompany.isNotBlank()) {
            item {
                StakeholderCard(
                    category = StakeholderCategory.CONTRACTOR,
                    companyName = inquiry.subContractorCompany,
                    contactPerson = inquiry.subContractorContact,
                    phone = inquiry.subContractorPhone,
                    email = inquiry.subContractorEmail
                )
            }
        }
    }
}

@Composable
fun UpdatesTab(
    updates: List<com.example.data.model.InquiryUpdate>,
    onLogUpdateClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Activity Log & Updates History",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Button(
                    onClick = onLogUpdateClick,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Log")
                }
            }
        }

        if (updates.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No activity logs registered yet. Click 'Add Log' to start recording interactions.")
                }
            }
        } else {
            items(updates, key = { it.id }) { update ->
                UpdateTimelineItem(update = update)
            }
        }
    }
}

@Composable
fun PipelineTrackingTab(
    inquiry: com.example.data.model.Inquiry,
    onUpdateStatus: (InquiryStatus) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Sales Pipeline Stage Tracker",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Advance or change current deal stage in the pipeline:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(InquiryStatus.entries.toList()) { stage ->
            val isCurrent = inquiry.status == stage
            val isPassed = stage.stepIndex < inquiry.status.stepIndex

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUpdateStatus(stage) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                border = if (isCurrent) CardDefaults.outlinedCardBorder() else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isCurrent -> CyanAccent
                                        isPassed -> EmeraldGreen
                                        else -> Color.Gray.copy(alpha = 0.3f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPassed) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    text = "${stage.stepIndex + 1}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = stage.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                            if (isCurrent) {
                                Text(
                                    text = "Current Stage",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (!isCurrent) {
                        Button(
                            onClick = { onUpdateStatus(stage) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Set Stage", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RemindersTab(
    reminders: List<com.example.data.model.FollowUpReminder>,
    onAddReminderClick: () -> Unit,
    onToggleCompletion: (com.example.data.model.FollowUpReminder) -> Unit
) {
    val dateFormat = SimpleDateFormat("MMM dd • h:mm a", Locale.getDefault())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Follow-Up Notifications & Reminders",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Scheduled push alerts for GC, PMC & Consultants",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onAddReminderClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                    modifier = Modifier.testTag("schedule_reminder_button")
                ) {
                    Icon(imageVector = Icons.Default.AddAlert, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Schedule")
                }
            }
        }

        if (reminders.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No follow-up reminders set for this inquiry.")
                }
            }
        } else {
            items(reminders, key = { it.id }) { reminder ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = reminder.isCompleted,
                            onCheckedChange = { onToggleCompletion(reminder) }
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = reminder.stakeholderType,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = dateFormat.format(Date(reminder.scheduledTime)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = reminder.reminderNote,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (reminder.isCompleted) FontWeight.Normal else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddUpdateDialog(
    inquiryId: Long,
    inquiryTitle: String,
    onDismiss: () -> Unit,
    onSave: (UpdateType, String, String) -> Unit
) {
    var selectedType by remember { mutableStateOf(UpdateType.MEETING) }
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }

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
                Text(
                    text = "Log Activity Update",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )

                Text(
                    text = "Inquiry: $inquiryTitle",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Update Type Picker
                Column {
                    Text(text = "Interaction Type", style = MaterialTheme.typography.labelSmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box {
                        Button(
                            onClick = { dropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(selectedType.displayName, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            UpdateType.entries.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type.displayName) },
                                    onClick = {
                                        selectedType = type
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Activity Title / Summary") },
                    placeholder = { Text("e.g., PMC Technical Review Meeting") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("update_title_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Detailed Notes & Action Points") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 3
                )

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
                            if (title.isNotBlank()) {
                                onSave(selectedType, title, details)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("save_update_button")
                    ) {
                        Text("Save Log")
                    }
                }
            }
        }
    }
}

@Composable
fun AddReminderDialog(
    inquiryId: Long,
    inquiryTitle: String,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Long?) -> Unit
) {
    var stakeholderType by remember { mutableStateOf("GC") }
    var note by remember { mutableStateOf("") }
    var selectedPreset by remember { mutableIntStateOf(1) } // 1: 1 Min Test, 2: 1 Hour, 3: 4 Hours, 4: 24 Hours
    var selectedHours by remember { mutableIntStateOf(1) }
    var customTimeMillis by remember { mutableStateOf<Long?>(null) }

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
                Text(
                    text = "Schedule Follow-Up Task Alert",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )

                Text(
                    text = "Target Inquiry: $inquiryTitle",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Stakeholder Picker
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
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(2.dp)
                        ) {
                            Text(st, style = MaterialTheme.typography.labelSmall, color = if (stakeholderType == st) NavyPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Follow-Up Action Note") },
                    placeholder = { Text("e.g. Call PMC lead for wind pressure test report") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_note_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Text(text = "Schedule Notification Timer:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = listOf(
                        Triple(1, "⚡ 1 Min Test", { selectedHours = 1; customTimeMillis = System.currentTimeMillis() + 60000L }),
                        Triple(2, "1 Hour", { selectedHours = 1; customTimeMillis = null }),
                        Triple(3, "4 Hours", { selectedHours = 4; customTimeMillis = null }),
                        Triple(4, "24 Hours", { selectedHours = 24; customTimeMillis = null })
                    )

                    presets.forEach { (id, label, action) ->
                        Button(
                            onClick = {
                                selectedPreset = id
                                action()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedPreset == id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(2.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (selectedPreset == id) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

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
                            if (note.isNotBlank()) {
                                val timeToPass = if (selectedPreset == 1) System.currentTimeMillis() + 60000L else customTimeMillis
                                onSave(stakeholderType, note, selectedHours, timeToPass)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("save_reminder_button")
                    ) {
                        Text("Schedule Alarm", color = NavyPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
