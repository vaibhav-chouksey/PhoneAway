package com.example.phoneaway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.phoneaway.theme.BorderSoft
import com.example.phoneaway.theme.CloudWhite
import com.example.phoneaway.theme.FreshMint
import com.example.phoneaway.theme.HappyYellow
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.MistBlue
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.theme.Coral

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
        StatCard("Today", formatDuration(todayTotalSeconds), OceanBlue, Modifier.weight(1f))
        StatCard("Sessions", "$sessionCount", FreshMint, Modifier.weight(1f))
        StatCard("Best", formatDuration(longestSeconds), HappyYellow, Modifier.weight(1f))
    }
}

@Composable
fun StatsGrid(
    todayTotalSeconds: Long,
    todayUptimeSeconds: Long,
    sessionCount: Int,
    longestSeconds: Long,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard("Away Time", formatDuration(todayTotalSeconds), OceanBlue, Modifier.weight(1f))
            StatCard("Phone Uptime", formatDuration(todayUptimeSeconds), Coral, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard("Sessions", "$sessionCount", FreshMint, Modifier.weight(1f))
            StatCard("Best Session", formatDuration(longestSeconds), HappyYellow, Modifier.weight(1f))
        }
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
            .clip(RoundedCornerShape(18.dp))
            .background(CloudWhite)
            .border(1.dp, BorderSoft, RoundedCornerShape(18.dp))
            .padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 19.sp, fontWeight = FontWeight.Black, color = color)
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 11.sp, color = InkMuted)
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
                text = if (isComplete) "Daily goal complete" else "Daily goal",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            Text(
                text = "$progressPercent% of ${goalTotalMinutes}m",
                fontSize = 12.sp,
                color = InkSoft
            )
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (isComplete) FreshMint else OceanBlue,
            trackColor = MistBlue,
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
