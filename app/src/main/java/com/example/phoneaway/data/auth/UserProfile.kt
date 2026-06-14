package com.example.phoneaway.data.auth

import androidx.compose.ui.graphics.Color

/**
 * Domain model for the authenticated user.
 * Stored in Firestore under /users/{uid} and cached locally.
 */
data class UserProfile(
    val uid: String           = "",
    val displayName: String   = "PhoneAway User",
    val email: String?        = null,
    val avatarUrl: String?    = null,
    val isAnonymous: Boolean  = true,
    val currentStreak: Int    = 0,
    val longestStreak: Int    = 0,
    val totalFocusMinutes: Long = 0L,
    val lastActiveDate: String  = "",  // ISO date YYYY-MM-DD
    val memberSince: Long       = 0L,  // epoch millis
)
