package com.example.phoneaway.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "phone_away_sessions")
data class PhoneAwaySession(
    @PrimaryKey(autoGenerate = true) val id: Long     = 0,
    val startTime: Long,
    val endTime: Long?         = null,
    val durationSeconds: Long? = null,
    val category: String       = "General",
    /** Optional user note attached to the session. */
    val note: String?          = null,
    /** Whether this session has been uploaded to Firestore. */
    val synced: Boolean        = false,
    /** The Firestore document ID after upload (null until synced). */
    val remoteId: String?      = null,
)
