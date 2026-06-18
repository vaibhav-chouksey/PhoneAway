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
import com.example.phoneaway.theme.FreshMint
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.MistBlue
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.theme.Coral

@Composable
fun TimerDisplay(
    elapsedSeconds: Long,
    isActive: Boolean,
    isPhoneAway: Boolean,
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

    val loopDuration = if (goalSeconds > 0) goalSeconds.toFloat() else 3600f
    val rawProgress = (elapsedSeconds % loopDuration) / loopDuration
    val progress by animateFloatAsState(
        targetValue = if (isActive) rawProgress else 0f,
        animationSpec = tween(600),
        label = "progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Reverse),
        label = "glowAlpha"
    )

    Box(contentAlignment = Alignment.Center, modifier = modifier.size(size)) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 14.dp.toPx()
            val radius = (size.toPx() / 2) - strokeWidth

            drawCircle(
                color = MistBlue,
                radius = radius,
                style = Stroke(strokeWidth)
            )

            if (isActive) {
                val activeGlowColor = if (isPhoneAway) FreshMint else Coral
                drawArc(
                    color = activeGlowColor.copy(alpha = glowAlpha),
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth + 12.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            val brushColors = if (isPhoneAway) {
                listOf(OceanBlue, FreshMint, HappyYellow, OceanBlue)
            } else {
                listOf(Coral, HappyYellow, Coral)
            }

            drawArc(
                brush = Brush.sweepGradient(brushColors),
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = timeText,
                fontSize = if (hours > 0) 34.sp else 46.sp,
                fontWeight = FontWeight.Black,
                color = if (isActive) Ink else InkMuted,
                letterSpacing = 0.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (!isActive) "idle" else if (isPhoneAway) "away time" else "screen time",
                fontSize = 14.sp,
                color = if (!isActive) InkMuted else if (isPhoneAway) FreshMint else Coral,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp
            )
        }
    }
}
