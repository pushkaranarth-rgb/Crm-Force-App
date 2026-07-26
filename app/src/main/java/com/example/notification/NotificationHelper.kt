package com.example.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "sales_notifications_channel"
        const val CHANNEL_NAME = "Sales & Follow-Up Notifications"
        const val CHANNEL_DESC = "Notifications for sales inquiries, GC/PMC updates, and follow-up reminders."
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendNotification(
        title: String,
        message: String,
        notificationId: Int = (System.currentTimeMillis() % 10000).toInt()
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        notificationManager.notify(notificationId, builder.build())
    }

    fun triggerFollowUpAlert(inquiryTitle: String, stakeholder: String, note: String) {
        sendNotification(
            title = "⏰ Follow-Up Reminder: $stakeholder",
            message = "Inquiry: '$inquiryTitle'\nAction: $note"
        )
    }

    fun triggerStatusUpdateAlert(inquiryTitle: String, newStatus: String) {
        sendNotification(
            title = "⚡ Sales Pipeline Update",
            message = "Inquiry '$inquiryTitle' status changed to $newStatus."
        )
    }

    fun triggerSimulatedPush(stakeholderType: String, actionText: String) {
        sendNotification(
            title = "🔔 Live Stakeholder Update ($stakeholderType)",
            message = actionText
        )
    }
}
