package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String = "MIND", // MIND, BODY, WORK, SOUL, Routine
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val energyPoints: Int = 10, // Energy gained when completed
    val targetDaysPerWeek: Int = 7,
    val isMorningRoutine: Boolean = false,
    val isNightRoutine: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val archived: Boolean = false
)

@Entity(tableName = "habit_completions")
data class HabitCompletion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val habitId: Int,
    val dateString: String, // yyyy-MM-dd
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "mood_logs")
data class MoodLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateString: String, // yyyy-MM-dd
    val mood: String, // EXCELLENT, GOOD, NEUTRAL, BAD, AWFUL
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal_logs")
data class JournalLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateString: String, // yyyy-MM-dd
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val habitId: Int? = null
)

@Entity(tableName = "todos")
data class TodoItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val isCompleted: Boolean = false,
    val dateString: String, // yyyy-MM-dd
    val timestamp: Long = System.currentTimeMillis()
)

data class ChallengeTemplate(
    val id: String,
    val name: String,
    val durationDays: Int,
    val description: String,
    val requiredHabits: List<Pair<String, String>>, // list of (habitName, category) pairs
    val order: Int
)


