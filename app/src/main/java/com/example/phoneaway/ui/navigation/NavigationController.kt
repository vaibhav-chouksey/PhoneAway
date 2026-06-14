package com.example.phoneaway.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val label: String,
    val icon: ImageVector
) {
    Dashboard("Home", Icons.Default.Home),
    History("History", Icons.Default.History),
    Goals("Goals", Icons.Default.Flag),
    Insights("Insights", Icons.Default.BarChart),
    Profile("Profile", Icons.Default.Person),
    Settings("Settings", Icons.Default.Settings)
}

class AppNavController(initialDestination: AppDestination = AppDestination.Dashboard) {
    var currentDestination by mutableStateOf(initialDestination)
        private set

    private val backStack = mutableListOf<AppDestination>()

    fun navigate(destination: AppDestination) {
        if (currentDestination == destination) return
        
        if (destination == AppDestination.Dashboard) {
            backStack.clear()
        } else {
            backStack.remove(destination)
            backStack.add(currentDestination)
        }
        currentDestination = destination
    }

    fun popBackStack(): Boolean {
        if (backStack.isNotEmpty()) {
            currentDestination = backStack.removeAt(backStack.size - 1)
            return true
        }
        return false
    }
}

@Composable
fun rememberAppNavController(
    initialDestination: AppDestination = AppDestination.Dashboard
): AppNavController {
    return remember { AppNavController(initialDestination) }
}
