package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Inquiry
import com.example.data.model.InquiryStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface InquiryDao {
    @Query("SELECT * FROM inquiries ORDER BY updatedAt DESC")
    fun getAllInquiries(): Flow<List<Inquiry>>

    @Query("SELECT * FROM inquiries WHERE id = :id")
    fun getInquiryById(id: Long): Flow<Inquiry?>

    @Query("SELECT * FROM inquiries WHERE status = :status ORDER BY updatedAt DESC")
    fun getInquiriesByStatus(status: InquiryStatus): Flow<List<Inquiry>>

    @Query("""
        SELECT * FROM inquiries 
        WHERE title LIKE '%' || :query || '%' 
           OR clientName LIKE '%' || :query || '%' 
           OR gcCompany LIKE '%' || :query || '%' 
           OR gcContact LIKE '%' || :query || '%'
           OR hvacCompany LIKE '%' || :query || '%'
           OR hvacContact LIKE '%' || :query || '%'
           OR referrerName LIKE '%' || :query || '%'
           OR consultantCompany LIKE '%' || :query || '%' 
           OR consultantContact LIKE '%' || :query || '%'
           OR subContractorCompany LIKE '%' || :query || '%' 
           OR subContractorContact LIKE '%' || :query || '%'
           OR pmcCompany LIKE '%' || :query || '%'
           OR pmcContact LIKE '%' || :query || '%'
           OR location LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC
    """)
    fun searchInquiries(query: String): Flow<List<Inquiry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInquiry(inquiry: Inquiry): Long

    @Update
    suspend fun updateInquiry(inquiry: Inquiry)

    @Delete
    suspend fun deleteInquiry(inquiry: Inquiry)

    @Query("UPDATE inquiries SET status = :newStatus, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateInquiryStatus(id: Long, newStatus: InquiryStatus, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM inquiries")
    fun getInquiriesCount(): Flow<Int>

    @Query("SELECT SUM(estimatedValue) FROM inquiries WHERE status != 'LOST'")
    fun getTotalPipelineValue(): Flow<Double?>
}
