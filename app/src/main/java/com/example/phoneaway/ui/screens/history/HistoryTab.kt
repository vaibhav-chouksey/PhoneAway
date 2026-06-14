package com.example.phoneaway.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneaway.data.db.PhoneAwaySession
import com.example.phoneaway.data.model.SessionCategory
import com.example.phoneaway.theme.Ink
import com.example.phoneaway.theme.OceanBlue
import com.example.phoneaway.theme.SoftBlue
import com.example.phoneaway.ui.components.EmptyState
import com.example.phoneaway.ui.components.SectionTitle
import com.example.phoneaway.ui.components.SessionCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface DateFilter {
    object AllTime : DateFilter
    object Today : DateFilter
    object Yesterday : DateFilter
    object Last7Days : DateFilter
    data class Custom(val dateMillis: Long) : DateFilter
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryTab(
    uiState: com.example.phoneaway.ui.home.HomeUiState,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<SessionCategory?>(null) }
    var selectedDateFilter by remember { mutableStateOf<DateFilter>(DateFilter.AllTime) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Helper functions for dates
    val todayMidnight = remember { getMidnight(0) }
    val yesterdayMidnight = remember { getMidnight(1) }
    val sevenDaysAgoMidnight = remember { getMidnight(7) }

    val filteredSessions = uiState.recentSessions.filter { session ->
        // 1. Category Filter
        val categoryMatches = if (selectedCategory == null) {
            true
        } else {
            SessionCategory.fromName(session.category) == selectedCategory
        }

        // 2. Date Filter
        val dateMatches = when (val filter = selectedDateFilter) {
            DateFilter.AllTime -> true
            DateFilter.Today -> session.startTime >= todayMidnight
            DateFilter.Yesterday -> session.startTime >= yesterdayMidnight && session.startTime < todayMidnight
            DateFilter.Last7Days -> session.startTime >= sevenDaysAgoMidnight
            is DateFilter.Custom -> isSameDay(session.startTime, filter.dateMillis)
        }

        categoryMatches && dateMatches
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionTitle(title = "Filters", detail = "Refine search results", compact = true)
        }

        // Horizontal Category Filter List
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Session Category", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            label = "All",
                            isSelected = selectedCategory == null,
                            onClick = { selectedCategory = null }
                        )
                    }
                    items(SessionCategory.entries) { category ->
                        FilterChip(
                            label = category.displayName,
                            isSelected = selectedCategory == category,
                            onClick = { selectedCategory = category }
                        )
                    }
                }
            }
        }

        // Horizontal Date Filter List
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Time Range", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            label = "All Time",
                            isSelected = selectedDateFilter is DateFilter.AllTime,
                            onClick = { selectedDateFilter = DateFilter.AllTime }
                        )
                    }
                    item {
                        FilterChip(
                            label = "Today",
                            isSelected = selectedDateFilter is DateFilter.Today,
                            onClick = { selectedDateFilter = DateFilter.Today }
                        )
                    }
                    item {
                        FilterChip(
                            label = "Yesterday",
                            isSelected = selectedDateFilter is DateFilter.Yesterday,
                            onClick = { selectedDateFilter = DateFilter.Yesterday }
                        )
                    }
                    item {
                        FilterChip(
                            label = "Last 7 Days",
                            isSelected = selectedDateFilter is DateFilter.Last7Days,
                            onClick = { selectedDateFilter = DateFilter.Last7Days }
                        )
                    }
                    item {
                        val label = when (val filter = selectedDateFilter) {
                            is DateFilter.Custom -> formatDate(filter.dateMillis)
                            else -> "Custom..."
                        }
                        FilterChip(
                            label = label,
                            isSelected = selectedDateFilter is DateFilter.Custom,
                            onClick = { showDatePicker = true }
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            SectionTitle(title = "History Log", detail = "${filteredSessions.size} sessions")
        }

        if (filteredSessions.isEmpty()) {
            item {
                EmptyState(
                    title = "No sessions found",
                    body = "Try adjusting your category or date-range filters."
                )
            }
        } else {
            items(filteredSessions) { session ->
                SessionCard(session = session)
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { ms ->
                            selectedDateFilter = DateFilter.Custom(ms)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) OceanBlue else SoftBlue,
        contentColor = if (isSelected) Color.White else Ink
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

private fun getMidnight(daysAgo: Int): Long {
    return Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -daysAgo)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun isSameDay(time1: Long, time2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = time1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = time2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

private fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return sdf.format(Date(millis))
}
