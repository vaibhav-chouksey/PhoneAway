package com.example.phoneaway.ui.screens.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.theme.FreshMint
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.MistBlue
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.ui.components.AppPanel
import com.example.phoneaway.ui.components.SectionTitle
import com.example.phoneaway.ui.components.formatDuration
import com.example.phoneaway.ui.home.HomeUiState

@Composable
fun InsightsTab(
    uiState: HomeUiState,
    modifier: Modifier = Modifier
) {
    val goalMinutes = uiState.activeGoal?.dailyTargetMinutes ?: 120
    // Bug fix: calculate from actual 7-day window, not just the last 7 sessions
    val sevenDaysAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
    val weeklyEstimate = uiState.recentSessions
        .filter { it.startTime >= sevenDaysAgo }
        .sumOf { it.durationSeconds ?: 0L }
    val goalComplete = uiState.todayTotalSeconds >= goalMinutes * 60L

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionTitle(title = "Insights", detail = "Progress and motivation")
        }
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
