package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PublishedWithChanges
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Inquiry
import com.example.data.model.InquiryUpdate
import com.example.data.model.UpdateType
import com.example.ui.components.UserLoginDialog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.viewmodel.SalesViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(
    viewModel: SalesViewModel,
    onInquiryClick: (Long) -> Unit
) {
    val allUpdates by viewModel.allUpdates.collectAsState()
    val unreadCount by viewModel.unreadUpdateCount.collectAsState()
    val allInquiries by viewModel.inquiries.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()

    var selectedFilterType by remember { mutableStateOf<UpdateType?>(null) }
    var showPostUpdateDialog by remember { mutableStateOf(false) }
    var showUserDialog by remember { mutableStateOf(false) }

    val filteredUpdates = remember(allUpdates, selectedFilterType) {
        if (selectedFilterType == null) allUpdates
        else allUpdates.filter { it.updateType == selectedFilterType }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Updates Provided Log", fontWeight = FontWeight.Bold)
                            if (unreadCount > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = Color.Red,
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "$unreadCount NEW",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${allUpdates.size} total updates provided across inquiries",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    // User login profile badge button
                    IconButton(
                        onClick = { showUserDialog = true },
                        modifier = Modifier.testTag("user_profile_button")
                    ) {
                        BadgedBox(
                            badge = {
                                Surface(
                                    shape = CircleShape,
                                    color = EmeraldGreen,
                                    modifier = Modifier.size(8.dp)
                                ) {}
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "User Profile",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showPostUpdateDialog = true },
                containerColor = RoyalBlue,
                contentColor = Color.White,
                modifier = Modifier.testTag("post_update_fab")
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Provide Update")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Provide Update", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Total Updates Header Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("updates_metric_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyPrimary)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "NUMBER OF UPDATES PROVIDED",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        ),
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${allUpdates.size}",
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 36.sp
                                        ),
                                        color = CyanAccent
                                    )
                                }

                                Surface(
                                    color = Color.White.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = null,
                                            tint = CyanAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Logged Activity",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Breakdown Mini Counts
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                UpdateBreakdownChip(
                                    label = "Meetings",
                                    count = allUpdates.count { it.updateType == UpdateType.MEETING },
                                    color = RoyalBlue,
                                    modifier = Modifier.weight(1f)
                                )
                                UpdateBreakdownChip(
                                    label = "Site Visits",
                                    count = allUpdates.count { it.updateType == UpdateType.SITE_VISIT },
                                    color = CyanAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                UpdateBreakdownChip(
                                    label = "Quotes",
                                    count = allUpdates.count { it.updateType == UpdateType.QUOTATION },
                                    color = EmeraldGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                UpdateBreakdownChip(
                                    label = "Calls/Other",
                                    count = allUpdates.count { it.updateType == UpdateType.CALL || it.updateType == UpdateType.STATUS_CHANGE || it.updateType == UpdateType.NOTE },
                                    color = AmberGold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Notification Alerts Section (if unread updates exist)
                if (unreadCount > 0) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notifications_alert_card"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = AmberGold.copy(alpha = 0.12f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AmberGold)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = AmberGold,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "$unreadCount New Update Notifications",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "Recent activity logged that requires attention",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Button(
                                    onClick = { viewModel.markAllUpdatesAsRead() },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                                    modifier = Modifier.testTag("mark_all_read_btn")
                                ) {
                                    Icon(Icons.Default.MarkEmailRead, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Dismiss All", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Filter Category Row
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChipItem(
                                label = "All Updates (${allUpdates.size})",
                                isSelected = selectedFilterType == null,
                                onClick = { selectedFilterType = null }
                            )
                        }
                        items(UpdateType.values()) { type ->
                            val count = allUpdates.count { it.updateType == type }
                            FilterChipItem(
                                label = "${type.displayName} ($count)",
                                isSelected = selectedFilterType == type,
                                onClick = { selectedFilterType = type }
                            )
                        }
                    }
                }

                // Updates Feed List
                if (filteredUpdates.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No updates found",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Click 'Provide Update' below to log your first client, site, or proposal update.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    items(filteredUpdates) { update ->
                        val parentInquiry = allInquiries.find { it.id == update.inquiryId }
                        UpdateItemCard(
                            update = update,
                            inquiryTitle = parentInquiry?.title ?: "Inquiry #${update.inquiryId}",
                            clientName = parentInquiry?.clientName ?: "",
                            onClick = {
                                viewModel.markUpdateAsRead(update.id)
                                if (parentInquiry != null) {
                                    onInquiryClick(parentInquiry.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // User Credentials Dialog
    if (showUserDialog) {
        UserLoginDialog(
            currentUser = currentUser,
            allUsers = allUsers,
            isBiometricEnabled = isBiometricEnabled,
            onToggleBiometric = { viewModel.toggleBiometricSecurity(it) },
            onDismiss = { showUserDialog = false },
            onSelectUser = { userId -> viewModel.switchUser(userId) },
            onGoogleLogin = { email, name ->
                viewModel.loginWithGoogleAccount(email, name)
            },
            onPhoneLogin = { phone, name ->
                viewModel.loginWithPhoneNumber(phone, name)
            },
            onCreateUser = { username, pin, name, role, email, phone ->
                viewModel.createNewUser(username, pin, name, role, email, phone)
            }
        )
    }

    // Post Update Dialog
    if (showPostUpdateDialog) {
        PostUpdateModalDialog(
            inquiries = allInquiries,
            currentUser = currentUser,
            onDismiss = { showPostUpdateDialog = false },
            onPostUpdate = { inquiryId, inquiryTitle, type, title, details ->
                viewModel.addUpdate(inquiryId, inquiryTitle, type, title, details)
                showPostUpdateDialog = false
            }
        )
    }
}

@Composable
fun UpdateBreakdownChip(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FilterChipItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) RoyalBlue else MaterialTheme.colorScheme.surfaceVariant,
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun UpdateItemCard(
    update: InquiryUpdate,
    inquiryTitle: String,
    clientName: String,
    onClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(update.timestamp))

    val (icon, color) = when (update.updateType) {
        UpdateType.MEETING -> Icons.Default.Groups to RoyalBlue
        UpdateType.SITE_VISIT -> Icons.Default.Engineering to CyanAccent
        UpdateType.CALL -> Icons.Default.Phone to EmeraldGreen
        UpdateType.QUOTATION -> Icons.Default.Description to AmberGold
        UpdateType.STATUS_CHANGE -> Icons.Default.PublishedWithChanges to RoyalBlue
        UpdateType.NOTE -> Icons.Default.Note to Color(0xFF8E24AA)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("update_item_${update.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (!update.isRead) color.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
        ),
        border = if (!update.isRead) androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f)) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(color.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = inquiryTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (clientName.isNotBlank()) {
                            Text(
                                text = "Client: $clientName",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (!update.isRead) {
                    Surface(
                        color = Color.Red,
                        shape = CircleShape
                    ) {
                        Text(
                            text = "NEW",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = color.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${update.updateType.displayName}: ${update.title}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = color,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            if (update.details.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = update.details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "By: ${update.loggedBy}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostUpdateModalDialog(
    inquiries: List<Inquiry>,
    currentUser: com.example.data.model.User?,
    onDismiss: () -> Unit,
    onPostUpdate: (inquiryId: Long, inquiryTitle: String, type: UpdateType, title: String, details: String) -> Unit
) {
    var selectedInquiry by remember { mutableStateOf<Inquiry?>(inquiries.firstOrNull()) }
    var inquiryDropdownExpanded by remember { mutableStateOf(false) }

    var selectedType by remember { mutableStateOf(UpdateType.MEETING) }
    var typeDropdownExpanded by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().testTag("post_update_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = RoyalBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Provide Sales Update", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Inquiry Selector
                ExposedDropdownMenuBox(
                    expanded = inquiryDropdownExpanded,
                    onExpandedChange = { inquiryDropdownExpanded = !inquiryDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedInquiry?.title ?: "Select Inquiry",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Inquiry") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = inquiryDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .testTag("update_inquiry_dropdown"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = inquiryDropdownExpanded,
                        onDismissRequest = { inquiryDropdownExpanded = false }
                    ) {
                        inquiries.forEach { inq ->
                            DropdownMenuItem(
                                text = { Text("${inq.title} (${inq.clientName})") },
                                onClick = {
                                    selectedInquiry = inq
                                    inquiryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Update Type Dropdown
                ExposedDropdownMenuBox(
                    expanded = typeDropdownExpanded,
                    onExpandedChange = { typeDropdownExpanded = !typeDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedType.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Update Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .testTag("update_type_dropdown"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = typeDropdownExpanded,
                        onDismissRequest = { typeDropdownExpanded = false }
                    ) {
                        UpdateType.values().forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.displayName) },
                                onClick = {
                                    selectedType = type
                                    typeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Update Title / Subject") },
                    placeholder = { Text("e.g. Site Inspection completed with GC") },
                    modifier = Modifier.fillMaxWidth().testTag("update_title_field"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Update Notes / Action Items") },
                    placeholder = { Text("Enter detailed discussion notes, outcome or next steps...") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("update_details_field"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = RoyalBlue.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Signing update as: ${currentUser?.fullName ?: "Sales Manager"} (${currentUser?.role ?: "Sales Team"})",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalBlue,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val inq = selectedInquiry
                        if (inq != null && title.isNotBlank()) {
                            onPostUpdate(inq.id, inq.title, selectedType, title, details)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("submit_post_update_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Post & Provide Update", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
