package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE archived = 0 ORDER BY id DESC")
    fun getAllHabits(): Flow<List<Habit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit): Long

    @Update
    suspend fun updateHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: Int): Habit?
}

@Dao
interface HabitCompletionDao {
    @Query("SELECT * FROM habit_completions ORDER BY timestamp DESC")
    fun getAllCompletions(): Flow<List<HabitCompletion>>

    @Query("SELECT * FROM habit_completions WHERE dateString = :dateString")
    fun getCompletionsForDate(dateString: String): Flow<List<HabitCompletion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: HabitCompletion)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND dateString = :dateString")
    suspend fun deleteCompletion(habitId: Int, dateString: String)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId")
    suspend fun deleteAllCompletionsForHabit(habitId: Int)

    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId")
    suspend fun getCompletionsByHabitId(habitId: Int): List<HabitCompletion>
}

@Dao
interface MoodLogDao {
    @Query("SELECT * FROM mood_logs ORDER BY timestamp DESC")
    fun getAllMoodLogs(): Flow<List<MoodLog>>

    @Query("SELECT * FROM mood_logs WHERE dateString = :dateString LIMIT 1")
    fun getMoodLogForDate(dateString: String): Flow<MoodLog?>

    @Query("SELECT * FROM mood_logs WHERE dateString = :dateString LIMIT 1")
    suspend fun getMoodLogForDateNonFlow(dateString: String): MoodLog?

    @Update
    suspend fun updateMoodLog(moodLog: MoodLog)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodLog(moodLog: MoodLog)
}

@Dao
interface JournalLogDao {
    @Query("SELECT * FROM journal_logs ORDER BY timestamp DESC")
    fun getAllJournalLogs(): Flow<List<JournalLog>>

    @Query("SELECT * FROM journal_logs WHERE dateString = :dateString LIMIT 1")
    fun getJournalLogForDate(dateString: String): Flow<JournalLog?>

    @Query("SELECT * FROM journal_logs WHERE dateString = :dateString LIMIT 1")
    suspend fun getJournalLogForDateNonFlow(dateString: String): JournalLog?

    @Update
    suspend fun updateJournalLog(journalLog: JournalLog)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalLog(journalLog: JournalLog)
}

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY timestamp DESC")
    fun getAllFocusSessions(): Flow<List<FocusSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSession)
}

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY timestamp DESC")
    fun getAllTodos(): Flow<List<TodoItem>>

    @Query("SELECT * FROM todos WHERE dateString = :dateString ORDER BY id ASC")
    fun getTodosForDate(dateString: String): Flow<List<TodoItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: TodoItem): Long

    @Update
    suspend fun updateTodo(todo: TodoItem)

    @Delete
    suspend fun deleteTodo(todo: TodoItem)
}

@Database(
    entities = [
        Habit::class,
        HabitCompletion::class,
        MoodLog::class,
        JournalLog::class,
        FocusSession::class,
        TodoItem::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitCompletionDao(): HabitCompletionDao
    abstract fun moodLogDao(): MoodLogDao
    abstract fun journalLogDao(): JournalLogDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun todoDao(): TodoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "life_engine_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
