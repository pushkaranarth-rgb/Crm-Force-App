package com.example.data.repository

import com.example.data.db.InquiryDao
import com.example.data.db.ReminderDao
import com.example.data.db.UpdateDao
import com.example.data.db.UserDao
import com.example.data.model.FollowUpReminder
import com.example.data.model.Inquiry
import com.example.data.model.InquiryStatus
import com.example.data.model.InquiryUpdate
import com.example.data.model.StakeholderCategory
import com.example.data.model.StakeholderDirectoryItem
import com.example.data.model.UpdateType
import com.example.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SalesRepository(
    private val inquiryDao: InquiryDao,
    private val updateDao: UpdateDao,
    private val reminderDao: ReminderDao,
    private val userDao: UserDao
) {
    val allInquiries: Flow<List<Inquiry>> = inquiryDao.getAllInquiries()
    val totalPipelineValue: Flow<Double?> = inquiryDao.getTotalPipelineValue()
    val allReminders: Flow<List<FollowUpReminder>> = reminderDao.getAllReminders()
    val recentUpdates: Flow<List<InquiryUpdate>> = updateDao.getRecentUpdates()
    val allUpdates: Flow<List<InquiryUpdate>> = updateDao.getAllUpdates()
    val unreadUpdateCount: Flow<Int> = updateDao.getUnreadUpdateCount()

    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    val currentUser: Flow<User?> = userDao.getCurrentUser()

    suspend fun setCurrentUser(userId: Long) {
        userDao.clearCurrentUser()
        userDao.setCurrentUser(userId)
    }

    suspend fun insertUser(user: User): Long {
        return userDao.insertUser(user)
    }

    suspend fun markUpdateAsRead(id: Long) {
        updateDao.markAsRead(id)
    }

    suspend fun markAllUpdatesAsRead() {
        updateDao.markAllAsRead()
    }

    fun getInquiryById(id: Long): Flow<Inquiry?> = inquiryDao.getInquiryById(id)

    fun getInquiriesByStatus(status: InquiryStatus): Flow<List<Inquiry>> =
        inquiryDao.getInquiriesByStatus(status)

    fun searchInquiries(query: String): Flow<List<Inquiry>> =
        if (query.isBlank()) inquiryDao.getAllInquiries() else inquiryDao.searchInquiries(query)

    fun getUpdatesForInquiry(inquiryId: Long): Flow<List<InquiryUpdate>> =
        updateDao.getUpdatesForInquiry(inquiryId)

    fun getRemindersForInquiry(inquiryId: Long): Flow<List<FollowUpReminder>> =
        reminderDao.getRemindersForInquiry(inquiryId)

    suspend fun insertInquiry(inquiry: Inquiry): Long {
        val newId = inquiryDao.insertInquiry(inquiry)
        // Log initial activity update
        updateDao.insertUpdate(
            InquiryUpdate(
                inquiryId = newId,
                updateType = UpdateType.NOTE,
                title = "Inquiry Logged",
                details = "New sales inquiry '${inquiry.title}' registered with est. value ${inquiry.estimatedValue}."
            )
        )
        return newId
    }

    suspend fun updateInquiry(inquiry: Inquiry) {
        inquiryDao.updateInquiry(inquiry)
    }

    suspend fun updateInquiryStatus(inquiryId: Long, newStatus: InquiryStatus, notes: String = "") {
        inquiryDao.updateInquiryStatus(inquiryId, newStatus)
        updateDao.insertUpdate(
            InquiryUpdate(
                inquiryId = inquiryId,
                updateType = UpdateType.STATUS_CHANGE,
                title = "Status Changed to ${newStatus.displayName}",
                details = if (notes.isNotBlank()) notes else "Sales pipeline stage updated to ${newStatus.displayName}."
            )
        )
    }

    suspend fun addInquiryUpdate(update: InquiryUpdate): Long {
        return updateDao.insertUpdate(update)
    }

    suspend fun addFollowUpReminder(reminder: FollowUpReminder): Long {
        return reminderDao.insertReminder(reminder)
    }

    suspend fun toggleReminderCompletion(reminderId: Long, currentCompleted: Boolean) {
        reminderDao.setReminderCompleted(reminderId, !currentCompleted)
    }

    suspend fun deleteInquiry(inquiry: Inquiry) {
        inquiryDao.deleteInquiry(inquiry)
    }

    // Consolidated Directory of all Stakeholders (GC, Consultants, Contractors, PMC)
    val stakeholderDirectory: Flow<List<StakeholderDirectoryItem>> = allInquiries.map { list ->
        val items = mutableListOf<StakeholderDirectoryItem>()

        // Group by GC
        list.filter { it.gcCompany.isNotBlank() }
            .groupBy { it.gcCompany }
            .forEach { (company, inquiries) ->
                val first = inquiries.first()
                items.add(
                    StakeholderDirectoryItem(
                        category = StakeholderCategory.GC,
                        companyName = company,
                        contactPerson = first.gcContact.ifBlank { "Primary Contact" },
                        phone = first.gcPhone,
                        email = first.gcEmail,
                        relatedInquiriesCount = inquiries.size,
                        lastInquiryTitle = first.title
                    )
                )
            }

        // Group by HVAC Contractors
        list.filter { it.hvacCompany.isNotBlank() }
            .groupBy { it.hvacCompany }
            .forEach { (company, inquiries) ->
                val first = inquiries.first()
                items.add(
                    StakeholderDirectoryItem(
                        category = StakeholderCategory.HVAC,
                        companyName = company,
                        contactPerson = first.hvacContact.ifBlank { "HVAC Lead" },
                        phone = first.hvacPhone,
                        email = first.hvacEmail,
                        relatedInquiriesCount = inquiries.size,
                        lastInquiryTitle = first.title
                    )
                )
            }

        // Group by Individual Referrers
        list.filter { it.referrerName.isNotBlank() }
            .groupBy { it.referrerName }
            .forEach { (referrer, inquiries) ->
                val first = inquiries.first()
                items.add(
                    StakeholderDirectoryItem(
                        category = StakeholderCategory.INDIVIDUAL,
                        companyName = referrer,
                        contactPerson = "Inquiry Referrer",
                        phone = first.referrerPhone,
                        email = first.referrerEmail,
                        relatedInquiriesCount = inquiries.size,
                        lastInquiryTitle = first.title
                    )
                )
            }

        // Group by Consultants
        list.filter { it.consultantCompany.isNotBlank() }
            .groupBy { it.consultantCompany }
            .forEach { (company, inquiries) ->
                val first = inquiries.first()
                items.add(
                    StakeholderDirectoryItem(
                        category = StakeholderCategory.CONSULTANT,
                        companyName = company,
                        contactPerson = first.consultantContact.ifBlank { "Lead Consultant" },
                        phone = first.consultantPhone,
                        email = first.consultantEmail,
                        relatedInquiriesCount = inquiries.size,
                        lastInquiryTitle = first.title
                    )
                )
            }

        // Group by Contractors
        list.filter { it.subContractorCompany.isNotBlank() }
            .groupBy { it.subContractorCompany }
            .forEach { (company, inquiries) ->
                val first = inquiries.first()
                items.add(
                    StakeholderDirectoryItem(
                        category = StakeholderCategory.CONTRACTOR,
                        companyName = company,
                        contactPerson = first.subContractorContact.ifBlank { "Site Supervisor" },
                        phone = first.subContractorPhone,
                        email = first.subContractorEmail,
                        relatedInquiriesCount = inquiries.size,
                        lastInquiryTitle = first.title
                    )
                )
            }

        // Group by PMC
        list.filter { it.pmcCompany.isNotBlank() }
            .groupBy { it.pmcCompany }
            .forEach { (company, inquiries) ->
                val first = inquiries.first()
                items.add(
                    StakeholderDirectoryItem(
                        category = StakeholderCategory.PMC,
                        companyName = company,
                        contactPerson = first.pmcContact.ifBlank { "PMC Manager" },
                        phone = first.pmcPhone,
                        email = first.pmcEmail,
                        relatedInquiriesCount = inquiries.size,
                        lastInquiryTitle = first.title
                    )
                )
            }

        items
    }
}
