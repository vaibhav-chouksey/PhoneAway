package com.example.phoneaway.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.data.db.UserGoal
import com.example.phoneaway.theme.CardDark
import com.example.phoneaway.theme.CardSurface
import com.example.phoneaway.theme.ElectricViolet
import com.example.phoneaway.theme.GlassBorder
import com.example.phoneaway.theme.NeonCyan
import com.example.phoneaway.theme.TextMuted
import com.example.phoneaway.theme.TextSecondary
import com.example.phoneaway.theme.SpaceBlack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalSettingsSheet(
    sheetState: SheetState,
    currentGoal: UserGoal?,
    onSave: (dailyMinutes: Int, sessionMinutes: Int, warningMinutes: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var dailyMinutes by remember { mutableStateOf(currentGoal?.dailyTargetMinutes?.toString() ?: "120") }
    var sessionMinutes by remember { mutableStateOf(currentGoal?.sessionTargetMinutes?.toString() ?: "30") }
    var warningMinutes by remember { mutableStateOf(currentGoal?.warningAfterMinutes?.toString() ?: "15") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardDark,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "⚡ Set Your Goals",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Stay accountable and beat your records",
                fontSize = 14.sp,
                color = TextMuted
            )

            Spacer(Modifier.height(24.dp))

            GoalField(
                label = "📅 Daily Away Target (minutes)",
                hint = "e.g. 120 = 2 hours away from phone per day",
                value = dailyMinutes,
                onValueChange = { dailyMinutes = it }
            )

            Spacer(Modifier.height(16.dp))

            GoalField(
                label = "⏱️ Per-session Target (minutes)",
                hint = "e.g. 30 = aim to stay away 30 min per session",
                value = sessionMinutes,
                onValueChange = { sessionMinutes = it }
            )

            Spacer(Modifier.height(16.dp))

            GoalField(
                label = "⚠️ Phone-use Warning (minutes)",
                hint = "Warn me if I've been on my phone longer than this",
                value = warningMinutes,
                onValueChange = { warningMinutes = it }
            )

            Spacer(Modifier.height(28.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel", color = TextSecondary)
                }
                Button(
                    onClick = {
                        val d = dailyMinutes.toIntOrNull()?.coerceIn(1, 1440) ?: 120
                        val s = sessionMinutes.toIntOrNull()?.coerceIn(1, 480) ?: 30
                        val w = warningMinutes.toIntOrNull()?.coerceIn(1, 240) ?: 15
                        onSave(d, s, w)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    modifier = Modifier.weight(2f)
                ) {
                    Text("Save Goal 🎯", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GoalField(
    label: String,
    hint: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column {
        Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = { Text(hint, color = TextMuted, fontSize = 12.sp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricViolet,
                unfocusedBorderColor = GlassBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = ElectricViolet,
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface,
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
