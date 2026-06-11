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
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.phoneaway.data.model.SessionCategory
import com.example.phoneaway.theme.BorderSoft
import com.example.phoneaway.theme.CloudWhite
import com.example.phoneaway.theme.Coral
import com.example.phoneaway.theme.CoralSoft
import com.example.phoneaway.theme.FreshMint
import com.example.phoneaway.theme.FreshMintSoft
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.HappyYellowSoft
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.MistBlue
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.theme.OceanBlueDark
import com.example.phoneaway.theme.SkyBackground
import com.example.phoneaway.theme.SoftBlue
import com.example.phoneaway.ui.components.GoalProgressBar
import com.example.phoneaway.ui.components.SessionCard
import com.example.phoneaway.ui.components.StatsRow
import com.example.phoneaway.ui.components.TimerDisplay
import com.example.phoneaway.ui.components.formatDuration
import com.example.phoneaway.ui.home.HomeUiState
import com.example.phoneaway.ui.home.HomeViewModel

private enum class AppDestination(
    val label: String,
    val icon: ImageVector
) {
    Dashboard("Home", Icons.Default.Home),
    History("History", Icons.Default.History),
    Goals("Goals", Icons.Default.Flag),
    Insights("Insights", Icons.Default.BarChart),
    Settings("Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    var destination by remember { mutableStateOf(AppDestination.Dashboard) }
    var showGoalSheet by remember { mutableStateOf(false) }
    val goalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    DisposableEffect(lifecycleOwner, uiState.isTrackingActive) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (uiState.isTrackingActive) viewModel.bindToService()
                Lifecycle.Event.ON_STOP -> viewModel.unbindFromService()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(SkyBackground, SoftBlue, CloudWhite)
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                AppBottomNavigation(
                    selected = destination,
                    onSelected = { destination = it }
                )
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    AppHeader(
                        uiState = uiState,
                        destination = destination,
                        onSetGoal = {
                            destination = AppDestination.Goals
                            showGoalSheet = true
                        }
                    )
                }

                when (destination) {
                    AppDestination.Dashboard -> dashboardContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        onSetGoal = { showGoalSheet = true }
                    )
                    AppDestination.History -> historyContent(uiState)
                    AppDestination.Goals -> goalsContent(
                        uiState = uiState,
                        onSetGoal = { showGoalSheet = true }
                    )
                    AppDestination.Insights -> insightsContent(uiState)
                    AppDestination.Settings -> settingsContent(
                        uiState = uiState,
                        onToggleTracking = {
                            if (uiState.isTrackingActive) viewModel.stopTracking() else viewModel.startTracking()
                        },
                        onSetGoal = { showGoalSheet = true }
                    )
                }
            }
        }

        WelcomeBackOverlay(
            durationSeconds = uiState.lastSessionDuration,
            isVisible = uiState.showWelcomeBack,
            onDismiss = viewModel::dismissWelcomeBack,
            modifier = Modifier.fillMaxSize()
        )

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

