package com.example.phoneaway.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.phoneaway.theme.CloudWhite
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.MistBlue
import com.example.phoneaway.theme.OceanBlueDark
import com.example.phoneaway.theme.SkyBackground
import com.example.phoneaway.theme.SoftBlue
import com.example.phoneaway.ui.home.HomeUiState
import com.example.phoneaway.ui.home.HomeViewModel
import com.example.phoneaway.ui.navigation.AppDestination
import com.example.phoneaway.ui.navigation.NavigationHost
import com.example.phoneaway.ui.navigation.rememberAppNavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onShowAuth: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    
    val navController = rememberAppNavController()
    var showGoalSheet by remember { mutableStateOf(false) }
    val goalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Handle system back button to pop stack or return to Dashboard
    BackHandler(enabled = navController.currentDestination != AppDestination.Dashboard) {
        if (!navController.popBackStack()) {
            navController.navigate(AppDestination.Dashboard)
        }
    }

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
                    selected = navController.currentDestination,
                    onSelected = { navController.navigate(it) }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                AppHeader(
                    uiState = uiState,
                    destination = navController.currentDestination,
                    onSetGoal = {
                        navController.navigate(AppDestination.Goals)
                        showGoalSheet = true
                    },
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 8.dp)
                )

                NavigationHost(
                    navController = navController,
                    uiState       = uiState,
                    viewModel     = viewModel,
                    onSetGoal     = { showGoalSheet = true },
                    onShowAuth    = onShowAuth,
                    modifier      = Modifier.weight(1f)
                )
            }
        }

        WelcomeBackOverlay(
            durationSeconds = uiState.lastSessionDuration,
            categoryName = uiState.lastSessionCategory,
            onCategoryChanged = viewModel::updateLastSessionCategory,
            onIgnoreSession = viewModel::ignoreLastSession,
            isVisible = uiState.showWelcomeBack,
            onDismiss = viewModel::dismissWelcomeBack,
            modifier = Modifier.fillMaxSize()
        )

        if (showGoalSheet) {
            GoalSettingsSheet(
                sheetState = goalSheetState,
                currentGoal = uiState.activeGoal,
                onSave = { d, s, w, cat -> viewModel.saveGoal(d, s, w, cat) },
                onDismiss = { showGoalSheet = false }
            )
        }
    }
}

@Composable
private fun AppHeader(
    uiState: HomeUiState,
    destination: AppDestination,
    onSetGoal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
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
