package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

data class ChatMessage(
    val sender: String, // "USER" or "AI"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean
)

class LifeEngineViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = LifeEngineRepository(db)
    private val prefs = application.getSharedPreferences("life_engine_prefs", Context.MODE_PRIVATE)

    // --- Database Streams ---
    val allHabits: StateFlow<List<Habit>> = repository.allHabits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCompletions: StateFlow<List<HabitCompletion>> = combine(repository.allCompletions, repository.allHabits) { completions, habits ->
        val activeIds = habits.map { it.id }.toSet()
        completions.filter { activeIds.contains(it.habitId) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMoodLogs: StateFlow<List<MoodLog>> = repository.allMoodLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allJournalLogs: StateFlow<List<JournalLog>> = repository.allJournalLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFocusSessions: StateFlow<List<FocusSession>> = repository.allFocusSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTodos: StateFlow<List<TodoItem>> = repository.allTodos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- UI States ---
    val userTimezone = MutableStateFlow("Asia/Kolkata")
    val selectedDateString = MutableStateFlow(DateUtils.getTodayDateString())
    val currentTab = MutableStateFlow("HOME") // HOME, STREAKS, CALENDAR, REMIND, AI
    val isChallengeCompleted = MutableStateFlow(false)

    // --- Dynamic Categories ---
    val categoriesFlow = MutableStateFlow<List<String>>(emptyList())

    init {
        val savedTz = prefs.getString("user_timezone", "Asia/Kolkata") ?: "Asia/Kolkata"
        userTimezone.value = savedTz
        DateUtils.currentTimeZone = java.util.TimeZone.getTimeZone(savedTz)
        selectedDateString.value = DateUtils.getTodayDateString()

        com.example.ui.theme.ThemeState.isDark = prefs.getBoolean("is_dark_mode", true)
        val savedCategories = prefs.getStringSet("categories", null)
        val defaultCats = setOf("MIND", "BODY", "WORK", "SOUL", "ROUTINE")
        // Force the fresh curated set for premium compactness, while allowing future additions
        prefs.edit().putStringSet("categories", defaultCats).apply()
        categoriesFlow.value = defaultCats.toList().sorted()
        viewModelScope.launch {
            selectedDateString.collect { date ->
                loadChallengeStateForDate(date)
            }
        }
    }

    fun toggleDarkMode() {
        val newVal = !com.example.ui.theme.ThemeState.isDark
        com.example.ui.theme.ThemeState.isDark = newVal
        prefs.edit().putBoolean("is_dark_mode", newVal).apply()
    }

    fun updateTimezone(tzId: String) {
        prefs.edit().putString("user_timezone", tzId).apply()
        userTimezone.value = tzId
        DateUtils.currentTimeZone = java.util.TimeZone.getTimeZone(tzId)
        selectedDateString.value = DateUtils.getTodayDateString()
    }

    fun addCategory(categoryName: String) {
        val trimmed = categoryName.trim().uppercase()
        if (trimmed.isNotEmpty() && !categoriesFlow.value.contains(trimmed)) {
            val newList = categoriesFlow.value + trimmed
            categoriesFlow.value = newList.sorted()
            prefs.edit().putStringSet("categories", newList.toSet()).apply()
        }
    }

    private fun loadChallengeStateForDate(dateString: String) {
        isChallengeCompleted.value = prefs.getBoolean("challenge_completed_$dateString", false)
    }

    fun toggleChallengeCompleted() {
        val date = selectedDateString.value
        val currentVal = isChallengeCompleted.value
        val newVal = !currentVal
        isChallengeCompleted.value = newVal
        prefs.edit().putBoolean("challenge_completed_$date", newVal).apply()
        
        if (newVal) {
            val guide = DailyGuideEngine.getDailyGuide(getApplication(), allHabits.value)
            NotificationHelper.sendChallengeCompletedNotification(getApplication(), guide.challenge)
        }
    }

    // --- Focus Timer (Pomodoro) States ---
    val timerDurationSeconds = MutableStateFlow(25 * 60)
    val timerRemainingSeconds = MutableStateFlow(25 * 60)
    val isTimerRunning = MutableStateFlow(false)
    val timerType = MutableStateFlow("FOCUS") // FOCUS or BREAK
    private var timerJob: Job? = null

    // --- AI Chat States ---
    val aiChatHistory = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = "AI",
                text = "LIFE ENGINE ONLINE.\nI AM YOUR AI PRODUCTIVITY COACH. SYSTEM READY TO ACCELERATE."
            )
        )
    )
    val isAiLoading = MutableStateFlow(false)

    // --- Challenge Templates Definition ---
    val challengeTemplates = listOf(
        ChallengeTemplate(
            id = "challenge_21",
            name = "21-Day Habit-Changing Challenge",
            durationDays = 21,
            description = "Build a strong daily discipline foundation. Perfect for beginners to install standard healthy patterns.",
            requiredHabits = listOf(
                "Gratitude Journaling" to "SOUL",
                "Drink 3L Water" to "BODY",
                "Read 10 minutes" to "MIND"
            ),
            order = 1
        ),
        ChallengeTemplate(
            id = "challenge_30",
            name = "30-Day Self-Improvement Challenge",
            durationDays = 30,
            description = "Accelerate your physical output and intellectual focus. A deeper dive into robust personal development.",
            requiredHabits = listOf(
                "Gratitude Journaling" to "SOUL",
                "Drink 3L Water" to "BODY",
                "Read 10 minutes" to "MIND",
                "Exercise 30 mins" to "BODY",
                "No sugary drinks" to "BODY"
            ),
            order = 2
        ),
        ChallengeTemplate(
            id = "challenge_75",
            name = "75-Day Hard Challenge",
            durationDays = 75,
            description = "A grueling test of mental fortitude. Two separate workouts daily, strict diet adherence, no cheat days.",
            requiredHabits = listOf(
                "Gratitude Journaling" to "SOUL",
                "Drink 3L Water" to "BODY",
                "Read 10 minutes" to "MIND",
                "Exercise 30 mins" to "BODY",
                "No sugary drinks" to "BODY",
                "Two 45-min workouts" to "BODY",
                "Follow a strict diet" to "BODY",
                "Take progress photo" to "SOUL"
            ),
            order = 3
        ),
        ChallengeTemplate(
            id = "challenge_90",
            name = "90-Day Self-Improvement Challenge",
            durationDays = 90,
            description = "The ultimate lifetime calibration. Optimize everything from sleep schedules to deep cognitive focus flows.",
            requiredHabits = listOf(
                "Gratitude Journaling" to "SOUL",
                "Drink 3L Water" to "BODY",
                "Read 10 minutes" to "MIND",
                "Exercise 30 mins" to "BODY",
                "No sugary drinks" to "BODY",
                "Two 45-min workouts" to "BODY",
                "Follow a strict diet" to "BODY",
                "Take progress photo" to "SOUL",
                "Wake up at 5 AM" to "ROUTINE",
                "Plan the next day" to "WORK"
            ),
            order = 4
        )
    )

    // --- Challenge States ---
    val activeChallengeId = MutableStateFlow<String?>(prefs.getString("active_challenge_id", null))
    val activeChallengeDay = MutableStateFlow<Int>(prefs.getInt("active_challenge_day", 1))
    val completedChallengeIds = MutableStateFlow<Set<String>>(prefs.getStringSet("completed_challenge_ids", emptySet()) ?: emptySet())
    val bonusXpState = MutableStateFlow(prefs.getInt("extra_bonus_xp", 0))

    // --- Gamification Logic (XP & Levels) ---
    val userXp: StateFlow<Int> = combine(allHabits, allCompletions, allFocusSessions, isChallengeCompleted, bonusXpState) { habits, completions, focusSessions, challengeDone, bonusXp ->
        val completedHabitMap = habits.associateBy { it.id }
        val completionsXp = completions.sumOf { completedHabitMap[it.habitId]?.energyPoints ?: 0 }
        val focusXp = focusSessions.size * 25 // 25 XP per focus session completed!
        val challengeXp = if (challengeDone) 15 else 0
        completionsXp + focusXp + challengeXp + bonusXp
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val userLevel: StateFlow<Int> = userXp.map { xp ->
        getLevelForXp(xp)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val levelProgress: StateFlow<Float> = userXp.map { xp ->
        getProgressToNextLevel(xp)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0f)

    private fun getLevelForXp(xp: Int): Int {
        var level = 1
        var xpRequiredForNext = 100
        var accumulatedXp = 0
        while (xp >= accumulatedXp + xpRequiredForNext) {
            accumulatedXp += xpRequiredForNext
            level++
            xpRequiredForNext += 100 // linear increase: each level requires 100 more than the last
        }
        return level
    }

    private fun getProgressToNextLevel(xp: Int): Float {
        var level = 1
        var xpRequiredForNext = 100
        var accumulatedXp = 0
        while (xp >= accumulatedXp + xpRequiredForNext) {
            accumulatedXp += xpRequiredForNext
            level++
            xpRequiredForNext += 100
        }
        val xpInCurrentLevel = xp - accumulatedXp
        return xpInCurrentLevel.toFloat() / xpRequiredForNext.toFloat()
    }

    // --- Challenge Live Progress State ---
    val isActiveChallengeDayCompleted: StateFlow<Boolean> = combine(
        activeChallengeId,
        allHabits,
        allCompletions,
        selectedDateString
    ) { activeId, habits, completions, selectedDate ->
        if (activeId == null) return@combine false
        val challenge = challengeTemplates.find { it.id == activeId } ?: return@combine false
        
        val requiredHabitNames = challenge.requiredHabits.map { it.first.uppercase() }.toSet()
        val challengeHabitsInDb = habits.filter { requiredHabitNames.contains(it.name.uppercase()) }
        
        if (challengeHabitsInDb.isEmpty()) return@combine false
        
        val completedHabitIds = completions
            .filter { it.dateString == selectedDate }
            .map { it.habitId }
            .toSet()
            
        challenge.requiredHabits.all { req ->
            val dbHabit = challengeHabitsInDb.find { it.name.uppercase() == req.first.uppercase() }
            dbHabit != null && completedHabitIds.contains(dbHabit.id)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun activateChallenge(challengeId: String) {
        val challenge = challengeTemplates.find { it.id == challengeId } ?: return
        
        activeChallengeId.value = challengeId
        activeChallengeDay.value = 1
        
        prefs.edit()
            .putString("active_challenge_id", challengeId)
            .putInt("active_challenge_day", 1)
            .apply()
            
        // Automatically inject missing habits for this challenge
        viewModelScope.launch {
            challenge.requiredHabits.forEach { (habitName, category) ->
                val alreadyExists = allHabits.value.any { it.name.uppercase() == habitName.uppercase() }
                if (!alreadyExists) {
                    addHabit(habitName, category)
                }
            }
        }
    }

    fun completeActiveChallengeDay() {
        val activeId = activeChallengeId.value ?: return
        val challenge = challengeTemplates.find { it.id == activeId } ?: return
        val currentDay = activeChallengeDay.value
        
        if (currentDay < challenge.durationDays) {
            val nextDay = currentDay + 1
            activeChallengeDay.value = nextDay
            prefs.edit().putInt("active_challenge_day", nextDay).apply()
            
            // Give +30 XP bonus for completing the day
            val newBonusXp = bonusXpState.value + 30
            bonusXpState.value = newBonusXp
            prefs.edit().putInt("extra_bonus_xp", newBonusXp).apply()
        } else {
            // Challenge completed!
            val updatedCompleted = completedChallengeIds.value + activeId
            completedChallengeIds.value = updatedCompleted
            activeChallengeId.value = null
            activeChallengeDay.value = 1
            
            prefs.edit()
                .putStringSet("completed_challenge_ids", updatedCompleted)
                .remove("active_challenge_id")
                .putInt("active_challenge_day", 1)
                .apply()
                
            // Give +200 XP completion bonus
            val newBonusXp = bonusXpState.value + 200
            bonusXpState.value = newBonusXp
            prefs.edit().putInt("extra_bonus_xp", newBonusXp).apply()
        }
    }

    fun quitActiveChallenge() {
        activeChallengeId.value = null
        activeChallengeDay.value = 1
        prefs.edit()
            .remove("active_challenge_id")
            .putInt("active_challenge_day", 1)
            .apply()
    }

    fun isChallengeUnlocked(challenge: ChallengeTemplate): Boolean {
        if (challenge.order == 1) return true
        val prevChallenge = challengeTemplates.find { it.order == challenge.order - 1 } ?: return false
        return completedChallengeIds.value.contains(prevChallenge.id)
    }

    // --- Achievements ---
    val achievementsList: StateFlow<List<Achievement>> = combine(allHabits, allCompletions, allFocusSessions, userLevel) { habits, completions, focusSessions, level ->
        listOf(
            Achievement(
                id = "initiation",
                title = "INITIATION PROTOCOL",
                description = "Complete your first habit protocol.",
                icon = "🎯",
                isUnlocked = completions.isNotEmpty()
            ),
            Achievement(
                id = "consistency_3",
                title = "STREAK SPARK",
                description = "Achieve a 3-day active streak on any habit.",
                icon = "🔥",
                isUnlocked = habits.any { it.streak >= 3 }
            ),
            Achievement(
                id = "streak_master",
                title = "STREAK TITAN",
                description = "Reach a 7-day active streak on any habit.",
                icon = "👑",
                isUnlocked = habits.any { it.streak >= 7 }
            ),
            Achievement(
                id = "focus_run",
                title = "FOCUS SYSTEM ALPHA",
                description = "Log your first Pomodoro focus block.",
                icon = "⏱️",
                isUnlocked = focusSessions.isNotEmpty()
            ),
            Achievement(
                id = "level_three",
                title = "LEVEL THREE ASCENT",
                description = "Level up to Level 3 through disciplined habits.",
                icon = "🚀",
                isUnlocked = level >= 3
            ),
            Achievement(
                id = "category_architect",
                title = "CATEGORY ARCHITECT",
                description = "Expand your habit protocols beyond standard systems.",
                icon = "🛠️",
                isUnlocked = categoriesFlow.value.size > 5
            )
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Dynamic Unlockable Visual Themes ---
    val activeTheme = MutableStateFlow(prefs.getString("selected_theme", "YELLOW") ?: "YELLOW")

    fun selectTheme(themeName: String) {
        if (canUnlockTheme(themeName)) {
            activeTheme.value = themeName
            prefs.edit().putString("selected_theme", themeName).apply()
        }
    }

    fun canUnlockTheme(themeName: String): Boolean {
        val level = getLevelForXp(userXp.value)
        return when (themeName) {
            "YELLOW" -> true
            "BLUE" -> level >= 2
            "CYBERPUNK_ORANGE" -> level >= 4
            "RAGING_RED" -> level >= 6 || achievementsList.value.any { it.id == "streak_master" && it.isUnlocked }
            else -> false
        }
    }

    // --- Current Day Metrics (Derived) ---
    val currentDayEnergyEarned: StateFlow<Int> = combine(allHabits, allCompletions, selectedDateString) { habits, completions, selectedDate ->
        val completedHabitIds = completions
            .filter { it.dateString == selectedDate }
            .map { it.habitId }
            .toSet()
        
        habits.filter { completedHabitIds.contains(it.id) }.sumOf { it.energyPoints }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val currentDayTotalEnergyTarget: StateFlow<Int> = allHabits.map { habits ->
        habits.sumOf { it.energyPoints }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 35) // Default to 35 if empty

    // --- Database Operations ---
    fun addHabit(
        name: String,
        category: String,
        energyPoints: Int = 10,
        isMorningRoutine: Boolean = false,
        isNightRoutine: Boolean = false
    ) {
        viewModelScope.launch {
            repository.insertHabit(
                Habit(
                    name = name.uppercase(),
                    category = category.uppercase(),
                    energyPoints = energyPoints,
                    isMorningRoutine = false, // Deprecated morning run feature
                    isNightRoutine = false    // Deprecated night run feature
                )
            )
        }
    }

    fun toggleHabitCompletion(habitId: Int) {
        viewModelScope.launch {
            val habit = allHabits.value.firstOrNull { it.id == habitId }
            val completedBefore = allCompletions.value.any { it.habitId == habitId && it.dateString == selectedDateString.value }
            
            repository.toggleHabitCompletion(habitId, selectedDateString.value)
            
            if (habit != null && !completedBefore) {
                NotificationHelper.sendHabitCompletedNotification(getApplication(), habit.name, habit.streak + 1)
            }
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                db.clearAllTables()
            }
            prefs.edit().clear().apply()
            val defaultCats = setOf("MIND", "BODY", "WORK", "SOUL", "ROUTINE")
            prefs.edit().putStringSet("categories", defaultCats).apply()
            categoriesFlow.value = defaultCats.toList().sorted()
            activeTheme.value = "YELLOW"
            com.example.ui.theme.ThemeState.isDark = true
            aiCoachAnalysis.value = null
            activeChallengeId.value = null
            activeChallengeDay.value = 1
            completedChallengeIds.value = emptySet()
            bonusXpState.value = 0
            aiChatHistory.value = listOf(
                ChatMessage(
                    sender = "AI",
                    text = "LIFE ENGINE ONLINE.\nI AM YOUR AI PRODUCTIVITY COACH. SYSTEM READY TO ACCELERATE."
                )
            )
        }
    }

    fun logMood(mood: String, note: String = "") {
        viewModelScope.launch {
            try {
                repository.insertMoodLog(
                    MoodLog(
                        dateString = selectedDateString.value,
                        mood = mood,
                        note = note
                    )
                )
                Toast.makeText(getApplication(), "🎭 STATE EMOTE LOGGED: $mood", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("LifeEngineViewModel", "Error logging mood", e)
                Toast.makeText(getApplication(), "⚠️ COULD NOT LOG MOOD STATE", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun saveJournal(content: String) {
        viewModelScope.launch {
            if (content.trim().isEmpty()) {
                Toast.makeText(getApplication(), "⚠️ CANNOT COMMIT AN EMPTY JOURNAL ENTRY", Toast.LENGTH_SHORT).show()
                return@launch
            }
            try {
                repository.insertJournalLog(
                    JournalLog(
                        dateString = selectedDateString.value,
                        content = content
                    )
                )
                Toast.makeText(getApplication(), "📝 JOURNAL TRANSMISSION RECORDED!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("LifeEngineViewModel", "Error saving journal", e)
                Toast.makeText(getApplication(), "⚠️ JOURNAL TRANSMISSION FAILED", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun addTodo(title: String, dateString: String = selectedDateString.value) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch {
            try {
                repository.insertTodo(
                    TodoItem(
                        title = title,
                        isCompleted = false,
                        dateString = dateString
                    )
                )
                NotificationHelper.sendTaskAddedNotification(getApplication(), title)
                Toast.makeText(getApplication(), "🎯 OBJECTIVE DEPLOYED: $title", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("LifeEngineViewModel", "Error adding todo", e)
                Toast.makeText(getApplication(), "⚠️ COULD NOT DEPLOY OBJECTIVE", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun toggleTodoCompletion(todo: TodoItem) {
        viewModelScope.launch {
            try {
                val newStatus = !todo.isCompleted
                repository.updateTodo(todo.copy(isCompleted = newStatus))
                val message = if (newStatus) "✅ OBJECTIVE ACCOMPLISHED! 🔥" else "⚡ OBJECTIVE REOPENED"
                Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("LifeEngineViewModel", "Error toggling todo", e)
            }
        }
    }

    fun deleteTodo(todo: TodoItem) {
        viewModelScope.launch {
            try {
                repository.deleteTodo(todo)
                Toast.makeText(getApplication(), "🗑️ OBJECTIVE REMOVED", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("LifeEngineViewModel", "Error deleting todo", e)
            }
        }
    }

    // --- Focus Timer Operations ---
    fun startTimer() {
        if (isTimerRunning.value) return
        isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            while (timerRemainingSeconds.value > 0) {
                delay(1000)
                timerRemainingSeconds.value--
            }
            onTimerComplete()
        }
    }

    fun pauseTimer() {
        isTimerRunning.value = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        pauseTimer()
        timerRemainingSeconds.value = timerDurationSeconds.value
    }

    fun setTimerType(type: String) {
        pauseTimer()
        timerType.value = type
        val duration = if (type == "FOCUS") 25 * 60 else 5 * 60
        timerDurationSeconds.value = duration
        timerRemainingSeconds.value = duration
    }

    private suspend fun onTimerComplete() {
        isTimerRunning.value = false
        val durationMin = timerDurationSeconds.value / 60
        if (timerType.value == "FOCUS") {
            repository.insertFocusSession(
                FocusSession(
                    durationMinutes = durationMin,
                    habitId = null
                )
            )
            // Auto switch to break
            setTimerType("BREAK")
        } else {
            // Auto switch to focus
            setTimerType("FOCUS")
        }
    }

    // --- AI Operations ---
    fun sendChatMessage(text: String) {
        if (text.isBlank() || isAiLoading.value) return
        val userMsg = ChatMessage(sender = "USER", text = text)
        aiChatHistory.value = aiChatHistory.value + userMsg
        isAiLoading.value = true

        viewModelScope.launch {
            val habitsText = allHabits.value.joinToString { "${it.name} (Category: ${it.category}, Streak: ${it.streak}, Best: ${it.bestStreak})" }
            val completionsCount = allCompletions.value.size
            val moodsText = allMoodLogs.value.take(5).joinToString { "${it.dateString}: ${it.mood}" }
            val journalsText = allJournalLogs.value.take(3).joinToString { "${it.dateString}: ${it.content.take(50)}" }

            val systemInstruction = """
                You are 'LIFE ENGINE AI', an ultra-motivating, hyper-focused Brutalist Productivity Coach and general-purpose Assistant. 
                You respond with intense punchy energy, bold words, and absolute clarity.
                No unrequested corporate fluff. Short, actionable sentences.
                
                USER'S SYSTEM METRICS:
                - Active Habits: [$habitsText]
                - Total Completed Sessions: $completionsCount
                - Recent Mood Logs: [$moodsText]
                - Recent Journal Entries: [$journalsText]
                
                CORE INSTRUCTIONS:
                1. Always refer to the User's System Metrics if they ask about their progress, habits, consistency, or what to do next. Provide actionable, specific feedback.
                2. Be extremely motivational, direct, and focused on helping them crush their goals.
                3. OUTSIDE CONTEXT REQUESTS: You are fully capable of helping with tasks outside productivity (e.g. general knowledge, writing, coding, science, cooking, math, trivia, or any other query). If the user asks a question outside of their habit registry, help them completely, accurately, and enthusiastically with your signature high-velocity and clear style. Never restrict yourself to just productivity; you are their personal all-powerful AI partner!
            """.trimIndent()

            val response = GeminiClient.generateResponse(text, systemInstruction)
            aiChatHistory.value = aiChatHistory.value + ChatMessage(sender = "AI", text = response)
            isAiLoading.value = false
        }
    }

    fun triggerAiQuickAction(actionType: String) {
        val prompt = when (actionType) {
            "MOTIVATE" -> "Give me an intense, brutalist, high-energy 2-sentence motivational quote to crush my habits today. Fire me up!"
            "IMPROVE" -> {
                val habitsSummary = allHabits.value.joinToString { "${it.name} (${it.category})" }
                "Based on my active habits [$habitsSummary], suggest 1 highly effective micro-habit to optimize my morning or evening routine. Keep it to 2 direct sentences."
            }
            "ANALYZE" -> {
                val habitsSummary = allHabits.value.joinToString { "${it.name} (Streak: ${it.streak}, Best: ${it.bestStreak})" }
                "Analyze my current streak standing: [$habitsSummary]. What is my critical path to consistency? Give 2 compact, high-velocity bullet points."
            }
            "ROUTINES" -> "Recommend a 3-step morning ritual for extreme mental focus. Speak with brutalist energy."
            "SUGGEST_HABITS" -> {
                val habitsText = allHabits.value.joinToString { "${it.name} (Category: ${it.category}, Streak: ${it.streak})" }
                val moodsText = allMoodLogs.value.take(7).joinToString { "${it.dateString}: ${it.mood}" }
                val journalsText = allJournalLogs.value.take(5).joinToString { "${it.dateString}: ${it.content.take(60)}" }
                
                """
                Perform an in-depth clinical analysis on my Life Engine metrics.
                - Active habits: [$habitsText]
                - Mood history: [$moodsText]
                - Journal reflections: [$journalsText]
                
                Provide 2 highly specific, hyper-personalized micro-adjustments to optimize my habits (e.g. adjust frequency, category, or timing) and 1 brand-new habits that perfectly align with my current mood spectrum and goals. Use bold Brutalist formatting and keep your advice concise, sharp, and highly motivating.
                """.trimIndent()
            }
            "WEEKLY_SUMMARY" -> {
                val habitsText = allHabits.value.joinToString { "${it.name} (Category: ${it.category}, Streak: ${it.streak}, Best Streak: ${it.bestStreak})" }
                val completionsCount = allCompletions.value.size
                val moodsText = allMoodLogs.value.take(7).joinToString { "${it.mood}" }
                val focusCount = allFocusSessions.value.size
                
                """
                Generate a highly structured WEEKLY PROTOCOL ANALYSIS summary.
                Metrics parsed:
                - Active Habit Registry: [$habitsText]
                - Total Completions: $completionsCount
                - Mood Spectrum Samples: [$moodsText]
                - Pomodoro Focus Sessions: $focusCount
                
                Summarize my achievements this week, outline current streak milestones, evaluate mood correlations with focus, and deliver an AI-driven weekly score with key growth directives. Speak with extreme brutalist authority.
                """.trimIndent()
            }
            else -> "Help me plan my day."
        }
        sendChatMessage(prompt)
    }

    fun clearChat() {
        aiChatHistory.value = listOf(
            ChatMessage(
                sender = "AI",
                text = "LIFE ENGINE RESET. COACHING MATRIX FULLY ONLINE. READY FOR PROTOCOLS."
            )
        )
    }

    val aiCoachAnalysis = MutableStateFlow<String?>(prefs.getString("ai_coach_analysis", null))
    val isAnalyzingCoach = MutableStateFlow(false)

    fun analyzeHabitsWithCoach() {
        if (isAnalyzingCoach.value) return
        isAnalyzingCoach.value = true
        viewModelScope.launch {
            try {
                val habitsText = allHabits.value.joinToString { 
                    "${it.name} (Category: ${it.category}, Current Streak: ${it.streak}, Best Streak: ${it.bestStreak}, XP worth: ${it.energyPoints})" 
                }
                val totalCompletionsCount = allCompletions.value.size
                val level = userLevel.value
                val xp = userXp.value
                val focusCount = allFocusSessions.value.size

                val systemInstruction = """
                    You are 'LIFE ENGINE AI COACH', an elite, high-velocity productivity counselor and brutalist performance strategist.
                    Your goal is to perform a deep analysis of the user's active habit registry, current consistency, streaks, and overall mental metrics.
                    Provide a highly motivating, professional, and compact analysis with specific, actionable suggestions for improvement and motivational tips.
                    Keep your tone intense, direct, authoritative, and focused on self-mastery. Do not use generic filler words. Use clear bold headings.
                """.trimIndent()

                val prompt = """
                    Analyze my performance metrics and generate my customized COACH PROTOCOL ANALYSIS:
                    
                    USER PERFORMANCE METRICS:
                    - Active Habit Registry: [$habitsText]
                    - Total Session Ticks (Completions): $totalCompletionsCount
                    - Current Level: ${level} (Total XP accumulated: ${xp})
                    - Pomodoro Focus Sessions Completed: ${focusCount}
                    
                    Please structure your analysis into exactly 3 clear parts:
                    1. 🔋 SYSTEM STATE DIAGNOSIS: An evaluation of my current registry and streak metrics.
                    2. 📈 STRATEGIC DIRECTIVES: 2 highly specific, actionable micro-adjustments or habit ideas to optimize my efficiency and climb levels faster.
                    3. ⚡ HYPER-DRIVE MOTIVATION: A short, fiery, brutalist motivational quote or advice to push past resistance.
                    
                    Be concise, direct, and powerful.
                """.trimIndent()

                val response = GeminiClient.generateResponse(prompt, systemInstruction)
                aiCoachAnalysis.value = response
                prefs.edit().putString("ai_coach_analysis", response).apply()
            } catch (e: Exception) {
                Log.e("LifeEngineViewModel", "Error in AI coach analysis", e)
            } finally {
                isAnalyzingCoach.value = false
            }
        }
    }
}

class LifeEngineViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LifeEngineViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LifeEngineViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
