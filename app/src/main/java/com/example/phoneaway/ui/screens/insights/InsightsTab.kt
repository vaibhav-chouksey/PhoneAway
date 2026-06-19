package com.example.phoneaway.ui.screens.insights

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.phoneaway.theme.CloudWhite
import com.example.phoneaway.theme.FreshMint
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.MistBlue
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.theme.SoftBlue
import com.example.phoneaway.theme.Coral
import com.example.phoneaway.ui.components.AppPanel
import com.example.phoneaway.ui.components.SectionTitle
import com.example.phoneaway.ui.components.formatDuration
import com.example.phoneaway.ui.home.HomeUiState
import com.example.phoneaway.ui.home.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun InsightsTab(
    uiState: HomeUiState,
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Re-check permission when app resumes from settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkUsagePermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val goalMinutes = uiState.activeGoal?.dailyTargetMinutes ?: 120
    val sevenDaysAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
    val weeklyEstimate = uiState.recentSessions
        .filter { it.startTime >= sevenDaysAgo }
        .sumOf { it.durationSeconds ?: 0L }
    val goalComplete = uiState.todayTotalSeconds >= goalMinutes * 60L

    var activeTab by remember { mutableStateOf(0) } // 0 = Focus, 1 = Usage

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionTitle(title = "Insights", detail = "Progress and motivation")
        }

        // Tab Selection Control
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MistBlue)
                    .padding(4.dp)
            ) {
                val focusBg = if (activeTab == 0) OceanBlue else Color.Transparent
                val focusTextColor = if (activeTab == 0) Color.White else Ink
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(focusBg)
                        .clickable { activeTab = 0 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Focus Stats", color = focusTextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                val usageBg = if (activeTab == 1) OceanBlue else Color.Transparent
                val usageTextColor = if (activeTab == 1) Color.White else Ink
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(usageBg)
                        .clickable { activeTab = 1 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Phone Usage", color = usageTextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        if (activeTab == 0) {
            // ── Focus Stats Tab ───────────────────────────────────────────────────
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    InsightCard("This week", formatDuration(weeklyEstimate), Icons.Default.Timeline, Modifier.weight(1f))
                    InsightCard("Goal today", if (goalComplete) "Done" else "In progress", Icons.Default.CheckCircle, Modifier.weight(1f))
                }
            }
            item {
                AppPanel {
                    Text("Achievements", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    AchievementRow("First lock session", uiState.recentSessions.isNotEmpty())
                    AchievementRow("30 minute focus", uiState.todayLongestSeconds >= 30 * 60)
                    AchievementRow("Daily target", goalComplete)
                }
            }
        } else {
            // ── Phone Usage Tab ───────────────────────────────────────────────────
            if (!uiState.hasUsagePermission) {
                item {
                    AppPanel {
                        Text("App Usage Tracking", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "To track which apps you spend time on and show analytics, PhoneAway requires Usage Access permission. Tap below to enable it in system settings.",
                            color = InkSoft,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OceanBlue, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Grant Permission", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Top Apps Used
                item {
                    AppPanel {
                        Text("Top Apps Used", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))

                        if (uiState.appUsageAggregates.isEmpty()) {
                            Text(
                                text = "No app usage recorded yet. Active app details are gathered and logged when the phone screen is locked.",
                                color = InkMuted,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        } else {
                            val maxDuration = remember(uiState.appUsageAggregates) {
                                uiState.appUsageAggregates.maxOfOrNull { it.durationSeconds } ?: 1L
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.appUsageAggregates.take(8).forEach { app ->
                                    val percentage = (app.durationSeconds.toFloat() / maxDuration.toFloat()).coerceIn(0f, 1f)
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(app.appName, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            Text(formatDuration(app.durationSeconds), color = InkMuted, fontSize = 12.sp)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(SoftBlue)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(fraction = percentage)
                                                    .fillMaxHeight()
                                                    .background(Coral)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Recent Usage Sessions
                item {
                    Text("Usage Sessions History", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                if (uiState.useSessions.isEmpty()) {
                    item {
                        Text("No phone usage sessions logged yet.", color = InkMuted, fontSize = 13.sp)
                    }
                } else {
                    items(uiState.useSessions.take(15)) { session ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CloudWhite)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Active Uptime",
                                    color = Ink,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatSessionTime(session.startTime),
                                    color = InkMuted,
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = formatDuration(session.durationSeconds ?: 0L),
                                color = Coral,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    AppPanel(modifier = modifier) {
        Icon(icon, contentDescription = null, tint = OceanBlue, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(12.dp))
        Text(value, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Black)
        Text(title, color = InkMuted, fontSize = 13.sp)
    }
}

@Composable
private fun AchievementRow(title: String, complete: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (complete) FreshMint else MistBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
        }
        Text(title, color = if (complete) Ink else InkMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatSessionTime(millis: Long): String {
    val sdf = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
}
