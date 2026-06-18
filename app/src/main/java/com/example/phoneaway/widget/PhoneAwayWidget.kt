package com.example.phoneaway.widget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.phoneaway.MainActivity
import com.example.phoneaway.R
import com.example.phoneaway.data.preferences.dataStore
import kotlinx.coroutines.flow.first

class PhoneAwayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = try {
            context.dataStore.data.first()
        } catch (_: Exception) {
            null
        }
        provideContent {
            WidgetContent(prefs)
        }
    }

    companion object {
        suspend fun updateAll(context: Context) {
            val manager = GlanceAppWidgetManager(context)
            val ids = manager.getGlanceIds(PhoneAwayWidget::class.java)
            ids.forEach { id ->
                PhoneAwayWidget().update(context, id)
            }
        }
    }
}

@Composable
private fun WidgetContent(prefs: Preferences?) {
    val context = LocalContext.current
    val awaySeconds    = prefs?.get(WidgetStateKeys.AWAY_SECONDS)    ?: 0L
    val uptimeSeconds  = prefs?.get(WidgetStateKeys.UPTIME_SECONDS)  ?: 0L
    val todayTotal     = prefs?.get(WidgetStateKeys.TODAY_TOTAL)     ?: 0L
    val sessionCount   = prefs?.get(WidgetStateKeys.SESSION_COUNT)   ?: 0L
    val goalSeconds    = prefs?.get(WidgetStateKeys.GOAL_SECONDS)    ?: 0L
    val todayUptime    = prefs?.get(WidgetStateKeys.TODAY_UPTIME)    ?: 0L
    val isScreenOff    = prefs?.get(WidgetStateKeys.IS_SCREEN_OFF)    ?: false
    val screenOffTime  = prefs?.get(WidgetStateKeys.SCREEN_OFF_TIMESTAMP) ?: 0L
    val uptimeStartTime = prefs?.get(WidgetStateKeys.UPTIME_START_TIMESTAMP) ?: 0L
    val goalProgress   = if (goalSeconds > 0) ((todayTotal * 100f) / goalSeconds).toInt().coerceIn(0, 100) else 0

    GlanceTheme {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(Color(0xFFFFFFFF)))
                .cornerRadius(16.dp)
                .padding(16.dp)
                .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
        ) {
            Column(modifier = GlanceModifier.fillMaxSize()) {
                // Header
                Text("PhoneAway", style = TextStyle(color = ColorProvider(Color(0xFF14213D)),
                    fontSize = 13.sp, fontWeight = FontWeight.Bold))

                Spacer(GlanceModifier.defaultWeight())

                // Dual Timer Row
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    // Away
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text("📴 AWAY", style = TextStyle(color = ColorProvider(Color(0xFF42526E)), fontSize = 11.sp))
                        if (isScreenOff && screenOffTime > 0L) {
                            val elapsedMillis = System.currentTimeMillis() - screenOffTime
                            val chronoBase = android.os.SystemClock.elapsedRealtime() - elapsedMillis
                            val rv = RemoteViews(context.packageName, R.layout.widget_chronometer).apply {
                                setChronometer(R.id.widget_chrono, chronoBase, null, true)
                            }
                            AndroidRemoteViews(rv)
                        } else {
                            Text(formatSeconds(awaySeconds), style = TextStyle(
                                color = ColorProvider(Color(0xFF2563EB)), fontSize = 28.sp, fontWeight = FontWeight.Bold))
                        }
                    }
                    // Uptime
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text("📱 UPTIME", style = TextStyle(color = ColorProvider(Color(0xFF42526E)), fontSize = 11.sp))
                        if (!isScreenOff && uptimeStartTime > 0L) {
                            val elapsedMillis = System.currentTimeMillis() - uptimeStartTime
                            val chronoBase = android.os.SystemClock.elapsedRealtime() - elapsedMillis
                            val rv = RemoteViews(context.packageName, R.layout.widget_chronometer_coral).apply {
                                setChronometer(R.id.widget_chrono, chronoBase, null, true)
                            }
                            AndroidRemoteViews(rv)
                        } else {
                            Text(formatSeconds(uptimeSeconds), style = TextStyle(
                                color = ColorProvider(Color(0xFFFF7A68)), fontSize = 28.sp, fontWeight = FontWeight.Bold))
                        }
                    }
                }

                Spacer(GlanceModifier.defaultWeight())

                // Stats Row
                Row(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📴 ${formatDurShort(todayTotal)}  ·  📱 ${formatDurShort(todayUptime)}  ·  $goalProgress% 🎯",
                        style = TextStyle(color = ColorProvider(Color(0xFF42526E)), fontSize = 11.sp))
                }

                Spacer(GlanceModifier.height(8.dp))

                // Progress bar (simulated with a segmented 10-indicator row for clean grid scaling)
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(6.dp)
                ) {
                    for (i in 0 until 10) {
                        if (i > 0) {
                            Spacer(modifier = GlanceModifier.width(4.dp))
                        }
                        val segmentThreshold = (i + 1) * 10
                        val isActive = goalProgress >= segmentThreshold
                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .width(0.dp)
                                .fillMaxHeight()
                                .background(ColorProvider(Color(if (isActive) 0xFF2563EB else 0xFFE0ECF8)))
                                .cornerRadius(3.dp)
                        ) {}
                    }
                }
            }
        }
    }
}

private fun formatSeconds(s: Long): String {
    val h = s / 3600; val m = (s % 3600) / 60; val sec = s % 60
    return if (h > 0) "%02d:%02d:%02d".format(h, m, sec) else "%02d:%02d".format(m, sec)
}
private fun formatDurShort(s: Long): String {
    val h = s / 3600; val m = (s % 3600) / 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}
