package com.example.phoneaway.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.theme.ElectricViolet
import com.example.phoneaway.theme.ElectricVioletMuted
import com.example.phoneaway.theme.GradientEnd
import com.example.phoneaway.theme.GradientStart
import com.example.phoneaway.theme.NeonCyan
import com.example.phoneaway.theme.TextMuted
import com.example.phoneaway.theme.TextSecondary

@Composable
fun TimerDisplay(
    elapsedSeconds: Long,
    isActive: Boolean,
    goalSeconds: Long = 0L,
    size: Dp = 260.dp,
    modifier: Modifier = Modifier
) {
    val hours = elapsedSeconds / 3600
    val minutes = (elapsedSeconds % 3600) / 60
    val seconds = elapsedSeconds % 60

    val timeText = if (hours > 0) {
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }

    // Progress arc: 0..1 based on goal or 60-min loop
    val loopDuration = if (goalSeconds > 0) goalSeconds.toFloat() else 3600f
    val rawProgress = (elapsedSeconds % loopDuration) / loopDuration
    val progress by animateFloatAsState(
        targetValue = if (isActive) rawProgress.toFloat() else 0f,
        animationSpec = tween(600),
        label = "progress"
    )

    // Pulse glow when active
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Reverse),
        label = "glowAlpha"
    )

    val trackColor = ElectricVioletMuted
    val arcColors = listOf(GradientStart, GradientEnd)
    val glowColor = ElectricViolet.copy(alpha = if (isActive) glowAlpha else 0f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        // Draw ring
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 14.dp.toPx()
            val radius = (size.toPx() / 2) - strokeWidth

            // Background track
            drawCircle(
                color = trackColor,
                radius = radius,
                style = Stroke(strokeWidth)
            )

            // Glow behind the arc
            if (isActive) {
                drawArc(
                    color = glowColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth + 12.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Progress arc
            drawArc(
                brush = Brush.sweepGradient(arcColors),
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        // Center content
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = timeText,
                fontSize = if (hours > 0) 36.sp else 48.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) Color.White else TextMuted,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isActive) "away 📵" else "idle",
                fontSize = 14.sp,
                color = if (isActive) NeonCyan else TextMuted,
                letterSpacing = 1.sp
            )
        }
    }
}
