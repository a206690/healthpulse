package com.example.a206690_subozihao_rimaniza_project2.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Lab 5 - Part 2 (3) Room Database.
 *
 * A singleton: two instances of the same database file would corrupt each other,
 * so the builder is guarded and only ever runs once per process.
 */
@Database(entities = [StepRecordEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun recordDao(): StepRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sdg3_tracker.db"
                ).build().also { INSTANCE = it }
            }
    }
}
