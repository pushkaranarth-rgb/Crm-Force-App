package com.example.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val inquiryTitle = intent.getStringExtra("inquiry_title") ?: "Sales Inquiry"
        val stakeholder = intent.getStringExtra("stakeholder_type") ?: "Client"
        val note = intent.getStringExtra("reminder_note") ?: "Upcoming follow-up task due"

        val notificationHelper = NotificationHelper(context)
        notificationHelper.triggerFollowUpAlert(
            inquiryTitle = inquiryTitle,
            stakeholder = stakeholder,
            note = note
        )
    }
}
