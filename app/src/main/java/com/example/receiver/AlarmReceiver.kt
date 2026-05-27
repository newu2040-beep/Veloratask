package com.example.receiver

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.AppDatabase
import com.example.data.Task
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val taskId = intent.getIntExtra("TASK_ID", -1)
        val taskTitle = intent.getStringExtra("TASK_TITLE") ?: "Velora Reminder"
        val taskNotes = intent.getStringExtra("TASK_NOTES") ?: "You have an active reminder"
        val shouldSpeak = intent.getBooleanExtra("SHOULD_SPEAK", true)
        val customSoundUri = intent.getStringExtra("CUSTOM_SOUND_URI") ?: ""

        Log.d("AlarmReceiver", "onReceive action=$action, taskId=$taskId, title=$taskTitle, speak=$shouldSpeak, customSound=$customSoundUri")

        if (action == "com.veloratasks.ACTION_DONE") {
            if (taskId != -1) {
                CoroutineScope(Dispatchers.IO).launch {
                    val db = AppDatabase.getDatabase(context)
                    db.taskDao().updateTaskStatus(taskId, isCompleted = true)
                    Log.d("AlarmReceiver", "Marked task $taskId as completed")

                    // Dismiss notification
                    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    notificationManager.cancel(taskId)
                }
            }
            return
        }

        if (action == "com.veloratasks.ACTION_SNOOZE") {
            if (taskId != -1) {
                // Snooze for 10 minutes
                snoozeAlarm(context, taskId, taskTitle, taskNotes)
                // Dismiss existing notification
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(taskId)
            }
            return
        }

        // Play custom notification sound if specified
        if (customSoundUri.isNotEmpty()) {
            try {
                val soundUri = android.net.Uri.parse(customSoundUri)
                val ringtone = android.media.RingtoneManager.getRingtone(context, soundUri)
                ringtone?.play()
            } catch (e: Exception) {
                Log.e("AlarmReceiver", "Failed to play custom notification sound ringtone", e)
                try {
                    val defaultUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
                    android.media.RingtoneManager.getRingtone(context, defaultUri)?.play()
                } catch (ex: Exception) {
                    // Suppress nested exceptions
                }
            }
        }

        // Voice Readout Reminder (Text to Speech)
        if (shouldSpeak) {
            val spokenReminder = "Velora Reminder. $taskTitle. Note: $taskNotes"
            com.example.ui.util.VeloraSpeechEngine.speak(context, spokenReminder)
        }

        // Default or simulated reminder trigger
        showNotification(context, taskId, taskTitle, taskNotes)
    }

    private fun showNotification(context: Context, taskId: Int, title: String, notes: String) {
        val channelId = "velora_reminders"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Velora Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Smart reminders and active prompts for Velora Tasks"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Tap action: Open MainActivity
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("OPEN_TASK_ID", taskId)
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            taskId * 10,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Done Action Button
        val doneIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.veloratasks.ACTION_DONE"
            putExtra("TASK_ID", taskId)
        }
        val donePendingIntent = PendingIntent.getBroadcast(
            context,
            taskId * 10 + 1,
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Snooze Action Button
        val snoozeIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.veloratasks.ACTION_SNOOZE"
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", title)
            putExtra("TASK_NOTES", notes)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            taskId * 10 + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            // Use standard Android notification icon for now, since custom icons are generated dynamically
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(notes)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notes))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openAppPendingIntent)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_menu_edit, "Snooze 10m", snoozePendingIntent)
            .addAction(android.R.drawable.ic_media_play, "Done", donePendingIntent)

        notificationManager.notify(taskId.coerceAtLeast(100), builder.build())
    }

    private fun snoozeAlarm(context: Context, taskId: Int, title: String, notes: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", title)
            putExtra("TASK_NOTES", notes)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = System.currentTimeMillis() + 10 * 60 * 1000 // 10 minutes from now

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
    }
}
