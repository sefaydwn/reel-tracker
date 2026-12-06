package com.reeltracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FollowedAccount::class, ReelItem::class],
    version = 1,
    exportSchema = false
)
abstract class ReelTrackerDatabase : RoomDatabase() {
    abstract fun dao(): ReelTrackerDao

    companion object {
        @Volatile private var INSTANCE: ReelTrackerDatabase? = null

        fun get(context: Context): ReelTrackerDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ReelTrackerDatabase::class.java,
                    "reeltracker.db"
                ).build().also { INSTANCE = it }
            }
    }
}
