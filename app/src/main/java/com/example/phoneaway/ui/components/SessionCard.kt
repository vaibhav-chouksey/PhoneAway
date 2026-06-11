package com.example.phoneaway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.data.db.PhoneAwaySession
import com.example.phoneaway.data.model.SessionCategory
import com.example.phoneaway.theme.CardSurface
import com.example.phoneaway.theme.GlassBorder
import com.example.phoneaway.theme.GlassWhite
import com.example.phoneaway.theme.TextMuted
import com.example.phoneaway.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SessionCard(
    session: PhoneAwaySession,
    modifier: Modifier = Modifier
) {
    val duration = session.durationSeconds ?: 0L
    val hours = duration / 3600
    val minutes = (duration % 3600) / 60
    val seconds = duration % 60

    val durationText = when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m ${seconds}s"
        else -> "${seconds}s"
    }

    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val startTimeStr = timeFormat.format(Date(session.startTime))
    val endTimeStr = session.endTime?.let { timeFormat.format(Date(it)) } ?: "ongoing"

    val category = SessionCategory.fromName(session.category)
    val categoryColor = getCategoryColor(category)

    // Duration quality gradient: short = muted, long = vibrant
    val intensityAlpha = (duration.coerceIn(0L, 3600L) / 3600f * 0.15f + 0.05f)
    val cardGradient = Brush.horizontalGradient(
        colors = listOf(
            categoryColor.copy(alpha = intensityAlpha),
            CardSurface
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardGradient)
            .background(GlassWhite)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: emoji + category + time range
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Category emoji badge
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(categoryColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = category.emoji, fontSize = 20.sp)
                }

                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = category.displayName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = categoryColor
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "$startTimeStr → $endTimeStr",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }

            // Right: duration
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = durationText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "away",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

fun getCategoryColor(category: SessionCategory): Color {
    return when (category) {
        SessionCategory.STUDY -> Color(0xFF5B8CFC)
        SessionCategory.WORK -> Color(0xFFFF8F5B)
        SessionCategory.EXERCISE -> Color(0xFF4AEDC4)
        SessionCategory.MEDITATION -> Color(0xFFB07CFC)
        SessionCategory.SLEEP -> Color(0xFF5B6EFC)
        SessionCategory.SOCIAL -> Color(0xFFFF6BB5)
        SessionCategory.OUTDOORS -> Color(0xFF5BFC8F)
        SessionCategory.MEAL -> Color(0xFFFFB84F)
        SessionCategory.READING -> Color(0xFF7CCAFC)
        SessionCategory.GENERAL -> Color(0xFF9BA1C7)
    }
}
