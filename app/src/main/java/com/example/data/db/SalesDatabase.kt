package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.FollowUpReminder
import com.example.data.model.Inquiry
import com.example.data.model.InquiryPriority
import com.example.data.model.InquiryStatus
import com.example.data.model.InquiryUpdate
import com.example.data.model.UpdateType
import com.example.data.model.User
import kotlinx.coroutines.CoroutineScope

@Database(
    entities = [Inquiry::class, InquiryUpdate::class, FollowUpReminder::class, User::class],
    version = 7,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SalesDatabase : RoomDatabase() {

    abstract fun inquiryDao(): InquiryDao
    abstract fun updateDao(): UpdateDao
    abstract fun reminderDao(): ReminderDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: SalesDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): SalesDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SalesDatabase::class.java,
                    "sales_pro_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(SalesDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SalesDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
        }

        suspend fun populateInitialData(
            inquiryDao: InquiryDao,
            updateDao: UpdateDao,
            reminderDao: ReminderDao
        ) {
            // No initial inquiries populated - starts clean with new inquiry option
        }
    }
}
