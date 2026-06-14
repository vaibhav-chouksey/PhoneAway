package com.example.phoneaway.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.data.db.UserGoal
import com.example.phoneaway.theme.BorderSoft
import com.example.phoneaway.theme.CloudWhite
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.MistBlue
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.ui.components.SessionCategoryDropdown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalSettingsSheet(
    sheetState: SheetState,
    currentGoal: UserGoal?,
    onSave: (dailyMinutes: Int, sessionMinutes: Int, warningMinutes: Int, category: String) -> Unit,
    onDismiss: () -> Unit
) {
    var dailyMinutes by remember { mutableStateOf(currentGoal?.dailyTargetMinutes?.toString() ?: "120") }
    var sessionMinutes by remember { mutableStateOf(currentGoal?.sessionTargetMinutes?.toString() ?: "30") }
    var warningMinutes by remember { mutableStateOf(currentGoal?.warningAfterMinutes?.toString() ?: "15") }
    var targetCategory by remember { mutableStateOf(currentGoal?.category ?: "GENERAL") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CloudWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 32.dp)
        ) {
            Text("Set Goal", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Ink)
            Spacer(Modifier.height(4.dp))
            Text("Tune targets that shape your phone-away habit.", fontSize = 14.sp, color = InkSoft)
            Spacer(Modifier.height(20.dp))

            Text("Goal session type", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(6.dp))
            SessionCategoryDropdown(
                selectedCategoryName = targetCategory,
                onCategorySelected = { targetCategory = it.name },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))

            GoalField(
                label = "Daily away target",
                hint = "Example: 120",
                value = dailyMinutes,
                onValueChange = { dailyMinutes = it }
            )
            Spacer(Modifier.height(14.dp))
            GoalField(
                label = "Per-session target",
                hint = "Example: 30",
                value = sessionMinutes,
                onValueChange = { sessionMinutes = it }
            )
            Spacer(Modifier.height(14.dp))
            GoalField(
                label = "Phone-use warning",
                hint = "Example: 15",
                value = warningMinutes,
                onValueChange = { warningMinutes = it }
            )
            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Cancel", color = InkSoft)
                }
                Button(
                    onClick = {
                        val d = dailyMinutes.toIntOrNull()?.coerceIn(1, 1440) ?: 120
                        val s = sessionMinutes.toIntOrNull()?.coerceIn(1, 480) ?: 30
                        val w = warningMinutes.toIntOrNull()?.coerceIn(1, 240) ?: 15
                        onSave(d, s, w, targetCategory)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HappyYellow, contentColor = Ink),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(2f)
                ) {
                    Text("Save Goal", fontWeight = FontWeight.Bold)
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
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            suffix = { Text("min", color = InkMuted) },
            placeholder = { Text(hint, color = InkMuted, fontSize = 12.sp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = OceanBlue,
                unfocusedBorderColor = BorderSoft,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink,
                cursorColor = OceanBlue,
                focusedContainerColor = MistBlue,
                unfocusedContainerColor = Color.White,
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
