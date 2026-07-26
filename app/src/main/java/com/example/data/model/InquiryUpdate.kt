package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UpdateType(val displayName: String, val iconName: String) {
    MEETING("Client/PMC Meeting", "Groups"),
    SITE_VISIT("Site Inspection", "Engineering"),
    CALL("Phone Call", "Phone"),
    QUOTATION("Quotation/Proposal", "Description"),
    STATUS_CHANGE("Status Updated", "PublishedWithChanges"),
    NOTE("General Note", "Note")
}

@Entity(tableName = "inquiry_updates")
data class InquiryUpdate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inquiryId: Long,
    val updateType: UpdateType,
    val title: String,
    val details: String,
    val loggedBy: String = "Sales Manager",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
