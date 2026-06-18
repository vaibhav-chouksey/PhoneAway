package com.example.phoneaway.ui.screens.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.theme.CloudWhite
import com.example.phoneaway.theme.Coral
import com.example.phoneaway.theme.CoralSoft
import com.example.phoneaway.theme.FreshMintSoft
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.MistBlue
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.ui.components.AlertPanel
import com.example.phoneaway.ui.components.AppPanel
import com.example.phoneaway.ui.components.EmptyState
import com.example.phoneaway.ui.components.GoalProgressBar
import com.example.phoneaway.ui.components.SectionTitle
import com.example.phoneaway.ui.components.SessionCard
import com.example.phoneaway.ui.components.SessionCategoryDropdown
import com.example.phoneaway.ui.components.StatsRow
import com.example.phoneaway.ui.components.StatsGrid
import com.example.phoneaway.ui.components.TimerDisplay
import com.example.phoneaway.ui.home.HomeUiState
import com.example.phoneaway.ui.home.HomeViewModel

@Composable
fun DashboardTab(
    uiState: HomeUiState,
    viewModel: HomeViewModel,
    onSetGoal: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Timer Card
        item {
            HeroTimerCard(
                uiState = uiState,
                onToggleTracking = {
                    if (uiState.isTrackingActive) viewModel.stopTracking() else viewModel.startTracking()
                },
                onSetGoal = onSetGoal
            )
        }

        // Category Picker (Redesigned as Dropdown)
        item {
            AppPanel {
                SectionTitle(title = "Session type", detail = "Tag your next away session", compact = true)
                Spacer(Modifier.height(4.dp))
                SessionCategoryDropdown(
                    selectedCategoryName = uiState.selectedCategory,
                    onCategorySelected = viewModel::setCategory,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Stats summary
        item {
            SectionTitle(title = "Today", detail = "Live progress")
            StatsGrid(
                todayTotalSeconds = uiState.todayTotalSeconds,
                todayUptimeSeconds = uiState.todayUptimeSeconds + uiState.phoneUseSeconds,
                sessionCount = uiState.todaySessionCount,
                longestSeconds = uiState.todayLongestSeconds
            )
        }

        // Goal progress
        uiState.activeGoal?.let { activeGoal ->
            item {
                AppPanel {
                    Text(
                        text = "Goal Target: ${activeGoal.category.lowercase().replaceFirstChar { it.uppercase() }}",
                        color = Ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    GoalProgressBar(
                        todayTotalSeconds = uiState.todayTotalSeconds,
                        goalTotalMinutes = activeGoal.dailyTargetMinutes
                    )
                }
            }
        }

        // Warnings / Alerts
        if (!uiState.isPhoneAway && uiState.isTrackingActive && uiState.phoneUseSeconds > 60) {
            item {
                val useMinutes = uiState.phoneUseSeconds / 60
                AlertPanel(
                    title = "On phone for ${useMinutes}m",
                    body = "Your warning is set at ${uiState.activeGoal?.warningAfterMinutes ?: 15}m."
                )
            }
        }

        // Recent Sessions
        item {
            SectionTitle(title = "Recent sessions", detail = "${uiState.recentSessions.size} saved")
        }

        if (uiState.recentSessions.isEmpty()) {
            item {
                EmptyState(
                    title = "No sessions yet",
                    body = "Start tracking, lock the screen, and your first away session will appear here."
                )
            }
        } else {
            items(uiState.recentSessions.take(4)) { session ->
                SessionCard(session = session)
            }
        }
    }
}

@Composable
private fun HeroTimerCard(
    uiState: HomeUiState,
    onToggleTracking: () -> Unit,
    onSetGoal: () -> Unit
) {
    val surface by animateColorAsState(
        targetValue = if (uiState.isPhoneAway) FreshMintSoft else CloudWhite,
        animationSpec = tween(600),
        label = "heroSurface"
    )

    AppPanel(background = surface) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (uiState.isPhoneAway) "Phone is away" else "Ready when you are",
                    color = Ink,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                AnimatedContent(
                    targetState = when {
                        !uiState.isTrackingActive -> "Start tracking to listen for lock sessions."
                        uiState.isPhoneAway -> "Nice. Keep the phone down."
                        else -> "Lock the screen and your away timer starts."
                    },
                    transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(250)) },
                    label = "status"
                ) { status ->
                    Text(status, color = InkSoft, fontSize = 14.sp)
                }
            }
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(if (uiState.isTrackingActive) CoralSoft else MistBlue)
                    .clickable(onClick = onToggleTracking),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (uiState.isTrackingActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (uiState.isTrackingActive) "Stop tracking" else "Start tracking",
                    tint = if (uiState.isTrackingActive) Coral else OceanBlue,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        TimerDisplay(
            elapsedSeconds = if (uiState.isPhoneAway) uiState.elapsedSeconds else uiState.phoneUseSeconds,
            isActive = uiState.isTrackingActive,
            isPhoneAway = uiState.isPhoneAway,
            goalSeconds = if (uiState.isPhoneAway) {
                (uiState.activeGoal?.sessionTargetMinutes ?: 30) * 60L
            } else {
                (uiState.activeGoal?.warningAfterMinutes ?: 15) * 60L
            },
            size = 240.dp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onToggleTracking,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.isTrackingActive) Coral else OceanBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text(if (uiState.isTrackingActive) "Stop Tracking" else "Start Tracking")
            }
            Button(
                onClick = onSetGoal,
                colors = ButtonDefaults.buttonColors(containerColor = HappyYellow, contentColor = Ink),
                modifier = Modifier.weight(1f)
            ) {
                Text("Set Goal", fontWeight = FontWeight.Bold)
            }
        }
    }
}
