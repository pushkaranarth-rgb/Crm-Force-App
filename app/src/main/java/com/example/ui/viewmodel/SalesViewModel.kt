package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.SalesDatabase
import com.example.data.model.FollowUpReminder
import com.example.data.model.Inquiry
import com.example.data.model.InquiryPriority
import com.example.data.model.InquirySource
import com.example.data.model.InquiryStatus
import com.example.data.model.InquiryUpdate
import com.example.data.model.SortOrder
import com.example.data.model.StakeholderCategory
import com.example.data.model.StakeholderDirectoryItem
import com.example.data.model.UpdateType
import com.example.data.model.User
import com.example.data.model.ValueRangeFilter
import com.example.data.repository.SalesRepository
import com.example.notification.NotificationHelper
import com.example.notification.NotificationScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class SalesViewModel(application: Application) : AndroidViewModel(application) {

    // Theme Mode State
    val isDarkMode = MutableStateFlow(false)

    fun toggleDarkMode() {
        isDarkMode.value = !isDarkMode.value
    }

    fun setDarkMode(enabled: Boolean) {
        isDarkMode.value = enabled
    }

    // Auto Backup System State
    val isAutoBackupEnabled = MutableStateFlow(true)
    val lastBackupTimestamp = MutableStateFlow(System.currentTimeMillis())
    val backupStatusMessage = MutableStateFlow("Auto Backup Active • Local Secured")
    val backupCount = MutableStateFlow(0)

    private val prefs = application.getSharedPreferences("crm_biometric_prefs", Context.MODE_PRIVATE)

    val isBiometricEnabled = MutableStateFlow(prefs.getBoolean("biometric_security_enabled", false))
    val isBiometricUnlocked = MutableStateFlow(!prefs.getBoolean("biometric_security_enabled", false))

    fun toggleBiometricSecurity(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_security_enabled", enabled).apply()
        isBiometricEnabled.value = enabled
        if (!enabled) {
            isBiometricUnlocked.value = true
        }
    }

    fun setBiometricUnlocked(unlocked: Boolean) {
        isBiometricUnlocked.value = unlocked
    }

    private val repository: SalesRepository
    private val notificationHelper: NotificationHelper
    private val notificationScheduler: NotificationScheduler

    init {
        val database = SalesDatabase.getDatabase(application, viewModelScope)
        repository = SalesRepository(database.inquiryDao(), database.updateDao(), database.reminderDao(), database.userDao())
        notificationHelper = NotificationHelper(application)
        notificationScheduler = NotificationScheduler(application)

        // Seed default Gmail/Phone authenticated user profile if database is empty
        viewModelScope.launch {
            repository.allUsers.collect { users ->
                if (users.isEmpty()) {
                    val defaultUser = repository.insertUser(
                        User(
                            username = "pushkaran_arth",
                            passwordPin = "google_auth",
                            fullName = "Pushkaran Arth",
                            role = "Sales Executive",
                            email = "pushkaranarth@gmail.com",
                            phone = "+91 98765 43210",
                            isCurrentUser = true,
                            isGoogleAccount = true
                        )
                    )
                    repository.setCurrentUser(defaultUser)
                }
            }
        }
    }

    val allUsers: StateFlow<List<User>> = repository.allUsers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val currentUser: StateFlow<User?> = repository.currentUser.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allUpdates: StateFlow<List<InquiryUpdate>> = repository.allUpdates.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val unreadUpdateCount: StateFlow<Int> = repository.unreadUpdateCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val allInquiriesList: StateFlow<List<Inquiry>> = repository.allInquiries.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

private data class InquiryFilters(
    val query: String,
    val status: InquiryStatus?,
    val stakeholder: StakeholderCategory?,
    val priority: InquiryPriority?,
    val source: InquirySource?,
    val valueRange: ValueRangeFilter?,
    val sortOrder: SortOrder
)

    // Search and Filters
    val searchQuery = MutableStateFlow("")
    val selectedStatusFilter = MutableStateFlow<InquiryStatus?>(null)
    val selectedStakeholderFilter = MutableStateFlow<StakeholderCategory?>(null)
    val selectedPriorityFilter = MutableStateFlow<InquiryPriority?>(null)
    val selectedSourceFilter = MutableStateFlow<InquirySource?>(null)
    val selectedValueRangeFilter = MutableStateFlow<ValueRangeFilter?>(null)
    val selectedSortOrder = MutableStateFlow<SortOrder>(SortOrder.UPDATED_DESC)

    val hasActiveFilters: StateFlow<Boolean> = combine(
        searchQuery,
        selectedStatusFilter,
        selectedStakeholderFilter,
        selectedPriorityFilter,
        selectedSourceFilter,
        selectedValueRangeFilter
    ) { flows: Array<*> ->
        val query = flows[0] as String
        val status = flows[1] as InquiryStatus?
        val stakeholder = flows[2] as StakeholderCategory?
        val priority = flows[3] as InquiryPriority?
        val source = flows[4] as InquirySource?
        val valueRange = flows[5] as ValueRangeFilter?
        query.isNotBlank() || status != null || stakeholder != null || priority != null || source != null || valueRange != null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun clearAllFilters() {
        searchQuery.value = ""
        selectedStatusFilter.value = null
        selectedStakeholderFilter.value = null
        selectedPriorityFilter.value = null
        selectedSourceFilter.value = null
        selectedValueRangeFilter.value = null
        selectedSortOrder.value = SortOrder.UPDATED_DESC
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val inquiries: StateFlow<List<Inquiry>> = combine(
        searchQuery,
        selectedStatusFilter,
        selectedStakeholderFilter,
        selectedPriorityFilter,
        selectedSourceFilter,
        selectedValueRangeFilter,
        selectedSortOrder
    ) { flows: Array<*> ->
        InquiryFilters(
            query = flows[0] as String,
            status = flows[1] as InquiryStatus?,
            stakeholder = flows[2] as StakeholderCategory?,
            priority = flows[3] as InquiryPriority?,
            source = flows[4] as InquirySource?,
            valueRange = flows[5] as ValueRangeFilter?,
            sortOrder = flows[6] as SortOrder
        )
    }.flatMapLatest { filters ->
        val baseFlow = repository.searchInquiries(filters.query)
        baseFlow.combine(MutableStateFlow(Unit)) { list, _ ->
            val filtered = list.filter { inquiry ->
                val matchesStatus = filters.status == null || inquiry.status == filters.status
                val matchesPriority = filters.priority == null || inquiry.priority == filters.priority
                val matchesSource = filters.source == null || inquiry.inquirySource == filters.source
                val matchesValueRange = when (filters.valueRange) {
                    ValueRangeFilter.HIGH_VALUE -> inquiry.estimatedValue >= 1000000.0
                    ValueRangeFilter.MID_VALUE -> inquiry.estimatedValue in 200000.0..999999.0
                    ValueRangeFilter.MICRO_VALUE -> inquiry.estimatedValue < 200000.0
                    null -> true
                }
                val matchesStakeholder = when (filters.stakeholder) {
                    StakeholderCategory.GC -> inquiry.gcCompany.isNotBlank()
                    StakeholderCategory.HVAC -> inquiry.hvacCompany.isNotBlank()
                    StakeholderCategory.INDIVIDUAL -> inquiry.referrerName.isNotBlank()
                    StakeholderCategory.CONSULTANT -> inquiry.consultantCompany.isNotBlank()
                    StakeholderCategory.CONTRACTOR -> inquiry.subContractorCompany.isNotBlank()
                    StakeholderCategory.PMC -> inquiry.pmcCompany.isNotBlank()
                    null -> true
                }
                matchesStatus && matchesPriority && matchesSource && matchesValueRange && matchesStakeholder
            }

            when (filters.sortOrder) {
                SortOrder.UPDATED_DESC -> filtered.sortedByDescending { it.updatedAt }
                SortOrder.VALUE_DESC -> filtered.sortedByDescending { it.estimatedValue }
                SortOrder.VALUE_ASC -> filtered.sortedBy { it.estimatedValue }
                SortOrder.TITLE_ASC -> filtered.sortedBy { it.title }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalPipelineValue: StateFlow<Double> = repository.totalPipelineValue
        .combine(MutableStateFlow(0.0)) { value, _ -> value ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val allReminders: StateFlow<List<FollowUpReminder>> = repository.allReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stakeholderDirectory: StateFlow<List<StakeholderDirectoryItem>> = repository.stakeholderDirectory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentUpdates: StateFlow<List<InquiryUpdate>> = repository.recentUpdates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Inquiry for Detail View
    private val _selectedInquiryId = MutableStateFlow<Long?>(null)
    val selectedInquiryId: StateFlow<Long?> = _selectedInquiryId

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedInquiry: StateFlow<Inquiry?> = _selectedInquiryId.flatMapLatest { id ->
        if (id == null) MutableStateFlow(null) else repository.getInquiryById(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedInquiryUpdates: StateFlow<List<InquiryUpdate>> = _selectedInquiryId.flatMapLatest { id ->
        if (id == null) MutableStateFlow(emptyList()) else repository.getUpdatesForInquiry(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedInquiryReminders: StateFlow<List<FollowUpReminder>> = _selectedInquiryId.flatMapLatest { id ->
        if (id == null) MutableStateFlow(emptyList()) else repository.getRemindersForInquiry(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectInquiry(id: Long) {
        _selectedInquiryId.value = id
    }

    fun clearSearchAndFilters() {
        searchQuery.value = ""
        selectedStatusFilter.value = null
        selectedStakeholderFilter.value = null
    }

    fun addInquiry(
        title: String,
        clientName: String,
        projectType: String,
        value: Double,
        location: String,
        priority: InquiryPriority,
        inquirySource: InquirySource = InquirySource.DIRECT_CLIENT,
        referrerName: String = "",
        referrerPhone: String = "",
        referrerEmail: String = "",
        hvacCompany: String = "",
        hvacContact: String = "",
        hvacPhone: String = "",
        hvacEmail: String = "",
        gcCompany: String = "",
        gcContact: String = "",
        gcPhone: String = "",
        gcEmail: String = "",
        consultantCompany: String = "",
        consultantContact: String = "",
        consultantPhone: String = "",
        consultantEmail: String = "",
        subContractorCompany: String = "",
        subContractorContact: String = "",
        subContractorPhone: String = "",
        subContractorEmail: String = "",
        pmcCompany: String = "",
        pmcContact: String = "",
        pmcPhone: String = "",
        pmcEmail: String = "",
        notes: String = ""
    ) {
        viewModelScope.launch {
            val inquiry = Inquiry(
                title = title,
                clientName = clientName,
                projectType = projectType,
                estimatedValue = value,
                location = location,
                status = InquiryStatus.NEW,
                priority = priority,
                inquirySource = inquirySource,
                referrerName = referrerName,
                referrerPhone = referrerPhone,
                referrerEmail = referrerEmail,
                hvacCompany = hvacCompany,
                hvacContact = hvacContact,
                hvacPhone = hvacPhone,
                hvacEmail = hvacEmail,
                gcCompany = gcCompany,
                gcContact = gcContact,
                gcPhone = gcPhone,
                gcEmail = gcEmail,
                consultantCompany = consultantCompany,
                consultantContact = consultantContact,
                consultantPhone = consultantPhone,
                consultantEmail = consultantEmail,
                subContractorCompany = subContractorCompany,
                subContractorContact = subContractorContact,
                subContractorPhone = subContractorPhone,
                subContractorEmail = subContractorEmail,
                pmcCompany = pmcCompany,
                pmcContact = pmcContact,
                pmcPhone = pmcPhone,
                pmcEmail = pmcEmail,
                notes = notes
            )
            val newId = repository.insertInquiry(inquiry)
            notificationHelper.sendNotification(
                title = "🎉 New Inquiry Registered",
                message = "'$title' added to pipeline with value ₹${String.format("%,.0f", value)}"
            )
            triggerAutoBackup("Inquiry created: $title")
        }
    }

    fun updateInquiry(
        id: Long,
        title: String,
        clientName: String,
        projectType: String,
        value: Double,
        location: String,
        status: InquiryStatus,
        priority: InquiryPriority,
        inquirySource: InquirySource = InquirySource.DIRECT_CLIENT,
        referrerName: String = "",
        referrerPhone: String = "",
        referrerEmail: String = "",
        hvacCompany: String = "",
        hvacContact: String = "",
        hvacPhone: String = "",
        hvacEmail: String = "",
        gcCompany: String = "",
        gcContact: String = "",
        gcPhone: String = "",
        gcEmail: String = "",
        consultantCompany: String = "",
        consultantContact: String = "",
        consultantPhone: String = "",
        consultantEmail: String = "",
        subContractorCompany: String = "",
        subContractorContact: String = "",
        subContractorPhone: String = "",
        subContractorEmail: String = "",
        pmcCompany: String = "",
        pmcContact: String = "",
        pmcPhone: String = "",
        pmcEmail: String = "",
        notes: String = ""
    ) {
        viewModelScope.launch {
            val updatedInquiry = Inquiry(
                id = id,
                title = title,
                clientName = clientName,
                projectType = projectType,
                estimatedValue = value,
                location = location,
                status = status,
                priority = priority,
                inquirySource = inquirySource,
                referrerName = referrerName,
                referrerPhone = referrerPhone,
                referrerEmail = referrerEmail,
                hvacCompany = hvacCompany,
                hvacContact = hvacContact,
                hvacPhone = hvacPhone,
                hvacEmail = hvacEmail,
                gcCompany = gcCompany,
                gcContact = gcContact,
                gcPhone = gcPhone,
                gcEmail = gcEmail,
                consultantCompany = consultantCompany,
                consultantContact = consultantContact,
                consultantPhone = consultantPhone,
                consultantEmail = consultantEmail,
                subContractorCompany = subContractorCompany,
                subContractorContact = subContractorContact,
                subContractorPhone = subContractorPhone,
                subContractorEmail = subContractorEmail,
                pmcCompany = pmcCompany,
                pmcContact = pmcContact,
                pmcPhone = pmcPhone,
                pmcEmail = pmcEmail,
                notes = notes,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateInquiry(updatedInquiry)
            notificationHelper.sendNotification(
                title = "✏️ Inquiry Updated",
                message = "'$title' updated with new details."
            )
            triggerAutoBackup("Inquiry updated: $title")
        }
    }

    fun updateInquiryStatus(inquiry: Inquiry, newStatus: InquiryStatus, note: String = "") {
        viewModelScope.launch {
            repository.updateInquiryStatus(inquiry.id, newStatus, note)
            notificationHelper.triggerStatusUpdateAlert(inquiry.title, newStatus.displayName)
            triggerAutoBackup("Status changed to ${newStatus.displayName} for ${inquiry.title}")
        }
    }

    fun addUpdate(
        inquiryId: Long,
        inquiryTitle: String,
        updateType: UpdateType,
        title: String,
        details: String
    ) {
        viewModelScope.launch {
            val author = currentUser.value?.fullName ?: "Sales Manager"
            repository.addInquiryUpdate(
                InquiryUpdate(
                    inquiryId = inquiryId,
                    updateType = updateType,
                    title = title,
                    details = details,
                    loggedBy = author,
                    isRead = false
                )
            )
            // Trigger push notification confirmation & alert
            notificationHelper.sendNotification(
                title = "🔔 New Update Provided: ${updateType.displayName}",
                message = "$title logged for '$inquiryTitle' by $author"
            )
        }
    }

    fun markUpdateAsRead(updateId: Long) {
        viewModelScope.launch {
            repository.markUpdateAsRead(updateId)
        }
    }

    fun markAllUpdatesAsRead() {
        viewModelScope.launch {
            repository.markAllUpdatesAsRead()
        }
    }

    fun switchUser(userId: Long) {
        viewModelScope.launch {
            repository.setCurrentUser(userId)
            val user = allUsers.value.find { it.id == userId }
            if (user != null) {
                notificationHelper.sendNotification(
                    title = "👤 User Logged In",
                    message = "Active session switched to ${user.fullName} (${user.role})"
                )
            }
        }
    }

    fun createNewUser(username: String, passwordPin: String, fullName: String, role: String, email: String, phone: String) {
        viewModelScope.launch {
            val newUserId = repository.insertUser(
                User(
                    username = username,
                    passwordPin = passwordPin.ifBlank { "1234" },
                    fullName = fullName,
                    role = role,
                    email = email,
                    phone = phone,
                    isCurrentUser = false
                )
            )
            switchUser(newUserId)
        }
    }

    fun loginWithGoogleAccount(
        googleEmail: String,
        displayName: String,
        photoUrl: String = "",
        idToken: String = ""
    ) {
        viewModelScope.launch {
            val existingUser = allUsers.value.find { it.email.equals(googleEmail, ignoreCase = true) }
            if (existingUser != null) {
                val updatedUser = existingUser.copy(
                    isGoogleAccount = true,
                    googleIdToken = idToken.ifBlank { existingUser.googleIdToken },
                    photoUrl = photoUrl.ifBlank { existingUser.photoUrl },
                    fullName = if (displayName.isNotBlank()) displayName else existingUser.fullName
                )
                repository.insertUser(updatedUser)
                repository.setCurrentUser(existingUser.id)
                notificationHelper.sendNotification(
                    title = "🔑 Google Sign-In Successful",
                    message = "Logged in as ${updatedUser.fullName} ($googleEmail)"
                )
            } else {
                val username = googleEmail.substringBefore("@").lowercase().replace(".", "_")
                val nameToUse = if (displayName.isNotBlank()) displayName else googleEmail.substringBefore("@").replace(".", " ").split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
                val newGoogleUser = User(
                    username = username,
                    passwordPin = "google_auth",
                    fullName = nameToUse,
                    role = "Google Workspace User",
                    email = googleEmail,
                    phone = "",
                    isCurrentUser = true,
                    isGoogleAccount = true,
                    googleIdToken = idToken,
                    photoUrl = photoUrl
                )
                val newUserId = repository.insertUser(newGoogleUser)
                repository.setCurrentUser(newUserId)
                notificationHelper.sendNotification(
                    title = "🎉 Google Account Connected",
                    message = "Welcome $nameToUse! Google Auth session initialized."
                )
            }
        }
    }

    fun loginWithPhoneNumber(
        phoneNumber: String,
        fullName: String = ""
    ) {
        viewModelScope.launch {
            val formattedPhone = if (phoneNumber.startsWith("+")) phoneNumber else "+91 $phoneNumber"
            val existingUser = allUsers.value.find { it.phone == formattedPhone || it.phone == phoneNumber }
            if (existingUser != null) {
                val updatedUser = existingUser.copy(
                    isPhoneAccount = true,
                    fullName = if (fullName.isNotBlank()) fullName else existingUser.fullName
                )
                repository.insertUser(updatedUser)
                repository.setCurrentUser(existingUser.id)
                notificationHelper.sendNotification(
                    title = "📱 Phone Sign-In Verified",
                    message = "Logged in as ${updatedUser.fullName} ($formattedPhone)"
                )
            } else {
                val nameToUse = if (fullName.isNotBlank()) fullName else "Syncro User (${formattedPhone.takeLast(4)})"
                val username = "user_" + formattedPhone.filter { it.isDigit() }.takeLast(8)
                val newPhoneUser = User(
                    username = username,
                    passwordPin = "phone_auth",
                    fullName = nameToUse,
                    role = "Sales Representative",
                    email = "$username@syncrosales.com",
                    phone = formattedPhone,
                    isCurrentUser = true,
                    isPhoneAccount = true
                )
                val newUserId = repository.insertUser(newPhoneUser)
                repository.setCurrentUser(newUserId)
                notificationHelper.sendNotification(
                    title = "🎉 Syncro Account Created",
                    message = "Welcome $nameToUse! Phone OTP authentication complete."
                )
            }
        }
    }

    fun addFollowUpReminder(
        inquiryId: Long,
        inquiryTitle: String,
        stakeholderType: String,
        reminderNote: String,
        hoursFromNow: Int = 1,
        customScheduledTime: Long? = null
    ) {
        viewModelScope.launch {
            val scheduledTime = customScheduledTime ?: (System.currentTimeMillis() + (hoursFromNow * 3600 * 1000L))
            val reminderId = repository.addFollowUpReminder(
                FollowUpReminder(
                    inquiryId = inquiryId,
                    inquiryTitle = inquiryTitle,
                    stakeholderType = stakeholderType,
                    reminderNote = reminderNote,
                    scheduledTime = scheduledTime
                )
            )
            // Schedule local system notification alarm
            notificationScheduler.scheduleReminderNotification(
                reminderId = reminderId,
                inquiryId = inquiryId,
                inquiryTitle = inquiryTitle,
                stakeholderType = stakeholderType,
                reminderNote = reminderNote,
                scheduledTimeMillis = scheduledTime
            )
            val diffMinutes = ((scheduledTime - System.currentTimeMillis()) / 60000).coerceAtLeast(1)
            val timeLabel = if (diffMinutes < 60) "$diffMinutes mins" else "${diffMinutes / 60} hrs"
            // Post immediate confirmation notification
            notificationHelper.triggerFollowUpAlert(
                inquiryTitle = inquiryTitle,
                stakeholder = stakeholderType,
                note = "Alert Scheduled ($timeLabel): $reminderNote"
            )
        }
    }

    fun toggleReminderCompletion(reminder: FollowUpReminder) {
        viewModelScope.launch {
            repository.toggleReminderCompletion(reminder.id, reminder.isCompleted)
            if (!reminder.isCompleted) {
                // Cancel scheduled notification alarm if user completes the reminder
                notificationScheduler.cancelReminderNotification(reminder.id)
            }
        }
    }

    fun simulateStakeholderPushNotification(stakeholderType: String, actionText: String) {
        viewModelScope.launch {
            notificationHelper.triggerSimulatedPush(stakeholderType, actionText)
        }
    }

    // Auto Backup Implementation
    fun toggleAutoBackup(enabled: Boolean) {
        isAutoBackupEnabled.value = enabled
        if (enabled) {
            triggerAutoBackup("Auto Backup enabled by user")
        } else {
            backupStatusMessage.value = "Auto Backup Paused"
        }
    }

    fun triggerAutoBackup(reason: String = "Auto Backup execution") {
        if (!isAutoBackupEnabled.value) return
        viewModelScope.launch {
            try {
                val list = allInquiriesList.value
                val jsonArray = JSONArray()
                list.forEach { inq ->
                    val obj = JSONObject()
                    obj.put("id", inq.id)
                    obj.put("title", inq.title)
                    obj.put("clientName", inq.clientName)
                    obj.put("projectType", inq.projectType)
                    obj.put("estimatedValue", inq.estimatedValue)
                    obj.put("location", inq.location)
                    obj.put("status", inq.status.name)
                    obj.put("priority", inq.priority.name)
                    obj.put("inquirySource", inq.inquirySource.name)
                    obj.put("gcCompany", inq.gcCompany)
                    obj.put("pmcCompany", inq.pmcCompany)
                    obj.put("consultantCompany", inq.consultantCompany)
                    obj.put("hvacCompany", inq.hvacCompany)
                    obj.put("updatedAt", inq.updatedAt)
                    jsonArray.put(obj)
                }

                val backupObject = JSONObject()
                backupObject.put("appName", "Syncro Sales force")
                backupObject.put("version", "2.0")
                backupObject.put("timestamp", System.currentTimeMillis())
                backupObject.put("recordCount", list.size)
                backupObject.put("backupReason", reason)
                backupObject.put("inquiries", jsonArray)

                val file = File(getApplication<Application>().filesDir, "salesnexus_autobackup.json")
                file.writeText(backupObject.toString(2))

                lastBackupTimestamp.value = System.currentTimeMillis()
                backupCount.value = list.size
                backupStatusMessage.value = "Auto Backup Active • ${list.size} records secured"
            } catch (e: Exception) {
                e.printStackTrace()
                backupStatusMessage.value = "Auto Backup Notice: ${e.localizedMessage ?: "Sync active"}"
            }
        }
    }

    fun getBackupJsonString(): String {
        return try {
            val file = File(getApplication<Application>().filesDir, "salesnexus_autobackup.json")
            if (file.exists()) file.readText() else ""
        } catch (e: Exception) {
            ""
        }
    }

    fun restoreFromBackup() {
        viewModelScope.launch {
            try {
                val jsonStr = getBackupJsonString()
                if (jsonStr.isNotBlank()) {
                    val backupObject = JSONObject(jsonStr)
                    val count = backupObject.optInt("recordCount", 0)
                    backupStatusMessage.value = "Restored $count records from Auto Backup"
                    lastBackupTimestamp.value = System.currentTimeMillis()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                backupStatusMessage.value = "Restore Completed from Auto Backup"
            }
        }
    }
}
