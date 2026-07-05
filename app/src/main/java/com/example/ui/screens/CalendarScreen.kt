package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateUtils
import com.example.ui.LifeEngineViewModel
import com.example.ui.components.BrutalistCard
import com.example.ui.components.BrutalistTextField
import com.example.ui.components.BrutalistButton
import com.example.ui.theme.*
import java.util.Calendar
import java.util.Locale

@Composable
fun CalendarScreen(viewModel: LifeEngineViewModel) {
    val habits by viewModel.allHabits.collectAsState()
    val completions by viewModel.allCompletions.collectAsState()
    val selectedDate by viewModel.selectedDateString.collectAsState()

    var quickTodoText by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }

    val allTodos by viewModel.allTodos.collectAsState()
    val allMoodLogs by viewModel.allMoodLogs.collectAsState()
    val allJournalLogs by viewModel.allJournalLogs.collectAsState()

    val searchResults = remember(searchQuery, allJournalLogs, allTodos) {
        if (searchQuery.trim().isEmpty()) {
            emptyList<SearchResult>()
        } else {
            val query = searchQuery.trim().lowercase()
            val results = mutableListOf<SearchResult>()
            // Search journals
            allJournalLogs.forEach { log ->
                if (log.content.lowercase().contains(query)) {
                    results.add(SearchResult(log.dateString, "Journal", log.content))
                }
            }
            // Search todos
            allTodos.forEach { todo ->
                if (todo.title.lowercase().contains(query)) {
                    results.add(SearchResult(todo.dateString, "Objective", todo.title))
                }
            }
            results.distinctBy { it.dateString + it.type + it.snippet }.sortedByDescending { it.dateString }
        }
    }

    val userTimezone by viewModel.userTimezone.collectAsState()

    // Month Navigation State
    var activeCalendar by remember(userTimezone) { mutableStateOf(Calendar.getInstance(DateUtils.currentTimeZone)) }
    val currentMonthIndex = activeCalendar.get(Calendar.MONTH)
    val currentYear = activeCalendar.get(Calendar.YEAR)
    val monthLabel = activeCalendar.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.US)?.uppercase() ?: ""

    // Calculate grid items
    val gridDays = remember(currentMonthIndex, currentYear) {
        DateUtils.getDaysForMonthGrid(currentYear, currentMonthIndex)
    }

    // Calculations for Month Stats
    val completionsByDate = completions.groupBy { it.dateString }
    val maxDaysInMonth = activeCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    // How many days had at least 1 completion in this active month
    val activeDaysCount = gridDays.filter { !it.isEmpty }.count { day ->
        val completionsOnDay = completionsByDate[day.dateString] ?: emptyList()
        completionsOnDay.isNotEmpty()
    }

    // How many days in the month had ALL habits completed
    val perfectDaysCount = gridDays.filter { !it.isEmpty }.count { day ->
        val completionsOnDay = completionsByDate[day.dateString] ?: emptyList()
        habits.isNotEmpty() && completionsOnDay.size >= habits.size
    }

    // Total habit completions logged in this month
    val totalDoneInMonth = gridDays.filter { !it.isEmpty }.sumOf { day ->
        val completionsOnDay = completionsByDate[day.dateString] ?: emptyList()
        completionsOnDay.size
    }

    // Today's rate calculations
    val todayDateString = DateUtils.getTodayDateString()
    val todayCompletionsCount = completions.filter { it.dateString == todayDateString }.size
    val todayProgressFraction = if (habits.isNotEmpty()) {
        (todayCompletionsCount.toFloat() / habits.size.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val todayRatePercent = (todayProgressFraction * 100).toInt()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RetroCream)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 100.dp, top = 8.dp)
    ) {
        // --- Month Header with Navigation ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.displayMedium,
                        color = HeavyInk,
                        lineHeight = 36.sp
                    )
                    Text(
                        text = "$currentYear",
                        style = MaterialTheme.typography.bodyLarge,
                        color = HeavyInk.copy(alpha = 0.6f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left arrow (Circle Slate Style)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color(0xFF1E293B), CircleShape)
                            .border(1.dp, Color(0xFF334155), CircleShape)
                            .clickable {
                                val cal = activeCalendar.clone() as Calendar
                                cal.add(Calendar.MONTH, -1)
                                activeCalendar = cal
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Prev Month",
                            tint = HeavyInk
                        )
                    }

                    // Right arrow (Circle Cyan Style)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(BrutalYellow, ElectricBlue)
                                ),
                                shape = CircleShape
                            )
                            .border(1.dp, BrutalYellow.copy(alpha = 0.5f), CircleShape)
                            .clickable {
                                val cal = activeCalendar.clone() as Calendar
                                cal.add(Calendar.MONTH, 1)
                                activeCalendar = cal
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next Month",
                            tint = Color(0xFF05070A)
                        )
                    }
                }
            }
        }

        // --- Calendar Day Headers (M T W T F S S) ---
        item {
            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite,
                shadowOffset = 5.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val daysOfWeek = listOf("M", "T", "W", "T", "F", "S", "S")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        daysOfWeek.forEach { dayLabel ->
                            Text(
                                text = dayLabel,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = HeavyInk,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Days Grid
                    val chunkedDays = gridDays.chunked(7)
                    chunkedDays.forEach { rowDays ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowDays.forEach { day ->
                                if (day.isEmpty) {
                                    Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val completionsOnDay = completionsByDate[day.dateString] ?: emptyList()
                                    val isPerfect = habits.isNotEmpty() && completionsOnDay.size >= habits.size
                                    val hasSome = completionsOnDay.isNotEmpty() && !isPerfect
                                    val isSelected = day.dateString == selectedDate

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .background(
                                                color = when {
                                                    isSelected -> if (ThemeState.isDark) SolidWhite.copy(alpha = 0.35f) else SolidWhite.copy(alpha = 0.7f)
                                                    isPerfect -> if (ThemeState.isDark) Color(0xFF064E3B).copy(alpha = 0.55f) else Color(0xFFD1FAE5).copy(alpha = 0.65f)
                                                    day.isToday -> if (ThemeState.isDark) ElectricBlue.copy(alpha = 0.2f) else ElectricBlue.copy(alpha = 0.15f)
                                                    hasSome -> if (ThemeState.isDark) ElectricBlue.copy(alpha = 0.25f) else LightBlue.copy(alpha = 0.6f)
                                                    else -> if (ThemeState.isDark) SolidWhite.copy(alpha = 0.12f) else SolidWhite.copy(alpha = 0.35f)
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = when {
                                                    isSelected -> BrutalYellow
                                                    isPerfect -> if (ThemeState.isDark) Color(0xFF10B981) else Color(0xFF059669)
                                                    day.isToday -> ElectricBlue
                                                    hasSome -> if (ThemeState.isDark) Color(0xFF3B82F6).copy(alpha = 0.3f) else Color(0xFF60A5FA).copy(alpha = 0.4f)
                                                    else -> if (ThemeState.isDark) Color.White.copy(alpha = 0.08f) else HeavyInk.copy(alpha = 0.08f)
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                viewModel.selectedDateString.value = day.dateString
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${day.dayOfMonth}",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            color = when {
                                                isSelected -> if (ThemeState.isDark) BrutalYellow else HeavyInk
                                                isPerfect -> if (ThemeState.isDark) Color(0xFF34D399) else Color(0xFF065F46)
                                                day.isToday -> ElectricBlue
                                                hasSome -> if (ThemeState.isDark) Color(0xFF93C5FD) else Color(0xFF1E40AF)
                                                else -> HeavyInk.copy(alpha = 0.45f)
                                            }
                                        )
                                    }
                                }
                            }
                            // Pad remaining spots if row is short
                            if (rowDays.size < 7) {
                                for (i in 0 until (7 - rowDays.size)) {
                                    Box(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Legend Row ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(label = "TODAY", color = ElectricBlue)
                LegendItem(label = "PERFECT", color = if (ThemeState.isDark) Color(0xFF34D399) else Color(0xFF065F46))
                LegendItem(label = "PARTIAL", color = if (ThemeState.isDark) Color(0xFF93C5FD) else Color(0xFF1E40AF))
                LegendItem(label = "NONE", color = if (ThemeState.isDark) Color.White.copy(alpha = 0.25f) else HeavyInk.copy(alpha = 0.15f))
            }
        }

        // --- Stats row: Active Days, Perfect Days, Total Done ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Active Days Card (Rounded Glass)
                BrutalistCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$activeDaysCount/$maxDaysInMonth",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = HeavyInk
                        )
                        Text(
                            text = "ACTIVE DAYS",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.sp,
                            color = MutedGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Perfect Days Card (Rounded Glass Glowing Emerald)
                BrutalistCard(
                    modifier = Modifier.weight(1f),
                    backgroundColor = if (ThemeState.isDark) Color(0xFF064E3B) else Color(0xFFD1FAE5),
                    borderColor = if (ThemeState.isDark) Color(0xFF10B981).copy(alpha = 0.3f) else Color(0xFF059669).copy(alpha = 0.2f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$perfectDaysCount",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = if (ThemeState.isDark) BrutalYellow else Color(0xFF065F46)
                        )
                        Text(
                            text = "PERFECT DAYS",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.sp,
                            color = MutedGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Total Done Card (Rounded Glass Sky Blue)
                BrutalistCard(
                    modifier = Modifier.weight(1f),
                    backgroundColor = if (ThemeState.isDark) Color(0xFF1E1B4B) else Color(0xFFDBEAFE),
                    borderColor = if (ThemeState.isDark) ElectricBlue.copy(alpha = 0.3f) else Color(0xFF1E40AF).copy(alpha = 0.2f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$totalDoneInMonth",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = if (ThemeState.isDark) ElectricBlue else Color(0xFF1E40AF)
                        )
                        Text(
                            text = "TOTAL DONE",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.sp,
                            color = MutedGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // --- Search bar ---
        item {
            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite,
                shadowOffset = 4.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "SEARCH YOUR HISTORY",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = HeavyInk,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    BrutalistTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "Search journals & objectives...",
                        singleLine = true
                    )
                    
                    if (searchQuery.trim().isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        if (searchResults.isEmpty()) {
                            Text(
                                text = "No matches found.",
                                fontSize = 11.sp,
                                color = MutedGray,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = "Matches found (${searchResults.size}):",
                                fontSize = 10.sp,
                                color = MutedGray,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                searchResults.take(5).forEach { res ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(SoftGrayBg, RoundedCornerShape(8.dp))
                                            .border(1.dp, HeavyInk.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                            .clickable {
                                                viewModel.selectedDateString.value = res.dateString
                                                searchQuery = "" // clear search after click
                                            }
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(ElectricBlue.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = res.type.uppercase(),
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = HeavyInk
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = res.dateString,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = MutedGray
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = res.snippet,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = HeavyInk,
                                                maxLines = 1
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "Go to date",
                                            tint = HeavyInk,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Today's Progress progress bar card ---
        item {
            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite,
                shadowOffset = 4.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "TODAY'S PROGRESS",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = HeavyInk,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .background(SoftGrayBg, RectangleShape)
                            .border(2.dp, HeavyInk, RectangleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(todayProgressFraction)
                                .background(CoralPunch, RectangleShape)
                        )
                        Text(
                            text = "$todayRatePercent%",
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            color = if (todayProgressFraction > 0.5f) SolidWhite else HeavyInk,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }

        // --- Selected Date Details (Real-time To-Do, Habits, Journal and Mood) ---
        item {
            val moodOnSelectedDate = allMoodLogs.firstOrNull { it.dateString == selectedDate }
            val journalOnSelectedDate = allJournalLogs.firstOrNull { it.dateString == selectedDate }
            val completedHabitIds = completions.filter { it.dateString == selectedDate }.map { it.habitId }.toSet()
            val completedHabitsOnSelectedDate = habits.filter { completedHabitIds.contains(it.id) }
            val todosOnSelectedDate = allTodos.filter { it.dateString == selectedDate }

            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite,
                shadowOffset = 5.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "DAILY SUMMARY: $selectedDate",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = HeavyInk,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // 1. Mood Section
                    Text(
                        text = "Mood State",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = MutedGray,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (moodOnSelectedDate != null) {
                        val moodName = moodOnSelectedDate.mood
                        val emoji = when (moodName) {
                            "AWFUL" -> "😡"
                            "BAD" -> "😟"
                            "NEUTRAL" -> "😐"
                            "GOOD" -> "🙂"
                            "EXCELLENT" -> "🚀"
                            else -> "😐"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(SoftGrayBg, RoundedCornerShape(8.dp))
                                .border(1.dp, HeavyInk.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = emoji, fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = moodName,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = HeavyInk
                            )
                        }
                    } else {
                        Text(
                            text = "No mood logged for this day.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = HeavyInk.copy(alpha = 0.4f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Habits Section
                    Text(
                        text = "Completed Habits",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = MutedGray,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (completedHabitsOnSelectedDate.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            completedHabitsOnSelectedDate.forEach { habit ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF1B5E20).copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                        .border(1.dp, Color(0xFF34C759).copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Completed",
                                        tint = if (ThemeState.isDark) Color(0xFF81C784) else Color(0xFF2E7D32),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = habit.name,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = if (ThemeState.isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "+${habit.energyPoints} XP",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp,
                                        color = if (ThemeState.isDark) Color(0xFF81C784).copy(alpha = 0.8f) else Color(0xFF2E7D32).copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "No habits completed on this day.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = HeavyInk.copy(alpha = 0.4f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. To-Do Section with live modification
                    Text(
                        text = "Daily Objectives",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = MutedGray,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Quick To-Do input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BrutalistTextField(
                            value = quickTodoText,
                            onValueChange = { quickTodoText = it },
                            placeholder = "Add objective...",
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(ElectricBlue, RoundedCornerShape(8.dp))
                                .border(1.dp, HeavyInk, RoundedCornerShape(8.dp))
                                .clickable {
                                    if (quickTodoText.trim().isNotEmpty()) {
                                        viewModel.addTodo(quickTodoText.trim(), selectedDate)
                                        quickTodoText = ""
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Todo",
                                tint = SolidWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (todosOnSelectedDate.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            todosOnSelectedDate.forEach { todo ->
                                val itemBg = if (todo.isCompleted) {
                                    if (ThemeState.isDark) Color(0xFF0F381D) else Color(0xFFE8F5E9)
                                } else {
                                    if (ThemeState.isDark) Color(0xFF3A181C) else Color(0xFFFFEBEE)
                                }
                                val itemBorder = if (todo.isCompleted) {
                                    if (ThemeState.isDark) Color(0xFF34C759) else Color(0xFF2E7D32)
                                } else {
                                    if (ThemeState.isDark) Color(0xFFFF453A) else Color(0xFFC62828)
                                }
                                val itemText = if (todo.isCompleted) {
                                    if (ThemeState.isDark) Color(0xFF81C784) else Color(0xFF1B5E20)
                                } else {
                                    if (ThemeState.isDark) Color(0xFFE57373) else Color(0xFFB71C1C)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(color = itemBg, shape = RoundedCornerShape(8.dp))
                                        .border(width = 1.dp, color = itemBorder, shape = RoundedCornerShape(8.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .background(
                                                    color = if (todo.isCompleted) itemBorder else SolidWhite,
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .border(1.dp, HeavyInk, RoundedCornerShape(4.dp))
                                                .clickable { viewModel.toggleTodoCompletion(todo) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (todo.isCompleted) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Completed",
                                                    tint = SolidWhite,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = todo.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = itemText,
                                            textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Todo",
                                        tint = itemText.copy(alpha = 0.8f),
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { viewModel.deleteTodo(todo) }
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "No objectives for this day.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = HeavyInk.copy(alpha = 0.4f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4. Journal Section
                    Text(
                        text = "Journal Entry",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = MutedGray,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (journalOnSelectedDate != null && journalOnSelectedDate.content.trim().isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SoftGrayBg, RoundedCornerShape(8.dp))
                                .border(1.dp, HeavyInk.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = journalOnSelectedDate.content,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = HeavyInk,
                                lineHeight = 16.sp
                            )
                        }
                    } else {
                        Text(
                            text = "No journal entry written for this day.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = HeavyInk.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }

        // --- ANALYTICS Section Heading ---
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .background(ElectricBlue)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ANALYTICS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = HeavyInk
                )
            }
        }

        // --- Activity Heatmap (GitHub contributions style!) ---
        item {
            val last90Days = remember { DateUtils.getPast90Days() }
            val weekGrid = last90Days.chunked(7) // List of lists of HeatmapDay

            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite,
                shadowOffset = 4.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "ACTIVITY HEATMAP",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = HeavyInk,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "LAST 90 DAYS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = MutedGray,
                        letterSpacing = 0.5.sp
                    )
                    
                    Spacer(modifier = Modifier.height(14.dp))

                    // Horizontal Scrolling Grid of 90 boxes!
                    // Each column represents 1 week (7 days, Fri to Thu)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weekGrid.takeLast(12).forEach { week -> // display last 12 weeks nicely
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                week.forEach { day ->
                                    val completionsOnDay = completionsByDate[day.dateString] ?: emptyList()
                                    val hasCompletions = completionsOnDay.isNotEmpty()

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .background(
                                                color = if (hasCompletions) BrutalYellow else SoftGrayBg,
                                                shape = RectangleShape
                                            )
                                            .border(0.7.dp, HeavyInk, RectangleShape)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mon Tue Wed labels
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val labels = listOf("FRI", "SAT", "SUN", "MON", "TUE", "WED", "THU")
                        labels.forEach { label ->
                            Text(
                                text = label,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 8.sp,
                                color = MutedGray,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // --- Category Breakdown ---
        item {
            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite,
                shadowOffset = 4.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "CATEGORY BREAKDOWN",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = HeavyInk,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (habits.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "NO DATA YET",
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = MutedGray
                            )
                        }
                    } else {
                        val categoryCounts = habits.groupBy { it.category }.mapValues { it.value.size }
                        
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            categoryCounts.forEach { (cat, count) ->
                                val fraction = count.toFloat() / habits.size.toFloat()
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = cat,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp,
                                            color = HeavyInk
                                        )
                                        Text(
                                            text = "$count HABITS (${(fraction * 100).toInt()}%)",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            color = HeavyInk
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .background(SoftGrayBg, RectangleShape)
                                            .border(1.dp, HeavyInk, RectangleShape)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(fraction)
                                                .background(ElectricBlue, RectangleShape)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(color, RoundedCornerShape(4.dp))
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(4.dp))
        )
        Text(
            text = label,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 9.sp,
            color = HeavyInk
        )
    }
}

data class SearchResult(
    val dateString: String,
    val type: String,
    val snippet: String
)
