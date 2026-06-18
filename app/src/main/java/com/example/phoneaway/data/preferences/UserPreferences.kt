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
        val TODAY_UPTIME_SECONDS = longPreferencesKey("today_uptime_seconds")
        val LAST_UPTIME_RESET_DATE = stringPreferencesKey("last_uptime_reset_date")
        val SHOW_WELCOME_BACK = booleanPreferencesKey("show_welcome_back")
        val LAST_SESSION_ID = longPreferencesKey("last_session_id")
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

    val showWelcomeBack: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SHOW_WELCOME_BACK] ?: false
    }

    val lastSessionId: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[LAST_SESSION_ID] ?: -1L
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

    suspend fun setShowWelcomeBack(show: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[SHOW_WELCOME_BACK] = show
        }
    }

    suspend fun setLastSessionId(id: Long) {
        context.dataStore.edit { prefs ->
            prefs[LAST_SESSION_ID] = id
        }
    }

    val todayUptimeSeconds: Flow<Long> = context.dataStore.data.map { prefs ->
        val todayStr = getTodayDateString()
        val lastResetDate = prefs[LAST_UPTIME_RESET_DATE] ?: ""
        if (lastResetDate == todayStr) {
            prefs[TODAY_UPTIME_SECONDS] ?: 0L
        } else {
            0L
        }
    }

    suspend fun addUptimeSeconds(seconds: Long) {
        context.dataStore.edit { prefs ->
            val todayStr = getTodayDateString()
            val lastResetDate = prefs[LAST_UPTIME_RESET_DATE] ?: ""
            val currentUptime = if (lastResetDate == todayStr) {
                prefs[TODAY_UPTIME_SECONDS] ?: 0L
            } else {
                0L
            }
            prefs[TODAY_UPTIME_SECONDS] = currentUptime + seconds
            prefs[LAST_UPTIME_RESET_DATE] = todayStr
        }
    }

    private fun getTodayDateString(): String {
        val cal = java.util.Calendar.getInstance()
        return "${cal.get(java.util.Calendar.YEAR)}-${cal.get(java.util.Calendar.MONTH)}-${cal.get(java.util.Calendar.DAY_OF_MONTH)}"
    }

    suspend fun setWidgetState(
        awaySeconds: Long,
        uptimeSeconds: Long,
        todayTotal: Long,
        sessionCount: Int,
        goalSeconds: Long,
        todayUptimeSeconds: Long,
        isScreenOff: Boolean,
        screenOffTimestamp: Long,
        uptimeStartTimestamp: Long
    ) {
        context.dataStore.edit { prefs ->
            prefs[com.example.phoneaway.widget.WidgetStateKeys.AWAY_SECONDS]   = awaySeconds
            prefs[com.example.phoneaway.widget.WidgetStateKeys.UPTIME_SECONDS] = uptimeSeconds
            prefs[com.example.phoneaway.widget.WidgetStateKeys.TODAY_TOTAL]    = todayTotal
            prefs[com.example.phoneaway.widget.WidgetStateKeys.SESSION_COUNT]  = sessionCount.toLong()
            prefs[com.example.phoneaway.widget.WidgetStateKeys.GOAL_SECONDS]   = goalSeconds
            prefs[com.example.phoneaway.widget.WidgetStateKeys.TODAY_UPTIME]    = todayUptimeSeconds
            prefs[com.example.phoneaway.widget.WidgetStateKeys.IS_SCREEN_OFF]   = isScreenOff
            prefs[com.example.phoneaway.widget.WidgetStateKeys.SCREEN_OFF_TIMESTAMP] = screenOffTimestamp
            prefs[com.example.phoneaway.widget.WidgetStateKeys.UPTIME_START_TIMESTAMP] = uptimeStartTimestamp
        }
    }
}