private fun androidx.compose.foundation.lazy.LazyListScope.dashboardContent(
    uiState: HomeUiState,
    viewModel: HomeViewModel,
    onSetGoal: () -> Unit
) {
    item {
        HeroTimerCard(
            uiState = uiState,
            onToggleTracking = {
                if (uiState.isTrackingActive) viewModel.stopTracking() else viewModel.startTracking()
            },
            onSetGoal = onSetGoal
        )
    }
    item {
        CategoryPicker(
            selectedCategory = uiState.selectedCategory,
            onSelect = viewModel::setCategory
        )
    }
    item {
        SectionTitle(title = "Today", detail = "Live progress")
        StatsRow(
            todayTotalSeconds = uiState.todayTotalSeconds,
            sessionCount = uiState.todaySessionCount,
            longestSeconds = uiState.todayLongestSeconds,
            goalTotalMinutes = uiState.activeGoal?.dailyTargetMinutes ?: 0
        )
    }
    uiState.activeGoal?.let { activeGoal ->
        item {
            AppPanel {
                GoalProgressBar(
                    todayTotalSeconds = uiState.todayTotalSeconds,
                    goalTotalMinutes = activeGoal.dailyTargetMinutes
                )
            }
        }
    }
    if (!uiState.isPhoneAway && uiState.isTrackingActive && uiState.phoneUseSeconds > 60) {
        item {
            val useMinutes = uiState.phoneUseSeconds / 60
            AlertPanel(
                title = "On phone for ${useMinutes}m",
                body = "Your warning is set at ${uiState.activeGoal?.warningAfterMinutes ?: 15}m."
            )
        }
    }
    item {
        SectionTitle(title = "Recent sessions", detail = "${uiState.recentSessions.size} saved")
    }
    if (uiState.recentSessions.isEmpty()) {
        item { EmptyState(title = "No sessions yet", body = "Start tracking, lock the screen, and your first away session will appear here.") }
    } else {
        items(uiState.recentSessions.take(4)) { session ->
            SessionCard(session = session)
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.historyContent(uiState: HomeUiState) {
    item {
        SectionTitle(title = "Session history", detail = "Recent phone-free time")
    }
    if (uiState.recentSessions.isEmpty()) {
        item { EmptyState(title = "History is empty", body = "Completed away sessions will collect here automatically.") }
    } else {
        items(uiState.recentSessions) { session ->
            SessionCard(session = session)
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.goalsContent(
    uiState: HomeUiState,
    onSetGoal: () -> Unit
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
            GoalProgressBar(
                todayTotalSeconds = uiState.todayTotalSeconds,
                goalTotalMinutes = uiState.activeGoal?.dailyTargetMinutes ?: 120
            )
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.insightsContent(uiState: HomeUiState) {
    val goalMinutes = uiState.activeGoal?.dailyTargetMinutes ?: 120
    val weeklyEstimate = uiState.recentSessions.take(7).sumOf { it.durationSeconds ?: 0L }
    val goalComplete = uiState.todayTotalSeconds >= goalMinutes * 60L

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

private fun androidx.compose.foundation.lazy.LazyListScope.settingsContent(
    uiState: HomeUiState,
    onToggleTracking: () -> Unit,
    onSetGoal: () -> Unit
) {
    item {
        SectionTitle(title = "Settings", detail = "Tracking controls")
    }
    item {
        AppPanel {
            Text("Tracking service", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (uiState.isTrackingActive) "Active in the background" else "Paused",
                color = InkSoft,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onToggleTracking,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.isTrackingActive) Coral else OceanBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(if (uiState.isTrackingActive) Icons.Default.Pause else Icons.Default.PlayArrow, null)
                Spacer(Modifier.size(8.dp))
                Text(if (uiState.isTrackingActive) "Stop tracking" else "Start tracking")
            }
        }
    }
    item {
        AppPanel {
            Text("Goal shortcut", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Edit targets from here or the main Home screen.", color = InkSoft, fontSize = 14.sp)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onSetGoal,
                colors = ButtonDefaults.buttonColors(containerColor = HappyYellow, contentColor = Ink),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Flag, null)
                Spacer(Modifier.size(8.dp))
                Text("Set Goal", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AppHeader(
    uiState: HomeUiState,
    destination: AppDestination,
    onSetGoal: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("PhoneAway", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Text(
                text = when {
                    uiState.isPhoneAway -> "You are away and building focus"
                    uiState.isTrackingActive -> "${destination.label} window"
                    else -> "Tracking is paused"
                },
                color = InkSoft,
                fontSize = 13.sp
            )
        }
        Button(
            onClick = onSetGoal,
            colors = ButtonDefaults.buttonColors(containerColor = HappyYellow, contentColor = Ink),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Set Goal", fontWeight = FontWeight.Bold)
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
            elapsedSeconds = uiState.elapsedSeconds,
            isActive = uiState.isPhoneAway,
            goalSeconds = (uiState.activeGoal?.sessionTargetMinutes ?: 30) * 60L,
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

@Composable
private fun CategoryPicker(
    selectedCategory: String,
    onSelect: (SessionCategory) -> Unit
) {
    AppPanel {
        SectionTitle(title = "Session type", detail = "Tag your next away session", compact = true)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SessionCategory.entries) { category ->
                val selected = SessionCategory.fromName(selectedCategory) == category
                Surface(
                    modifier = Modifier.clickable { onSelect(category) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) OceanBlue else SoftBlue,
                    contentColor = if (selected) Color.White else Ink
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(category.shortCode, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        Text(category.displayName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppBottomNavigation(
    selected: AppDestination,
    onSelected: (AppDestination) -> Unit
) {
    NavigationBar(
        containerColor = CloudWhite,
        tonalElevation = 6.dp
    ) {
        AppDestination.entries.forEach { item ->
            NavigationBarItem(
                selected = selected == item,
                onClick = { onSelected(item) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = OceanBlueDark,
                    selectedTextColor = OceanBlueDark,
                    indicatorColor = MistBlue,
                    unselectedIconColor = InkMuted,
                    unselectedTextColor = InkMuted
                )
            )
        }
    }
}

@Composable
private fun GoalCommandCenter(uiState: HomeUiState, onSetGoal: () -> Unit) {
    AppPanel(background = HappyYellowSoft) {
        Text("Goal command center", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Set the daily target, per-session target, and phone-use warning in one place.", color = InkSoft, fontSize = 14.sp)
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

@Composable
private fun GoalMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CloudWhite)
            .border(1.dp, BorderSoft, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = OceanBlueDark, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Text(label, color = InkMuted, fontSize = 12.sp)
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

@Composable
private fun SectionTitle(title: String, detail: String, compact: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = if (compact) 10.dp else 0.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(title, color = Ink, fontSize = if (compact) 15.sp else 18.sp, fontWeight = FontWeight.Bold)
        Text(detail, color = InkMuted, fontSize = 12.sp)
    }
}

@Composable
private fun EmptyState(title: String, body: String) {
    AppPanel {
        Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(body, color = InkSoft, fontSize = 14.sp)
    }
}

@Composable
private fun AlertPanel(title: String, body: String) {
    AppPanel(background = CoralSoft) {
        Text(title, color = Coral, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(body, color = InkSoft, fontSize = 13.sp)
    }
}

@Composable
private fun AppPanel(
    modifier: Modifier = Modifier,
    background: Color = CloudWhite,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(background)
            .border(1.dp, BorderSoft, RoundedCornerShape(22.dp))
            .padding(16.dp),
        content = content
    )
}
