package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.ExtendedFloatingActionButton
import com.example.data.model.InquiryPriority
import com.example.data.model.InquirySource
import com.example.data.model.InquiryStatus
import com.example.data.model.SortOrder
import com.example.data.model.StakeholderCategory
import com.example.data.model.UpdateType
import com.example.data.model.ValueRangeFilter
import com.example.ui.components.AutoBackupDialog
import com.example.ui.components.ContinuousMonitorDialog
import com.example.ui.components.InquiryCard
import com.example.ui.components.InquiryMapView
import com.example.ui.components.MetricsBanner
import com.example.ui.components.QuickVoiceNoteDialog
import com.example.ui.components.SwipeableInquiryCard
import com.example.ui.components.UserLoginDialog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NavyPrimary
import com.example.ui.viewmodel.SalesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: SalesViewModel,
    onInquiryClick: (Long) -> Unit,
    onAddNewInquiryClick: () -> Unit,
    onEditInquiryClick: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val inquiries by viewModel.inquiries.collectAsStateWithLifecycle()
    val allInquiriesList by viewModel.allInquiriesList.collectAsStateWithLifecycle()
    val totalValue by viewModel.totalPipelineValue.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatusFilter.collectAsStateWithLifecycle()
    val selectedStakeholder by viewModel.selectedStakeholderFilter.collectAsStateWithLifecycle()
    val selectedPriority by viewModel.selectedPriorityFilter.collectAsStateWithLifecycle()
    val selectedSource by viewModel.selectedSourceFilter.collectAsStateWithLifecycle()
    val selectedValueRange by viewModel.selectedValueRangeFilter.collectAsStateWithLifecycle()
    val selectedSortOrder by viewModel.selectedSortOrder.collectAsStateWithLifecycle()
    val hasActiveFilters by viewModel.hasActiveFilters.collectAsStateWithLifecycle()
    val reminders by viewModel.allReminders.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()

    val isAutoBackupEnabled by viewModel.isAutoBackupEnabled.collectAsStateWithLifecycle()
    val lastBackupTime by viewModel.lastBackupTimestamp.collectAsStateWithLifecycle()
    val backupCount by viewModel.backupCount.collectAsStateWithLifecycle()
    val backupStatusMessage by viewModel.backupStatusMessage.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()

    var showUserDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showVoiceNoteDialog by remember { mutableStateOf(false) }
    var showMonitorDialog by remember { mutableStateOf(false) }
    var targetVoiceNoteInquiryId by remember { mutableStateOf<Long?>(null) }
    var isMapViewActive by remember { mutableStateOf(false) }

    val pendingRemindersCount = reminders.count { !it.isCompleted }
    val wonDealsCount = allInquiriesList.count { it.status == InquiryStatus.WON }
    val activeDealsCount = allInquiriesList.count { it.status != InquiryStatus.WON && it.status != InquiryStatus.LOST }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Syncro Sales force",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Inquiries, Stakeholders & Pipeline",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showMonitorDialog = true },
                        modifier = Modifier.testTag("dashboard_live_monitor_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tv,
                            contentDescription = "Continuous Live Monitor & Safe URL Link",
                            tint = CyanAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.toggleDarkMode() },
                        modifier = Modifier.testTag("dashboard_theme_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    IconButton(
                        onClick = { showBackupDialog = true },
                        modifier = Modifier.testTag("dashboard_backup_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                if (isAutoBackupEnabled) {
                                    Surface(
                                        shape = CircleShape,
                                        color = EmeraldGreen,
                                        modifier = Modifier.size(8.dp)
                                    ) {}
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = "Auto Backup Engine",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { showUserDialog = true },
                        modifier = Modifier.testTag("dashboard_user_profile_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                Surface(
                                    shape = CircleShape,
                                    color = if (currentUser?.isGoogleAccount == true) Color(0xFF4285F4) else EmeraldGreen,
                                    modifier = Modifier.size(10.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
                                ) {}
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "User Login Details",
                                tint = if (currentUser?.isGoogleAccount == true) CyanAccent else Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick Voice-to-Text Note FAB
                FloatingActionButton(
                    onClick = {
                        targetVoiceNoteInquiryId = null
                        showVoiceNoteDialog = true
                    },
                    containerColor = NavyPrimary,
                    contentColor = CyanAccent,
                    shape = CircleShape,
                    modifier = Modifier.testTag("quick_voice_note_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.RecordVoiceOver,
                        contentDescription = "Quick Voice Note",
                        modifier = Modifier.size(26.dp)
                    )
                }

                // New Sales Inquiry FAB
                FloatingActionButton(
                    onClick = onAddNewInquiryClick,
                    containerColor = CyanAccent,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.testTag("add_inquiry_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "New Sales Inquiry",
                        modifier = Modifier.size(28.dp)
                    )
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
            // Metrics Executive Banner & Dashboard Analytics
            item {
                MetricsBanner(
                    totalPipelineValue = totalValue,
                    activeInquiriesCount = activeDealsCount,
                    wonDealsCount = wonDealsCount,
                    pendingRemindersCount = pendingRemindersCount,
                    allInquiries = allInquiriesList
                )
            }

            // Search Bar for Quick Lookup
            item {
                Column {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.searchQuery.value = it },
                        placeholder = { Text("Search project name or stakeholder name...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search Inquiries",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { viewModel.searchQuery.value = "" },
                                    modifier = Modifier.testTag("clear_search_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear Search"
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_inquiries_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        singleLine = true
                    )
                }
            }

            // Stakeholder Category Tabs Filter (GC, PMC, Consultant, Contractor)
            item {
                Column {
                    Text(
                        text = "Stakeholder Filter",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedStakeholder == null,
                            onClick = { viewModel.selectedStakeholderFilter.value = null },
                            label = { Text("All Stakeholders") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                        StakeholderCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedStakeholder == cat,
                                onClick = {
                                    viewModel.selectedStakeholderFilter.value =
                                        if (selectedStakeholder == cat) null else cat
                                },
                                label = { Text("${cat.abbreviation} - ${cat.fullName}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Pipeline Stage Filter Chips
            item {
                Column {
                    Text(
                        text = "Pipeline Stage Filter",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedStatus == null,
                            onClick = { viewModel.selectedStatusFilter.value = null },
                            label = { Text("All Pipeline Stages") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                        InquiryStatus.entries.forEach { status ->
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = {
                                    viewModel.selectedStatusFilter.value =
                                        if (selectedStatus == status) null else status
                                },
                                label = { Text(status.displayName) }
                            )
                        }
                    }
                }
            }

            // Priority Tag Filter Chips
            item {
                Column {
                    Text(
                        text = "Inquiry Priority Tag Filter",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedPriority == null,
                            onClick = { viewModel.selectedPriorityFilter.value = null },
                            label = { Text("All Priority Tags") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("prio_filter_all")
                        )
                        InquiryPriority.entries.forEach { prio ->
                            val (color, prefix) = when (prio) {
                                InquiryPriority.URGENT -> Color(0xFF9C27B0) to "🔥 "
                                InquiryPriority.HIGH -> CrimsonRed to "🔴 "
                                InquiryPriority.MEDIUM -> AmberGold to "🟡 "
                                InquiryPriority.LOW -> EmeraldGreen to "🟢 "
                            }
                            FilterChip(
                                selected = selectedPriority == prio,
                                onClick = {
                                    viewModel.selectedPriorityFilter.value =
                                        if (selectedPriority == prio) null else prio
                                },
                                label = { Text("$prefix${prio.displayName}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = color,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("prio_filter_${prio.name}")
                            )
                        }
                    }
                }
            }

            // Value Range & Source Filters
            item {
                Column {
                    Text(
                        text = "Value Range & Lead Source Filter",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ValueRangeFilter.entries.forEach { vr ->
                            FilterChip(
                                selected = selectedValueRange == vr,
                                onClick = {
                                    viewModel.selectedValueRangeFilter.value =
                                        if (selectedValueRange == vr) null else vr
                                },
                                label = { Text(vr.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("value_filter_${vr.name}")
                            )
                        }

                        InquirySource.entries.forEach { src ->
                            FilterChip(
                                selected = selectedSource == src,
                                onClick = {
                                    viewModel.selectedSourceFilter.value =
                                        if (selectedSource == src) null else src
                                },
                                label = { Text("Source: ${src.displayName}") },
                                modifier = Modifier.testTag("source_filter_${src.name}")
                            )
                        }
                    }
                }
            }

            // Sorting Options
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Sort By:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SortOrder.entries.forEach { sort ->
                        FilterChip(
                            selected = selectedSortOrder == sort,
                            onClick = { viewModel.selectedSortOrder.value = sort },
                            label = { Text(sort.displayName) },
                            modifier = Modifier.testTag("sort_chip_${sort.name}")
                        )
                    }
                }
            }

            // View Mode Selector: List View vs Map View
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = { isMapViewActive = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isMapViewActive) NavyPrimary else Color.Transparent,
                                contentColor = if (!isMapViewActive) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            elevation = null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("toggle_list_view_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.List,
                                    contentDescription = "List View",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("List View (${inquiries.size})", fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = { isMapViewActive = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isMapViewActive) NavyPrimary else Color.Transparent,
                                contentColor = if (isMapViewActive) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            elevation = null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("toggle_map_view_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = "Map View",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Map View 🗺️", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Inquiries Content (Map View OR List View)
            if (isMapViewActive) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(520.dp)
                    ) {
                        InquiryMapView(
                            inquiries = inquiries,
                            onInquiryClick = onInquiryClick,
                            onQuickStatusAdvance = { inquiry ->
                                val nextIndex = inquiry.status.stepIndex + 1
                                val nextStatus = InquiryStatus.entries.find { it.stepIndex == nextIndex }
                                if (nextStatus != null) {
                                    viewModel.updateInquiryStatus(inquiry, nextStatus, "Advanced stage via map quick action.")
                                }
                            }
                        )
                    }
                }
            } else {
                // Inquiries List Header with Clear All Filters Button & Swipe Hint
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Active Inquiries (${inquiries.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )

                            if (hasActiveFilters) {
                                Surface(
                                    onClick = { viewModel.clearAllFilters() },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.testTag("clear_filters_button")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Clear All Filters",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                        }

                        if (inquiries.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "💡 Swipe right to call contact • Swipe left to advance stage",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Empty State or List Cards
                if (inquiries.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.WorkHistory,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No Inquiries Found",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Try adjusting your search query, priority tag, or pipeline filters",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = inquiries,
                        key = { it.id }
                    ) { inquiry ->
                        SwipeableInquiryCard(
                            inquiry = inquiry,
                            onCardClick = { onInquiryClick(inquiry.id) },
                            onEditClick = if (onEditInquiryClick != null) { { onEditInquiryClick(inquiry.id) } } else null,
                            onVoiceNoteClick = {
                                targetVoiceNoteInquiryId = inquiry.id
                                showVoiceNoteDialog = true
                            },
                            onQuickStatusAdvance = {
                                val nextIndex = inquiry.status.stepIndex + 1
                                val nextStatus = InquiryStatus.entries.find { it.stepIndex == nextIndex }
                                if (nextStatus != null) {
                                    viewModel.updateInquiryStatus(inquiry, nextStatus, "Advanced stage via dashboard swipe action.")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showUserDialog) {
        UserLoginDialog(
            currentUser = currentUser,
            allUsers = allUsers,
            isDarkMode = isDarkMode,
            onToggleDarkMode = { viewModel.toggleDarkMode() },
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

    if (showBackupDialog) {
        AutoBackupDialog(
            isAutoBackupEnabled = isAutoBackupEnabled,
            lastBackupTime = lastBackupTime,
            backupCount = backupCount,
            statusMessage = backupStatusMessage,
            onToggleAutoBackup = { enabled -> viewModel.toggleAutoBackup(enabled) },
            onManualBackupNow = { viewModel.triggerAutoBackup("Manual Backup by user") },
            onRestoreFromBackup = { viewModel.restoreFromBackup() },
            onGetBackupJson = { viewModel.getBackupJsonString() },
            onDismiss = { showBackupDialog = false }
        )
    }

    if (showVoiceNoteDialog) {
        QuickVoiceNoteDialog(
            inquiries = allInquiriesList,
            initialInquiryId = targetVoiceNoteInquiryId,
            onDismiss = { showVoiceNoteDialog = false },
            onSaveVoiceNote = { inquiryId, inquiryTitle, noteText ->
                viewModel.addUpdate(
                    inquiryId = inquiryId,
                    inquiryTitle = inquiryTitle,
                    updateType = UpdateType.NOTE,
                    title = "🎤 Voice Note Recorded",
                    details = noteText
                )
            }
        )
    }

    if (showMonitorDialog) {
        ContinuousMonitorDialog(
            currentUser = currentUser,
            inquiries = allInquiriesList,
            onDismiss = { showMonitorDialog = false }
        )
    }
}
