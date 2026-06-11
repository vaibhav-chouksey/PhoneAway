package com.example.phoneaway.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.phoneaway.data.model.SessionCategory
import com.example.phoneaway.theme.CardDark
import com.example.phoneaway.theme.CardSurface
import com.example.phoneaway.theme.ElectricViolet
import com.example.phoneaway.theme.ElectricVioletMuted
import com.example.phoneaway.theme.GlassBorder
import com.example.phoneaway.theme.GlassWhite
import com.example.phoneaway.theme.NeonCyan
import com.example.phoneaway.theme.SpaceBlack
import com.example.phoneaway.theme.TextMuted
import com.example.phoneaway.theme.TextSecondary
import com.example.phoneaway.theme.WarmCoral
import com.example.phoneaway.ui.components.GoalProgressBar
import com.example.phoneaway.ui.components.SessionCard
import com.example.phoneaway.ui.components.StatsRow
import com.example.phoneaway.ui.components.TimerDisplay
import com.example.phoneaway.ui.home.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Bind/unbind service with lifecycle
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (uiState.isTrackingActive) viewModel.bindToService()
                Lifecycle.Event.ON_STOP -> viewModel.unbindFromService()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Request notification permission on Android 13+
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Goal sheet state
    val goalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showGoalSheet by remember { mutableStateOf(false) }

    // Background gradient that shifts when phone is away
    val bgColorTop by animateColorAsState(
        targetValue = if (uiState.isPhoneAway) Color(0xFF0D1535) else SpaceBlack,
        animationSpec = tween(800),
        label = "bgTop"
    )
    val bgColorBottom by animateColorAsState(
        targetValue = if (uiState.isPhoneAway) Color(0xFF150D35) else Color(0xFF0F1030),
        animationSpec = tween(800),
        label = "bgBottom"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(bgColorTop, bgColorBottom)))
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                // ── App Header ──────────────────────────────────────────
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PhoneAway",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = if (uiState.isPhoneAway) "🟢 You're being productive!" else "Put it down. Focus.",
                                fontSize = 13.sp,
                                color = if (uiState.isPhoneAway) NeonCyan else TextMuted
                            )
                        }
                        FilledIconButton(
                            onClick = { showGoalSheet = true },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = CardSurface
                            ),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Goals",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // ── Timer ───────────────────────────────────────────────
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TimerDisplay(
                            elapsedSeconds = uiState.elapsedSeconds,
                            isActive = uiState.isPhoneAway,
                            goalSeconds = (uiState.activeGoal?.sessionTargetMinutes ?: 30) * 60L
                        )
                        Spacer(Modifier.height(8.dp))
                        // Status label
                        AnimatedContent(
                            targetState = when {
                                !uiState.isTrackingActive -> "Tracking off"
                                uiState.isPhoneAway -> "Keep it up! 💪"
                                else -> "Screen on — put it down!"
                            },
                            transitionSpec = {
                                fadeIn(tween(300)) togetherWith fadeOut(tween(300))
                            },
                            label = "statusLabel"
                        ) { statusText ->
                            Text(
                                text = statusText,
                                fontSize = 15.sp,
                                color = when {
                                    !uiState.isTrackingActive -> TextMuted
                                    uiState.isPhoneAway -> NeonCyan
                                    else -> WarmCoral
                                },
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // ── Start / Stop Button ──────────────────────────────────
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val btnGradient = if (uiState.isTrackingActive)
                            Brush.horizontalGradient(listOf(Color(0xFF3A1C5C), Color(0xFF1C3A5C)))
                        else
                            Brush.horizontalGradient(listOf(ElectricViolet, Color(0xFF5B8CFC)))

                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(btnGradient)
                                .border(
                                    2.dp,
                                    if (uiState.isTrackingActive) GlassBorder else ElectricViolet,
                                    CircleShape
                                )
                                .clickable {
                                    if (uiState.isTrackingActive) viewModel.stopTracking()
                                    else viewModel.startTracking()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.isTrackingActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (uiState.isTrackingActive) "Stop" else "Start",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.isTrackingActive) "Tap to stop tracking" else "Tap to start tracking",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }

                // ── Category Picker ──────────────────────────────────────
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Session type",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SessionCategory.entries) { cat ->
                                val isSelected = uiState.selectedCategory == cat.name
                                val chipColor by animateColorAsState(
                                    targetValue = if (isSelected) ElectricViolet else CardSurface,
                                    label = "chipColor"
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(chipColor)
                                        .border(
                                            1.dp,
                                            if (isSelected) ElectricViolet else GlassBorder,
                                            RoundedCornerShape(20.dp)
                                        )
                                        .clickable { viewModel.setCategory(cat) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(text = cat.emoji, fontSize = 16.sp)
                                        Text(
                                            text = cat.displayName,
                                            fontSize = 13.sp,
                                            color = if (isSelected) Color.White else TextSecondary,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Stats ─────────────────────────────────────────────────
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Today",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        StatsRow(
                            todayTotalSeconds = uiState.todayTotalSeconds,
                            sessionCount = uiState.todaySessionCount,
                            longestSeconds = uiState.todayLongestSeconds,
                            goalTotalMinutes = uiState.activeGoal?.dailyTargetMinutes ?: 0
                        )

                        // Goal progress bar (if goal set)
                        if (uiState.activeGoal != null) {
                            Spacer(Modifier.height(14.dp))
                            GoalProgressBar(
                                todayTotalSeconds = uiState.todayTotalSeconds,
                                goalTotalMinutes = uiState.activeGoal!!.dailyTargetMinutes
                            )
                        }
                    }
                }

                // ── Phone-use warning indicator ───────────────────────────
                if (!uiState.isPhoneAway && uiState.isTrackingActive && uiState.phoneUseSeconds > 60) {
                    item {
                        val goalWarning = uiState.activeGoal?.warningAfterMinutes ?: 15
                        val useMinutes = uiState.phoneUseSeconds / 60
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 20.dp, vertical = 4.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(WarmCoral.copy(alpha = 0.12f))
                                .border(1.dp, WarmCoral.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("⚠️", fontSize = 20.sp)
                            Column {
                                Text(
                                    text = "On phone for ${useMinutes}m",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = WarmCoral
                                )
                                Text(
                                    text = "Goal: put it down after ${goalWarning}m",
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }

                // ── Session History ──────────────────────────────────────
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent sessions",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${uiState.recentSessions.size} total",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }

                if (uiState.recentSessions.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("📵", fontSize = 48.sp)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "No sessions yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )
                            Text(
                                "Start tracking and put your phone down!",
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        }
                    }
                } else {
                    items(uiState.recentSessions) { session ->
                        SessionCard(
                            session = session,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // ── Welcome Back Overlay ─────────────────────────────────────
        WelcomeBackOverlay(
            durationSeconds = uiState.lastSessionDuration,
            isVisible = uiState.showWelcomeBack,
            onDismiss = viewModel::dismissWelcomeBack,
            modifier = Modifier.fillMaxSize()
        )

        // ── Goal Sheet ───────────────────────────────────────────────
        if (showGoalSheet) {
            GoalSettingsSheet(
                sheetState = goalSheetState,
                currentGoal = uiState.activeGoal,
                onSave = { d, s, w -> viewModel.saveGoal(d, s, w) },
                onDismiss = { showGoalSheet = false }
            )
        }
    }
}
