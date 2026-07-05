package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LifeEngineViewModel
import com.example.ui.components.BrutalistCard
import com.example.ui.components.BrutalistButton
import com.example.ui.components.BrutalistTextField
import com.example.ui.theme.*

@Composable
fun RemindScreen(viewModel: LifeEngineViewModel) {
    val habits by viewModel.allHabits.collectAsState()
    val completions by viewModel.allCompletions.collectAsState()
    val selectedDate by viewModel.selectedDateString.collectAsState()
    
    // Journal, Mood and To-Do States
    val allMoodLogs by viewModel.allMoodLogs.collectAsState()
    val allJournalLogs by viewModel.allJournalLogs.collectAsState()
    val allTodos by viewModel.allTodos.collectAsState()

    val moodToday = allMoodLogs.firstOrNull { it.dateString == selectedDate }?.mood ?: "NEUTRAL"
    val journalToday = allJournalLogs.firstOrNull { it.dateString == selectedDate }?.content ?: ""

    var journalInput by remember(selectedDate, journalToday) { mutableStateOf(journalToday) }
    var newTodoText by remember { mutableStateOf("") }

    val todosToday = remember(allTodos, selectedDate) {
        allTodos.filter { it.dateString == selectedDate }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RetroCream)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 100.dp, top = 8.dp)
    ) {
        // --- Header Section ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "OASIS SANCTUARY",
                    style = MaterialTheme.typography.displayMedium,
                    color = HeavyInk
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(16.dp)
                            .background(HeavyInk)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "REFLECT, DIARIZE, AND DEPLOY DAILY OBJECTIVES.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = HeavyInk.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // --- Section 1: TODO LIST ---
        item {
            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite,
                shadowOffset = 5.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = "Oasis Todo",
                            tint = HeavyInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ACTIVE SANCTUARY OBJECTIVES",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = HeavyInk,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Input Row to Add To-Do
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BrutalistTextField(
                            value = newTodoText,
                            onValueChange = { newTodoText = it },
                            placeholder = "INPUT NEW PROTOCOL OBJECTIVE...",
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(ElectricBlue, RoundedCornerShape(12.dp))
                                .border(1.dp, HeavyInk, RoundedCornerShape(12.dp))
                                .clickable {
                                    if (newTodoText.trim().isNotEmpty()) {
                                        viewModel.addTodo(newTodoText.trim())
                                        newTodoText = ""
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Todo",
                                tint = SolidWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Todos List
                    if (todosToday.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SoftGrayBg, RoundedCornerShape(12.dp))
                                .border(1.dp, HeavyInk.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                        Text(
                            text = "No objectives added for today.\nAdd a new objective above to get started!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = HeavyInk.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            todosToday.forEach { todo ->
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
                                        .background(color = itemBg, shape = RoundedCornerShape(12.dp))
                                        .border(width = 1.dp, color = itemBorder, shape = RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        // Custom Brutalist Checkbox
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(
                                                    color = if (todo.isCompleted) itemBorder else SolidWhite,
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = HeavyInk,
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .clickable { viewModel.toggleTodoCompletion(todo) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (todo.isCompleted) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Completed",
                                                    tint = SolidWhite,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Text(
                                            text = todo.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = itemText,
                                            textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Todo",
                                        tint = itemText.copy(alpha = 0.8f),
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { viewModel.deleteTodo(todo) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Section 2: MOOD TRACKER ---
        item {
            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite,
                shadowOffset = 4.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "DAILY STATE EMOTE TRANSMISSION",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = HeavyInk,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "HOW IS YOUR STATE TODAY? EMOTE RATING:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = HeavyInk.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val moodOptions = listOf(
                            MoodOption("AWFUL", "😡", Color(0xFFFF5D73)),
                            MoodOption("BAD", "😟", Color(0xFF64748B)),
                            MoodOption("NEUTRAL", "😐", Color(0xFFE2E8F0)),
                            MoodOption("GOOD", "🙂", Color(0xFFFBBF24)),
                            MoodOption("EXCELLENT", "🚀", BrutalYellow)
                        )

                        moodOptions.forEach { option ->
                            val isSelected = moodToday == option.name
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.logMood(option.name) }
                                    .background(if (isSelected) option.selectedColor.copy(alpha = 0.15f) else Color.Transparent, RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isSelected) 1.dp else 0.dp,
                                        color = if (isSelected) option.selectedColor else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = option.emoji,
                                    fontSize = 24.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = option.name,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 8.sp,
                                    color = if (isSelected) option.selectedColor else MutedGray
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Section 3: DAILY NOTE / JOURNAL ---
        item {
            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite,
                shadowOffset = 4.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "DAILY TRANSMISSION / JOURNAL",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = HeavyInk,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    BrutalistTextField(
                        value = journalInput,
                        onValueChange = { journalInput = it },
                        placeholder = "ENTER PROTOCOL LOGS AND REFLECTIONS HERE...",
                        singleLine = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    BrutalistButton(
                        text = "COMMIT LOGS",
                        onClick = { viewModel.saveJournal(journalInput) },
                        backgroundColor = HeavyInk,
                        textColor = SolidWhite
                    )
                }
            }
        }
    }
}

data class MoodOption(
    val name: String,
    val emoji: String,
    val selectedColor: Color
)
