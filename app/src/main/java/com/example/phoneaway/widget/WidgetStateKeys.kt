package com.example.phoneaway.widget

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey

object WidgetStateKeys {
    val AWAY_SECONDS    = longPreferencesKey("widget_away_seconds")
    val UPTIME_SECONDS  = longPreferencesKey("widget_uptime_seconds")
    val TODAY_TOTAL     = longPreferencesKey("widget_today_total")
    val SESSION_COUNT   = longPreferencesKey("widget_session_count")
    val GOAL_SECONDS    = longPreferencesKey("widget_goal_seconds")
    val TODAY_UPTIME    = longPreferencesKey("widget_today_uptime")
    val IS_SCREEN_OFF   = booleanPreferencesKey("widget_is_screen_off")
    val SCREEN_OFF_TIMESTAMP = longPreferencesKey("widget_screen_off_timestamp")
    val UPTIME_START_TIMESTAMP = longPreferencesKey("widget_uptime_start_timestamp")
}
