package com.example.phoneaway.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.data.model.SessionCategory
import com.example.phoneaway.theme.CloudWhite
import com.example.phoneaway.theme.FreshMint
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.ui.components.SessionCategoryDropdown
import com.example.phoneaway.ui.components.formatDuration

@Composable
fun WelcomeBackOverlay(
    durationSeconds: Long,
    categoryName: String,
    onCategoryChanged: (SessionCategory) -> Unit,
    onIgnoreSession: () -> Unit,
    isVisible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + scaleIn(
            spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
        ),
        exit = fadeOut() + scaleOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Ink.copy(alpha = 0.38f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(28.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(CloudWhite)
                    .padding(28.dp)
                    .clickable(enabled = false, onClick = {}), // Prevent clicking overlay content from dismissing
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Welcome back", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Ink, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text("You stayed away for", fontSize = 16.sp, color = InkSoft, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text(formatDuration(durationSeconds), fontSize = 42.sp, fontWeight = FontWeight.Black, color = OceanBlue)
                Spacer(Modifier.height(8.dp))
                Text(motivationFor(durationSeconds), fontSize = 15.sp, color = FreshMint, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                
                Spacer(Modifier.height(16.dp))
                Text("Label focus category", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkSoft, modifier = Modifier.align(Alignment.Start))
                Spacer(Modifier.height(6.dp))
                SessionCategoryDropdown(
                    selectedCategoryName = categoryName,
                    onCategorySelected = onCategoryChanged,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = HappyYellow, contentColor = Ink),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Keep going", fontWeight = FontWeight.Bold)
                }
                
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onIgnoreSession,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7A68), contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ignore Session", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun motivationFor(durationSeconds: Long): String {
    return when {
        durationSeconds >= 3600 -> "That was a deep focus session."
        durationSeconds >= 1800 -> "Great work. You gave your attention room."
        durationSeconds >= 600 -> "Nice session. Build from here."
        else -> "Good start. The habit is forming."
    }
}
