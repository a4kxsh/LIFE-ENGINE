package com.example.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity

object NotificationHelper {
    private const val CHANNEL_ID = "life_engine_alerts"
    private const val CHANNEL_NAME = "Life Engine Protocols"
    private const val CHANNEL_DESC = "Notifications for habits, tasks, challenges, and motivation"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableLights(true)
                lightColor = 0xFFFF007F.toInt() // Pink neon
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun sendNotification(context: Context, id: Int, title: String, content: String) {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Standard high-contrast system alert drawable
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        try {
            notificationManager.notify(id, builder.build())
        } catch (e: SecurityException) {
            // Android 13+ permission not granted
        }
    }

    // Task Alerts 📝
    fun sendTaskAddedNotification(context: Context, taskTitle: String) {
        val title = "📝 NEW PROTOCOL INITIATED!"
        val content = "Task \"$taskTitle\" locked in! Attack it with absolute precision! 🎯💥"
        sendNotification(context, 1001, title, content)
    }

    // Habit Alerts ✅
    fun sendHabitCompletedNotification(context: Context, habitName: String, streak: Int) {
        val title = "✅ PROTOCOL COMPLETED: ENERGY INFUSED!"
        val content = "Habit \"$habitName\" accomplished! Streak is now at x$streak! Keep crushing it! 🔥🚀"
        sendNotification(context, 1002, title, content)
    }

    // Challenge Alerts 🏆
    fun sendChallengeCompletedNotification(context: Context, challengeTitle: String) {
        val title = "🏆 CHAMPION REVELATION!"
        val content = "Incredible effort! You tackled: \"$challengeTitle\" and leveled up your mental stamina! 💪🔥"
        sendNotification(context, 1003, title, content)
    }

    // Daily Quote / Motivation Alerts 💡
    fun sendDailyQuoteNotification(context: Context, quote: String, author: String) {
        val title = "💡 MORNING PROTOCOL: DAILY STOIC TRANSMISSION"
        val content = "“$quote” — $author. Live with absolute discipline today! 🛡️⚡"
        sendNotification(context, 1004, title, content)
    }
    
    // Welcome / General Notification
    fun sendSystemReadyNotification(context: Context) {
        val title = "📲 SYSTEM ONLINE: LIFE ENGINE ACTIVATED!"
        val content = "Notification channels synchronized! Daily Stoic reminders & habit alerts are armed and ready! 🎯✨"
        sendNotification(context, 1000, title, content)
    }
}
