package com.example.phoneaway.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.phoneaway.ui.home.HomeUiState
import com.example.phoneaway.ui.home.HomeViewModel
import com.example.phoneaway.ui.screens.dashboard.DashboardTab
import com.example.phoneaway.ui.screens.goals.GoalsTab
import com.example.phoneaway.ui.screens.history.HistoryTab
import com.example.phoneaway.ui.screens.insights.InsightsTab
import com.example.phoneaway.ui.screens.profile.ProfileTab
import com.example.phoneaway.ui.screens.settings.SettingsTab

@Composable
fun NavigationHost(
    navController: AppNavController,
    uiState: HomeUiState,
    viewModel: HomeViewModel,
    onSetGoal: () -> Unit,
    onShowAuth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = navController.currentDestination,
        transitionSpec = {
            fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
        },
        label = "screen_transitions",
        modifier = modifier
    ) { destination ->
        when (destination) {
            AppDestination.Dashboard -> DashboardTab(
                uiState   = uiState,
                viewModel = viewModel,
                onSetGoal = onSetGoal,
            )
            AppDestination.History -> HistoryTab(
                uiState = uiState,
            )
            AppDestination.Goals -> GoalsTab(
                uiState   = uiState,
                onSetGoal = onSetGoal,
            )
            AppDestination.Insights -> InsightsTab(
                uiState = uiState,
                viewModel = viewModel,
            )
            AppDestination.Profile -> ProfileTab(
                onSignInRequested = onShowAuth,
            )
            AppDestination.Settings -> SettingsTab(
                uiState = uiState,
                onToggleTracking = {
                    if (uiState.isTrackingActive) viewModel.stopTracking()
                    else viewModel.startTracking()
                },
                onSetGoal = onSetGoal,
            )
        }
    }
}
