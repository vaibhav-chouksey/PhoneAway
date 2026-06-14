package com.example.phoneaway.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "phone_away_prefs")

@Singleton
class UserPreferences @Inject constructor(private val context: Context) {

    companion object {
        val IS_TRACKING_ENABLED = booleanPreferencesKey("is_tracking_enabled")
        val LAST_SESSION_DURATION = longPreferencesKey("last_session_duration")
        val SELECTED_CATEGORY = stringPreferencesKey("selected_category")
        val CURRENT_STREAK = longPreferencesKey("current_streak")
        val LAST_GOAL_MET_DATE = stringPreferencesKey("last_goal_met_date")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
    }

    val isTrackingEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[IS_TRACKING_ENABLED] ?: false
    }

    val lastSessionDuration: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[LAST_SESSION_DURATION] ?: 0L
    }

    val selectedCategory: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[SELECTED_CATEGORY] ?: "General"
    }

    val currentStreak: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[CURRENT_STREAK] ?: 0L
    }

    val lastGoalMetDate: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[LAST_GOAL_MET_DATE] ?: ""
    }

    val hasSeenOnboarding: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[HAS_SEEN_ONBOARDING] ?: false
    }

    suspend fun setTrackingEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[IS_TRACKING_ENABLED] = enabled
        }
    }

    suspend fun setLastSessionDuration(duration: Long) {
        context.dataStore.edit { prefs ->
            prefs[LAST_SESSION_DURATION] = duration
        }
    }

    suspend fun setSelectedCategory(category: String) {
        context.dataStore.edit { prefs ->
            prefs[SELECTED_CATEGORY] = category
        }
    }

    suspend fun setCurrentStreak(streak: Long) {
        context.dataStore.edit { prefs ->
            prefs[CURRENT_STREAK] = streak
        }
    }

    suspend fun setLastGoalMetDate(date: String) {
        context.dataStore.edit { prefs ->
            prefs[LAST_GOAL_MET_DATE] = date
        }
    }

    suspend fun setHasSeenOnboarding(seen: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[HAS_SEEN_ONBOARDING] = seen
        }
    }
}
