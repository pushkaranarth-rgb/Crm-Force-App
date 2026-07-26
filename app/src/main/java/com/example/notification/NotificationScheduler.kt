package com.example.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

class NotificationScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleReminderNotification(
        reminderId: Long,
        inquiryId: Long,
        inquiryTitle: String,
        stakeholderType: String,
        reminderNote: String,
        scheduledTimeMillis: Long
    ) {
        val intent = Intent(context, ReminderNotificationReceiver::class.java).apply {
            action = "com.example.ACTION_FOLLOW_UP_REMINDER"
            putExtra("reminder_id", reminderId)
            putExtra("inquiry_id", inquiryId)
            putExtra("inquiry_title", inquiryTitle)
            putExtra("stakeholder_type", stakeholderType)
            putExtra("reminder_note", reminderNote)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    scheduledTimeMillis,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    scheduledTimeMillis,
                    pendingIntent
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                scheduledTimeMillis,
                pendingIntent
            )
        }
    }

    fun cancelReminderNotification(reminderId: Long) {
        val intent = Intent(context, ReminderNotificationReceiver::class.java).apply {
            action = "com.example.ACTION_FOLLOW_UP_REMINDER"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
