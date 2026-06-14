package com.example.phoneaway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.example.phoneaway.theme.BorderSoft
import com.example.phoneaway.theme.CloudWhite
import com.example.phoneaway.theme.Coral
import com.example.phoneaway.theme.CoralSoft
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.InkMuted
import com.example.phoneaway.theme.InkSoft
import com.example.phoneaway.theme.OceanBlueDark

@Composable
fun AppPanel(
    modifier: Modifier = Modifier,
    background: Color = CloudWhite,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(background)
            .border(1.dp, BorderSoft, RoundedCornerShape(22.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
fun SectionTitle(title: String, detail: String = "", compact: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = if (compact) 10.dp else 0.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(title, color = Ink, fontSize = if (compact) 15.sp else 18.sp, fontWeight = FontWeight.Bold)
        if (detail.isNotEmpty()) {
            Text(detail, color = InkMuted, fontSize = 12.sp)
        }
    }
}

@Composable
fun EmptyState(title: String, body: String) {
    AppPanel {
        Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(body, color = InkSoft, fontSize = 14.sp)
    }
}

@Composable
fun AlertPanel(title: String, body: String) {
    AppPanel(background = CoralSoft) {
        Text(title, color = Coral, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(body, color = InkSoft, fontSize = 13.sp)
    }
}

@Composable
fun GoalMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CloudWhite)
            .border(1.dp, BorderSoft, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = OceanBlueDark, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Text(label, color = InkMuted, fontSize = 12.sp)
    }
}
