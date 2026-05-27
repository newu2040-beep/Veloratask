package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val colorHex: String,
    val emoji: String
) : Serializable

@Entity(
    tableName = "tasks",
    indices = [Index(value = ["categoryId"])]
)
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val notes: String = "",
    val priority: String = "MEDIUM", // LOW, MEDIUM, HIGH, CRITICAL
    val isCompleted: Boolean = false,
    val categoryId: Int? = null,
    val deadline: Long? = null, // timestamp
    val isPinned: Boolean = false,
    val isReminderEnabled: Boolean = false,
    val isArchived: Boolean = false,
    val repeatInterval: String = "NONE", // NONE, DAILY, WEEKLY, MONTHLY
    val createdAt: Long = System.currentTimeMillis()
) : Serializable

@Entity(
    tableName = "subtasks",
    foreignKeys = [
        ForeignKey(
            entity = Task::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("taskId")]
)
data class SubTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val taskId: Int,
    val title: String,
    val isCompleted: Boolean = false
) : Serializable

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "POMODORO", // POMODORO, SHORT_BREAK, LONG_BREAK
    val completed: Boolean = true
) : Serializable

@Entity(tableName = "daily_streaks")
data class DailyStreak(
    @PrimaryKey val dateStr: String, // "yyyy-MM-dd"
    val tasksCompleted: Int = 0,
    val focusMinutes: Int = 0,
    val streakCount: Int = 0
) : Serializable
