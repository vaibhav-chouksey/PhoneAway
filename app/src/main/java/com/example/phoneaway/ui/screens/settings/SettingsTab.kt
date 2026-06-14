package com.example.phoneaway.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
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
import com.example.phoneaway.theme.Coral
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.ui.components.AppPanel
import com.example.phoneaway.ui.components.SectionTitle
import com.example.phoneaway.ui.home.HomeUiState

@Composable
fun SettingsTab(
    uiState: HomeUiState,
    onToggleTracking: () -> Unit,
    onSetGoal: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
}
