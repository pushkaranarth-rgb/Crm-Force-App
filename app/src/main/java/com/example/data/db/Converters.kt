package com.example.data.db

import androidx.room.TypeConverter
import com.example.data.model.InquiryPriority
import com.example.data.model.InquirySource
import com.example.data.model.InquiryStatus
import com.example.data.model.UpdateType

class Converters {
    @TypeConverter
    fun fromInquirySource(source: InquirySource): String = source.name

    @TypeConverter
    fun toInquirySource(value: String): InquirySource = try {
        InquirySource.valueOf(value)
    } catch (e: Exception) {
        InquirySource.DIRECT_CLIENT
    }
    @TypeConverter
    fun fromInquiryStatus(status: InquiryStatus): String = status.name

    @TypeConverter
    fun toInquiryStatus(value: String): InquiryStatus = try {
        InquiryStatus.valueOf(value)
    } catch (e: Exception) {
        InquiryStatus.NEW
    }

    @TypeConverter
    fun fromInquiryPriority(priority: InquiryPriority): String = priority.name

    @TypeConverter
    fun toInquiryPriority(value: String): InquiryPriority = try {
        InquiryPriority.valueOf(value)
    } catch (e: Exception) {
        InquiryPriority.MEDIUM
    }

    @TypeConverter
    fun fromUpdateType(type: UpdateType): String = type.name

    @TypeConverter
    fun toUpdateType(value: String): UpdateType = try {
        UpdateType.valueOf(value)
    } catch (e: Exception) {
        UpdateType.NOTE
    }
}
