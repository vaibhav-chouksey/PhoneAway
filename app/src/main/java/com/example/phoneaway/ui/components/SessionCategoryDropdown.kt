package com.example.phoneaway.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.phoneaway.theme.InkSoft

fun SessionCategory.color(): Color = when (this) {
    SessionCategory.GENERAL -> CategoryGeneral
    SessionCategory.STUDY -> CategoryStudy
    SessionCategory.WORK -> CategoryWork
    SessionCategory.EXERCISE -> CategoryExercise
    SessionCategory.MEDITATION -> CategoryMeditation
    SessionCategory.SLEEP -> CategorySleep
    SessionCategory.SOCIAL -> CategorySocial
    SessionCategory.OUTDOORS -> CategoryOutdoors
    SessionCategory.MEAL -> CategoryMeal
    SessionCategory.READING -> CategoryReading
}

@Composable
fun SessionCategoryDropdown(
    selectedCategoryName: String,
    onCategorySelected: (SessionCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedCategory = SessionCategory.fromName(selectedCategoryName)
    val rotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "chevronRotation")

    Box(modifier = modifier) {
        // Dropdown Header / Trigger Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CloudWhite)
                .border(1.dp, BorderSoft, RoundedCornerShape(18.dp))
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Category badge
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(selectedCategory.color().copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = selectedCategory.shortCode,
                        color = selectedCategory.color(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Text(
                    text = selectedCategory.displayName,
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Dropdown chevron",
                tint = InkSoft,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(rotation)
            )
        }

        // Dropdown Items List
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(CloudWhite)
                .border(1.dp, BorderSoft, RoundedCornerShape(18.dp))
                .padding(vertical = 4.dp)
        ) {
            SessionCategory.entries.forEach { category ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(category.color().copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = category.shortCode,
                                    color = category.color(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Text(
                                text = category.displayName,
                                color = Ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    },
                    onClick = {
                        onCategorySelected(category)
                        expanded = false
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}
