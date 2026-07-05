package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    var currentTimeZone: java.util.TimeZone = java.util.TimeZone.getDefault()
        set(value) {
            field = value
            dateFormat.timeZone = value
        }

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = currentTimeZone
    }

    fun getTodayDateString(): String {
        return dateFormat.format(Date())
    }

    fun getFormattedDate(date: Date): String {
        return dateFormat.format(date)
    }

    fun getReadableTodayHeader(): String {
        val sdf = SimpleDateFormat("EEEE, MMMM d", Locale.US)
        sdf.timeZone = currentTimeZone
        return sdf.format(Date()).uppercase()
    }

    fun getDateStringWithOffset(daysOffset: Int): String {
        val cal = Calendar.getInstance(currentTimeZone)
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return dateFormat.format(cal.time)
    }

    fun getWeekDays(): List<WeekDayInfo> {
        // Mon to Sun of current week
        val cal = Calendar.getInstance(currentTimeZone)
        // Calendar.DAY_OF_WEEK returns: 1=SUNDAY, 2=MONDAY, ..., 7=SATURDAY
        val currentDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        
        // Find Monday of this week
        val mondayOffset = when (currentDayOfWeek) {
            Calendar.SUNDAY -> -6
            Calendar.MONDAY -> 0
            else -> 2 - currentDayOfWeek
        }
        
        cal.add(Calendar.DAY_OF_YEAR, mondayOffset)
        
        val list = mutableListOf<WeekDayInfo>()
        val labels = listOf("M", "T", "W", "T", "F", "S", "S")
        val todayStr = getTodayDateString()
        for (i in 0..6) {
            val dateStr = dateFormat.format(cal.time)
            list.add(WeekDayInfo(
                label = labels[i],
                dateString = dateStr,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                isToday = dateStr == todayStr,
                isFuture = dateStr > todayStr
            ))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return list
    }

    fun getDaysForMonthGrid(year: Int, monthIndex: Int): List<MonthGridDay> {
        val cal = Calendar.getInstance(currentTimeZone)
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, monthIndex)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        
        // Find day of week for the 1st day of month (1=Sun, 2=Mon...)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        // Convert to Mon=0, Tue=1, ..., Sun=6
        val emptySlotsBefore = when (firstDayOfWeek) {
            Calendar.SUNDAY -> 6
            else -> firstDayOfWeek - 2
        }
        
        val list = mutableListOf<MonthGridDay>()
        
        // Fill empty slots for padding
        for (i in 0 until emptySlotsBefore) {
            list.add(MonthGridDay(isEmpty = true))
        }
        
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (day in 1..maxDays) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val dateStr = dateFormat.format(cal.time)
            list.add(MonthGridDay(
                isEmpty = false,
                dayOfMonth = day,
                dateString = dateStr,
                isToday = dateStr == getTodayDateString()
            ))
        }
        
        return list
    }

    fun getPast90Days(): List<HeatmapDay> {
        val list = mutableListOf<HeatmapDay>()
        val cal = Calendar.getInstance(currentTimeZone)
        // Align to start at a Friday 12 weeks ago to get a perfect grid like GitHub
        cal.add(Calendar.DAY_OF_YEAR, -89)
        for (i in 0 until 90) {
            val dateStr = dateFormat.format(cal.time)
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            list.add(HeatmapDay(
                dateString = dateStr,
                dayOfWeek = dayOfWeek
            ))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return list
    }
}

data class WeekDayInfo(
    val label: String,
    val dateString: String,
    val dayOfMonth: Int,
    val isToday: Boolean,
    val isFuture: Boolean
)

data class MonthGridDay(
    val isEmpty: Boolean = false,
    val dayOfMonth: Int = 0,
    val dateString: String = "",
    val isToday: Boolean = false
)

data class HeatmapDay(
    val dateString: String,
    val dayOfWeek: Int
)
