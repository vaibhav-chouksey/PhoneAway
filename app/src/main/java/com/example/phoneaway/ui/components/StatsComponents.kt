package com.example.phoneaway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.theme.CardSurface
import com.example.phoneaway.theme.GlassWhite
import com.example.phoneaway.theme.GoldenAmber
import com.example.phoneaway.theme.NeonCyan
import com.example.phoneaway.theme.TextMuted
import com.example.phoneaway.theme.TextSecondary

@Composable
fun StatsRow(
    todayTotalSeconds: Long,
    sessionCount: Int,
    longestSeconds: Long,
    goalTotalMinutes: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            label = "Today",
            value = formatDuration(todayTotalSeconds),
            color = NeonCyan,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Sessions",
            value = "$sessionCount",
            color = Color(0xFF7C5CFC),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Best",
            value = formatDuration(longestSeconds),
            color = GoldenAmber,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .background(GlassWhite)
            .padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = TextMuted
        )
    }
}

@Composable
fun GoalProgressBar(
    todayTotalSeconds: Long,
    goalTotalMinutes: Int,
    modifier: Modifier = Modifier
) {
    val goalSeconds = goalTotalMinutes * 60L
    val progress = if (goalSeconds > 0) (todayTotalSeconds.toFloat() / goalSeconds).coerceIn(0f, 1f) else 0f
    val progressPercent = (progress * 100).toInt()
    val isComplete = progress >= 1f

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isComplete) "🎉 Daily goal complete!" else "Daily goal",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isComplete) NeonCyan else TextSecondary
            )
            Text(
                text = "$progressPercent% of ${goalTotalMinutes}min",
                fontSize = 12.sp,
                color = TextMuted
            )
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = if (isComplete) NeonCyan else Color(0xFF7C5CFC),
            trackColor = Color(0xFF222648),
            strokeCap = StrokeCap.Round,
        )
    }
}

fun formatDuration(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return when {
        h > 0 -> "${h}h ${m}m"
        m > 0 -> "${m}m"
        else -> "${s}s"
    }
}
