package com.example.data

import kotlinx.coroutines.flow.Flow

class LifeEngineRepository(private val db: AppDatabase) {
    private val habitDao = db.habitDao()
    private val completionDao = db.habitCompletionDao()
    private val moodLogDao = db.moodLogDao()
    private val journalLogDao = db.journalLogDao()
    private val focusSessionDao = db.focusSessionDao()
    private val todoDao = db.todoDao()

    val allHabits: Flow<List<Habit>> = habitDao.getAllHabits()
    val allCompletions: Flow<List<HabitCompletion>> = completionDao.getAllCompletions()
    val allMoodLogs: Flow<List<MoodLog>> = moodLogDao.getAllMoodLogs()
    val allJournalLogs: Flow<List<JournalLog>> = journalLogDao.getAllJournalLogs()
    val allFocusSessions: Flow<List<FocusSession>> = focusSessionDao.getAllFocusSessions()
    val allTodos: Flow<List<TodoItem>> = todoDao.getAllTodos()

    fun getTodosForDate(dateString: String): Flow<List<TodoItem>> =
        todoDao.getTodosForDate(dateString)

    fun getCompletionsForDate(dateString: String): Flow<List<HabitCompletion>> =
        completionDao.getCompletionsForDate(dateString)

    fun getMoodLogForDate(dateString: String): Flow<MoodLog?> =
        moodLogDao.getMoodLogForDate(dateString)

    fun getJournalLogForDate(dateString: String): Flow<JournalLog?> =
        journalLogDao.getJournalLogForDate(dateString)

    suspend fun insertHabit(habit: Habit) {
        val habitId = habitDao.insertHabit(habit)
        recalculateStreak(habitId.toInt())
    }

    suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit)
        recalculateStreak(habit.id)
    }

    suspend fun deleteHabit(habit: Habit) {
        habitDao.deleteHabit(habit)
        completionDao.deleteAllCompletionsForHabit(habit.id)
    }

    suspend fun toggleHabitCompletion(habitId: Int, dateString: String) {
        val completions = completionDao.getCompletionsByHabitId(habitId)
        val alreadyCompleted = completions.any { it.dateString == dateString }

        if (alreadyCompleted) {
            completionDao.deleteCompletion(habitId, dateString)
        } else {
            completionDao.insertCompletion(HabitCompletion(habitId = habitId, dateString = dateString))
        }

        recalculateStreak(habitId)
    }

    suspend fun recalculateStreak(habitId: Int) {
        val habit = habitDao.getHabitById(habitId) ?: return
        val completions = completionDao.getCompletionsByHabitId(habitId)
        val completedDates = completions.map { it.dateString }.toSet()

        var currentStreak = 0
        val todayStr = DateUtils.getTodayDateString()
        val yesterdayStr = DateUtils.getDateStringWithOffset(-1)

        val startsToday = completedDates.contains(todayStr)
        val startsYesterday = completedDates.contains(yesterdayStr)

        if (startsToday || startsYesterday) {
            var checkOffset = if (startsToday) 0 else -1
            while (true) {
                val checkDate = DateUtils.getDateStringWithOffset(checkOffset)
                if (completedDates.contains(checkDate)) {
                    currentStreak++
                    checkOffset--
                } else {
                    break
                }
            }
        }

        val bestStreak = maxOf(habit.bestStreak, currentStreak)
        val updatedHabit = habit.copy(streak = currentStreak, bestStreak = bestStreak)
        habitDao.updateHabit(updatedHabit)
    }

    suspend fun insertMoodLog(moodLog: MoodLog) {
        val existing = moodLogDao.getMoodLogForDateNonFlow(moodLog.dateString)
        if (existing != null) {
            moodLogDao.updateMoodLog(moodLog.copy(id = existing.id, timestamp = System.currentTimeMillis()))
        } else {
            moodLogDao.insertMoodLog(moodLog)
        }
    }

    suspend fun insertJournalLog(journalLog: JournalLog) {
        val existing = journalLogDao.getJournalLogForDateNonFlow(journalLog.dateString)
        if (existing != null) {
            journalLogDao.updateJournalLog(journalLog.copy(id = existing.id, timestamp = System.currentTimeMillis()))
        } else {
            journalLogDao.insertJournalLog(journalLog)
        }
    }
    suspend fun insertFocusSession(session: FocusSession) = focusSessionDao.insertFocusSession(session)
    suspend fun insertTodo(todo: TodoItem) = todoDao.insertTodo(todo)
    suspend fun updateTodo(todo: TodoItem) = todoDao.updateTodo(todo)
    suspend fun deleteTodo(todo: TodoItem) = todoDao.deleteTodo(todo)
}
