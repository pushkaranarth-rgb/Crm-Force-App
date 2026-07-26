package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.FollowUpReminder
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query("SELECT * FROM follow_up_reminders ORDER BY isCompleted ASC, scheduledTime ASC")
    fun getAllReminders(): Flow<List<FollowUpReminder>>

    @Query("SELECT * FROM follow_up_reminders WHERE inquiryId = :inquiryId ORDER BY isCompleted ASC, scheduledTime ASC")
    fun getRemindersForInquiry(inquiryId: Long): Flow<List<FollowUpReminder>>

    @Query("SELECT * FROM follow_up_reminders WHERE isCompleted = 0 AND scheduledTime <= :currentTime")
    suspend fun getDueReminders(currentTime: Long): List<FollowUpReminder>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: FollowUpReminder): Long

    @Update
    suspend fun updateReminder(reminder: FollowUpReminder)

    @Delete
    suspend fun deleteReminder(reminder: FollowUpReminder)

    @Query("UPDATE follow_up_reminders SET isCompleted = :completed WHERE id = :id")
    suspend fun setReminderCompleted(id: Long, completed: Boolean)
}
