package com.example.phoneaway.ui.screens.goals

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.HappyYellowSoft
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.ui.components.AppPanel
import com.example.phoneaway.ui.components.GoalMetric
import com.example.phoneaway.ui.components.GoalProgressBar
import com.example.phoneaway.ui.components.SectionTitle
import com.example.phoneaway.ui.components.formatDuration
import com.example.phoneaway.ui.home.HomeUiState

@Composable
fun GoalsTab(
    uiState: HomeUiState,
    onSetGoal: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GoalCommandCenter(uiState = uiState, onSetGoal = onSetGoal)
        }
        item {
            SectionTitle(title = "Goal system", detail = "Daily, session, and phone-use targets")
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GoalMetric("Daily", "${uiState.activeGoal?.dailyTargetMinutes ?: 120}m", Modifier.weight(1f))
                GoalMetric("Session", "${uiState.activeGoal?.sessionTargetMinutes ?: 30}m", Modifier.weight(1f))
                GoalMetric("Warning", "${uiState.activeGoal?.warningAfterMinutes ?: 15}m", Modifier.weight(1f))
            }
        }
        item {
            AppPanel {
                val categoryName = uiState.activeGoal?.category?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "General"
                Text(
                    text = "Daily Progress (${categoryName} Sessions)",
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                GoalProgressBar(
                    todayTotalSeconds = uiState.todayTotalSeconds,
                    goalTotalMinutes = uiState.activeGoal?.dailyTargetMinutes ?: 120
                )
            }
        }
    }
}

@Composable
private fun GoalCommandCenter(uiState: HomeUiState, onSetGoal: () -> Unit) {
    AppPanel(background = HappyYellowSoft) {
        Text("Goal command center", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Set daily target, per-session target, category, and phone-use warning in one place.",
            color = InkSoft,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GoalMetric("Today", formatDuration(uiState.todayTotalSeconds), Modifier.weight(1f))
            GoalMetric("Best", formatDuration(uiState.todayLongestSeconds), Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onSetGoal,
            colors = ButtonDefaults.buttonColors(containerColor = OceanBlue, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Flag, null)
            Spacer(Modifier.size(8.dp))
            Text("Set Goal", fontWeight = FontWeight.Bold)
        }
    }
}
