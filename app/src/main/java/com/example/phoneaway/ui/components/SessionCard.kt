package com.example.phoneaway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.data.db.PhoneAwaySession
import com.example.phoneaway.data.model.SessionCategory
import com.example.phoneaway.theme.BorderSoft
import com.example.phoneaway.theme.CategoryExercise
import com.example.phoneaway.theme.CategoryGeneral
import com.example.phoneaway.theme.CategoryMeal
import com.example.phoneaway.theme.CategoryMeditation
import com.example.phoneaway.theme.CategoryOutdoors
import com.example.phoneaway.theme.CategoryReading
import com.example.phoneaway.theme.CategorySleep
import com.example.phoneaway.theme.CategorySocial
import com.example.phoneaway.theme.CategoryStudy
import com.example.phoneaway.theme.CategoryWork
import com.example.phoneaway.theme.CloudWhite
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.InkSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SessionCard(
    session: PhoneAwaySession,
    modifier: Modifier = Modifier
) {
    val duration = session.durationSeconds ?: 0L
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val startTime = timeFormat.format(Date(session.startTime))
    val endTime = session.endTime?.let { timeFormat.format(Date(it)) } ?: "ongoing"
    val category = SessionCategory.fromName(session.category)
    val categoryColor = getCategoryColor(category)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CloudWhite)
            .border(1.dp, BorderSoft, RoundedCornerShape(18.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(categoryColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category.shortCode,
                    color = categoryColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Column {
                Text(category.displayName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(2.dp))
                Text("$startTime to $endTime", fontSize = 12.sp, color = InkMuted)
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(formatDuration(duration), fontSize = 18.sp, fontWeight = FontWeight.Black, color = Ink)
            Text("away", fontSize = 12.sp, color = InkSoft)
        }
    }
}

fun getCategoryColor(category: SessionCategory): Color {
    return when (category) {
        SessionCategory.STUDY -> CategoryStudy
        SessionCategory.WORK -> CategoryWork
        SessionCategory.EXERCISE -> CategoryExercise
        SessionCategory.MEDITATION -> CategoryMeditation
        SessionCategory.SLEEP -> CategorySleep
        SessionCategory.SOCIAL -> CategorySocial
        SessionCategory.OUTDOORS -> CategoryOutdoors
        SessionCategory.MEAL -> CategoryMeal
        SessionCategory.READING -> CategoryReading
        SessionCategory.GENERAL -> CategoryGeneral
    }
}
