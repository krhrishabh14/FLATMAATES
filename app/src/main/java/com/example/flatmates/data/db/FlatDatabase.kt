package com.example.flatmates.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.flatmates.data.dao.FlatDao
import com.example.flatmates.data.entity.*

@Database(
    entities = [
        FlatEntity::class,
        MemberEntity::class,
        ExpenseEntity::class,
        ShoppingItemEntity::class,
        ChatMessageEntity::class,
        MealOptionEntity::class,
        ChoreEntity::class,
        BillReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FlatDatabase : RoomDatabase() {
    abstract fun flatDao(): FlatDao

    companion object {
        @Volatile
        private var INSTANCE: FlatDatabase? = null

        fun getDatabase(context: Context): FlatDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FlatDatabase::class.java,
                    "flatmaates_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
