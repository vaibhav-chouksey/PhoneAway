package com.example.phoneaway.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_goals")
data class UserGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dailyTargetMinutes: Int = 120,
    val sessionTargetMinutes: Int = 30,
    val warningAfterMinutes: Int = 15,
    val category: String = "GENERAL",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
