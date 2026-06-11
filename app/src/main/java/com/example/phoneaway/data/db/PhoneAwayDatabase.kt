package com.example.phoneaway.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PhoneAwaySession::class, UserGoal::class],
    version = 1,
    exportSchema = false
)
abstract class PhoneAwayDatabase : RoomDatabase() {
    abstract fun phoneAwayDao(): PhoneAwayDao
}
