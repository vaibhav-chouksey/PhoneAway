package com.example.phoneaway.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository wrapping Firebase Authentication.
 *
 * Strategy:
 *  1. On first launch, sign in anonymously so the app is fully functional immediately.
 *  2. When the user opts in to save data (cloud backup / social features), prompt
 *     to link the anonymous account to Google or Email/Password.
 *  3. All Firestore data under the anonymous UID is preserved after linking.
 */
@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) {

    /** Emits the current [FirebaseUser] (or null) whenever auth state changes. */
    val currentUserFlow: Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    val isSignedIn: Boolean
        get() = firebaseAuth.currentUser != null

    val isAnonymous: Boolean
        get() = firebaseAuth.currentUser?.isAnonymous == true

    // ── Sign-in methods ────────────────────────────────────────────────────

    /**
     * Signs in anonymously. Creates a fresh uid that can later be linked to
     * a permanent account. Safe to call if already signed in.
     */
    suspend fun signInAnonymously(): Result<FirebaseUser> = runCatching {
        val result = firebaseAuth.signInAnonymously().await()
        result.user!!
    }

    /**
     * Signs in with a Google ID token obtained from the Credential Manager.
     * If the current user is anonymous, the anonymous account is first linked
     * to the Google credential so data is preserved.
     */
    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val currentUser = firebaseAuth.currentUser

        val result = if (currentUser?.isAnonymous == true) {
            // Link anonymous → Google to preserve all local Firestore data
            currentUser.linkWithCredential(credential).await()
        } else {
            firebaseAuth.signInWithCredential(credential).await()
        }
        result.user!!
    }

    /**
     * Creates a new account with email + password (also links if currently anonymous).
     */
    suspend fun createAccountWithEmail(email: String, password: String): Result<FirebaseUser> =
        runCatching {
            val credential = com.google.firebase.auth.EmailAuthProvider
                .getCredential(email, password)
            val currentUser = firebaseAuth.currentUser
            val result = if (currentUser?.isAnonymous == true) {
                currentUser.linkWithCredential(credential).await()
            } else {
                firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            }
            result.user!!
        }

    /**
     * Signs in to an existing email/password account.
     */
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> =
        runCatching {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            result.user!!
        }

    fun signOut() {
        firebaseAuth.signOut()
    }

    // ── Profile bootstrapping ──────────────────────────────────────────────

    /**
     * Creates the /users/{uid} Firestore document if it does not already exist.
     * Should be called once right after first sign-in.
     */
    suspend fun bootstrapUserProfile(user: FirebaseUser): Result<Unit> = runCatching {
        val ref = firestore.collection("users").document(user.uid)
        val snapshot = ref.get().await()
        if (!snapshot.exists()) {
            val profile = mapOf(
                "uid"               to user.uid,
                "displayName"       to (user.displayName ?: "PhoneAway User"),
                "email"             to (user.email ?: ""),
                "avatarUrl"         to (user.photoUrl?.toString() ?: ""),
                "isAnonymous"       to user.isAnonymous,
                "currentStreak"     to 0,
                "longestStreak"     to 0,
                "totalFocusMinutes" to 0L,
                "lastActiveDate"    to "",
                "memberSince"       to com.google.firebase.Timestamp.now(),
            )
            ref.set(profile).await()
        }
    }
}
