package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "follow_up_reminders")
data class FollowUpReminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inquiryId: Long,
    val inquiryTitle: String,
    val stakeholderType: String, // e.g. "GC", "PMC", "Consultant", "Contractor", "Client"
    val reminderNote: String,
    val scheduledTime: Long,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
