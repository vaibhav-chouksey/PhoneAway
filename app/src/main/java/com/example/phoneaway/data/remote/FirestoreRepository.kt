package com.example.phoneaway.data.remote

import com.example.phoneaway.data.db.PhoneAwaySession
import com.example.phoneaway.data.db.UserGoal
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for reading/writing to Cloud Firestore.
 *
 * Design principles:
 *  - Offline-first: Room DB is always the source of truth. Firestore is secondary.
 *  - Cost-conscious: Use one-time .get() for dashboard loads; listeners only for Focus Rooms.
 *  - Minimal writes: batch-sync unsynced sessions rather than writing on every unlock.
 */
@Singleton
class FirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {

    private val uid: String?
        get() = auth.currentUser?.uid

    // ── Session Sync ───────────────────────────────────────────────────────

    /**
     * Uploads a completed session to Firestore and returns the Firestore document ID.
     * Returns null if the user is not authenticated.
     */
    suspend fun syncSession(session: PhoneAwaySession): String? {
        val userId = uid ?: return null
        val data = session.toFirestoreMap()
        return try {
            val ref = firestore
                .collection("users")
                .document(userId)
                .collection("sessions")
                .add(data)
                .await()
            ref.id
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Updates the user-level aggregate stats in Firestore atomically.
     * Called after every session to keep /users/{uid} totals up to date.
     */
    suspend fun updateUserStats(
        additionalMinutes: Long,
        currentStreak: Int,
        longestStreak: Int,
        lastActiveDate: String,
    ) {
        val userId = uid ?: return
        try {
            firestore.collection("users").document(userId)
                .set(
                    mapOf(
                        "totalFocusMinutes" to com.google.firebase.firestore.FieldValue.increment(additionalMinutes),
                        "currentStreak"     to currentStreak,
                        "longestStreak"     to longestStreak,
                        "lastActiveDate"    to lastActiveDate,
                    ),
                    SetOptions.merge()
                )
                .await()
        } catch (_: Exception) { /* best-effort */ }
    }

    /**
     * Fetches the user profile from Firestore as a raw map.
     * Returns null if not authenticated or document doesn't exist.
     */
    suspend fun fetchUserProfile(): Map<String, Any>? {
        val userId = uid ?: return null
        return try {
            val snapshot = firestore.collection("users").document(userId).get().await()
            if (snapshot.exists()) snapshot.data else null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Syncs active goal to Firestore.
     */
    suspend fun syncGoal(goal: UserGoal) {
        val userId = uid ?: return
        try {
            firestore.collection("users").document(userId)
                .collection("goals")
                .document("active")
                .set(goal.toFirestoreMap(), SetOptions.merge())
                .await()
        } catch (_: Exception) { /* best-effort */ }
    }
}

// ── Extension helpers ──────────────────────────────────────────────────────

fun PhoneAwaySession.toFirestoreMap(): Map<String, Any?> = mapOf(
    "startTime"       to startTime,
    "endTime"         to endTime,
    "durationSeconds" to durationSeconds,
    "category"        to category,
    "note"            to note,
    "syncedAt"        to com.google.firebase.Timestamp.now(),
)

fun UserGoal.toFirestoreMap(): Map<String, Any?> = mapOf(
    "dailyTargetMinutes"   to dailyTargetMinutes,
    "sessionTargetMinutes" to sessionTargetMinutes,
    "warningAfterMinutes"  to warningAfterMinutes,
    "category"             to category,
    "isActive"             to isActive,
    "createdAt"            to createdAt,
)
