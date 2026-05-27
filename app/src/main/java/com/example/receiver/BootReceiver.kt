package com.example.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Boot completed: Rescheduling all reminders...")
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            CoroutineScope(Dispatchers.IO).launch {
                val db = AppDatabase.getDatabase(context)
                val activeTasks = db.taskDao().getAllActiveTasks().first()

                for (task in activeTasks) {
                    if (task.isReminderEnabled && task.deadline != null && task.deadline > System.currentTimeMillis() && !task.isCompleted) {
                        val alarmIntent = Intent(context, AlarmReceiver::class.java).apply {
                            putExtra("TASK_ID", task.id)
                            putExtra("TASK_TITLE", task.title)
                            putExtra("TASK_NOTES", task.notes)
                        }

                        val pendingIntent = PendingIntent.getBroadcast(
                            context,
                            task.id,
                            alarmIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                task.deadline,
                                pendingIntent
                            )
                        } else {
                            alarmManager.setExact(
                                AlarmManager.RTC_WAKEUP,
                                task.deadline,
                                pendingIntent
                            )
                        }
                    }
                }
                Log.d("BootReceiver", "Reminders successfully rescheduled")
            }
        }
    }
}
