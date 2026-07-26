package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.InquiryUpdate
import kotlinx.coroutines.flow.Flow

@Dao
interface UpdateDao {
    @Query("SELECT * FROM inquiry_updates WHERE inquiryId = :inquiryId ORDER BY timestamp DESC")
    fun getUpdatesForInquiry(inquiryId: Long): Flow<List<InquiryUpdate>>

    @Query("SELECT * FROM inquiry_updates ORDER BY timestamp DESC LIMIT 50")
    fun getRecentUpdates(): Flow<List<InquiryUpdate>>

    @Query("SELECT * FROM inquiry_updates ORDER BY timestamp DESC")
    fun getAllUpdates(): Flow<List<InquiryUpdate>>

    @Query("SELECT COUNT(*) FROM inquiry_updates WHERE isRead = 0")
    fun getUnreadUpdateCount(): Flow<Int>

    @Query("UPDATE inquiry_updates SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE inquiry_updates SET isRead = 1")
    suspend fun markAllAsRead()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpdate(update: InquiryUpdate): Long
}
