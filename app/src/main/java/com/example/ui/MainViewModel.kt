package com.example.ui

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.receiver.AlarmReceiver
import com.example.ui.theme.VeloraTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = TaskRepository(db.taskDao())

    // Theme Engine States
    val currentTheme = MutableStateFlow(VeloraTheme.LAVENDER_DREAM)
    val isDarkMode = MutableStateFlow(false)

    // Customizable Home Wave Indicator States
    val waveAmplitude = MutableStateFlow(15f)
    val waveFrequency = MutableStateFlow(0.4f)
    val waveSpeed = MutableStateFlow(0.06f)
    val waveStyle = MutableStateFlow("Dual Sine") // Dual Sine, Triple Sine, Pulsing Cosmic, Elegant Zigzag

    // Custom Audio & Speech Reminder State Values
    val customNotificationSoundName = MutableStateFlow("Default Coziness")
    val customNotificationSoundUri = MutableStateFlow("")
    val isTtsEnabled = MutableStateFlow(true)
    val focusSoundVolume = MutableStateFlow(0.5f)

    // Filter & Search States
    val searchQuery = MutableStateFlow("")
    val selectedCategoryFilter = MutableStateFlow<Int?>(null)
    val selectedPriorityFilter = MutableStateFlow<String?>(null)
    val selectedTimeFilter = MutableStateFlow("ALL") // ALL, TODAY, WEEK, MONTH

    // Task & Category Streams
    val categories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _subtasks = MutableStateFlow<Map<Int, List<SubTask>>>(emptyMap())
    val subtasks: StateFlow<Map<Int, List<SubTask>>> = _subtasks.asStateFlow()

    // Loaded Active Tasks combined with user query/filters
    val tasks: StateFlow<List<Task>> = combine(
        repository.allActiveTasks,
        searchQuery,
        selectedCategoryFilter,
        selectedPriorityFilter,
        selectedTimeFilter
    ) { activeList, search, catId, priority, timeRange ->
        activeList.filter { task ->
            // Search Query
            val matchesSearch = task.title.contains(search, ignoreCase = true) || 
                                task.notes.contains(search, ignoreCase = true)
            // Category filter
            val matchesCat = catId == null || task.categoryId == catId
            // Priority filter
            val matchesPriority = priority == null || task.priority == priority
            // Time ranges filter
            val matchesTime = when (timeRange) {
                "TODAY" -> {
                    if (task.deadline == null) false
                    else isToday(task.deadline)
                }
                "WEEK" -> {
                    if (task.deadline == null) false
                    else isThisWeek(task.deadline)
                }
                "MONTH" -> {
                    if (task.deadline == null) false
                    else isThisMonth(task.deadline)
                }
                else -> true
            }

            matchesSearch && matchesCat && matchesPriority && matchesTime
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Streak and Productivity stats
    val streaks: StateFlow<List<DailyStreak>> = repository.dailyStreaks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayStreak = streaks.map { list ->
        val todayStr = getTodayDateStr()
        list.find { it.dateStr == todayStr } ?: DailyStreak(todayStr)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyStreak(getTodayDateStr()))

    // Pomodoro Timer States
    private val pomodoroDurationSeconds = 25 * 60
    private val breakDurationSeconds = 5 * 60
    
    private val _timerRemainingSeconds = MutableStateFlow(pomodoroDurationSeconds)
    val timerRemainingSeconds: StateFlow<Int> = _timerRemainingSeconds.asStateFlow()

    private val _timerRunning = MutableStateFlow(false)
    val timerRunning: StateFlow<Boolean> = _timerRunning.asStateFlow()

    private val _isBreak = MutableStateFlow(false)
    val isBreak: StateFlow<Boolean> = _isBreak.asStateFlow()

    private val _focusTaskTitle = MutableStateFlow("Pomodoro Focus Deep-Work")
    val focusTaskTitle: StateFlow<String> = _focusTaskTitle.asStateFlow()

    private var timerJob: Job? = null

    init {
        // Pre-populate Database with friendly categories and motivational tasks if empty
        viewModelScope.launch {
            categories.first() // Wait for first load
            val existingCats = db.taskDao().getAllCategories().first()
            if (existingCats.isEmpty()) {
                preloadMockData()
            }
            refreshAllSubtasks()
        }
    }

    private suspend fun preloadMockData() {
        val catPersonal = db.taskDao().insertCategory(Category(name = "Personal", colorHex = "#8B5FBF", emoji = "🌸"))
        val catWork = db.taskDao().insertCategory(Category(name = "Work", colorHex = "#4F86C6", emoji = "💼"))
        val catHealth = db.taskDao().insertCategory(Category(name = "Health", colorHex = "#4E9E87", emoji = "🥦"))
        val catRoutine = db.taskDao().insertCategory(Category(name = "Routine", colorHex = "#E58F65", emoji = "🧘"))

        // Add welcome tasks
        val task1Id = db.taskDao().insertTask(Task(
            title = "Welcome to Velora Tasks! 🌸",
            notes = "Enjoy beautiful pastel styling, sound loops, and smooth gestures. Swipe left to delete or edit me!",
            priority = "MEDIUM",
            categoryId = catPersonal.toInt(),
            deadline = System.currentTimeMillis() + 2 * 60 * 60 * 1000 // 2 hours from now
        ))

        db.taskDao().insertSubTask(SubTask(taskId = task1Id.toInt(), title = "Explore different pastel themes", isCompleted = false))
        db.taskDao().insertSubTask(SubTask(taskId = task1Id.toInt(), title = "Try the Pomodoro screen", isCompleted = false))

        db.taskDao().insertTask(Task(
            title = "Start deep focus session 🧘",
            notes = "Set up your focus mode with calming animations to finish tasks without stress",
            priority = "HIGH",
            categoryId = catRoutine.toInt()
        ))

        db.taskDao().insertTask(Task(
            title = "Drink water & stretch 🥦",
            notes = "Hourly hydration reminder",
            priority = "LOW",
            categoryId = catHealth.toInt(),
            isCompleted = false
        ))

        db.taskDao().insertTask(Task(
            title = "Critical project review 💼",
            notes = "Prepare notes before submitting current workspace edits",
            priority = "CRITICAL",
            categoryId = catWork.toInt()
        ))

        // Create first streak element
        val todayStr = getTodayDateStr()
        db.taskDao().insertStreak(DailyStreak(dateStr = todayStr, tasksCompleted = 1, focusMinutes = 0, streakCount = 1))
    }

    private fun refreshAllSubtasks() {
        viewModelScope.launch {
            repository.allActiveTasks.collect { taskList ->
                val subMap = mutableMapOf<Int, List<SubTask>>()
                for (task in taskList) {
                    val subs = repository.getSubTasksForTaskSync(task.id)
                    subMap[task.id] = subs
                }
                _subtasks.value = subMap
            }
        }
    }

    // --- TASK WRITE OPERATIONS ---
    fun addTask(title: String, notes: String, priority: String, categoryId: Int?, deadline: Long?, isReminderEnabled: Boolean, subtasksList: List<String>, repeatRule: String = "NONE") {
        viewModelScope.launch {
            val task = Task(
                title = title,
                notes = notes,
                priority = priority,
                categoryId = categoryId,
                deadline = deadline,
                isReminderEnabled = isReminderEnabled,
                repeatInterval = repeatRule
            )
            val id = repository.insertTask(task)
            
            // Add subtasks
            for (subTitle in subtasksList) {
                if (subTitle.isNotBlank()) {
                    repository.insertSubTask(SubTask(taskId = id.toInt(), title = subTitle))
                }
            }

            // Schedule alarm if toggled
            if (isReminderEnabled && deadline != null) {
                scheduleReminder(getApplication(), id.toInt(), title, notes.ifEmpty { "Velora reminding you" }, deadline)
            }

            refreshAllSubtasks()
        }
    }

    fun updateTask(task: Task, updatedSubtasks: List<SubTask>) {
        viewModelScope.launch {
            repository.updateTask(task)

            // Overwrite changed subtasks
            for (sub in updatedSubtasks) {
                if (sub.id == 0) {
                    repository.insertSubTask(sub)
                } else {
                    repository.updateSubTask(sub)
                }
            }

            if (task.isReminderEnabled && task.deadline != null) {
                scheduleReminder(getApplication(), task.id, task.title, task.notes, task.deadline)
            } else {
                cancelReminder(getApplication(), task.id)
            }

            refreshAllSubtasks()
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            cancelReminder(getApplication(), task.id)
            repository.deleteTask(task)
            refreshAllSubtasks()
        }
    }

    fun toggleTaskCompletion(task: Task) {
        val newStatus = !task.isCompleted
        viewModelScope.launch {
            repository.updateTaskStatus(task.id, newStatus)
            
            // Update streak records
            val todayStr = getTodayDateStr()
            val existing = repository.getStreakForDate(todayStr) ?: DailyStreak(todayStr)
            val currentCompletedCount = existing.tasksCompleted
            val addition = if (newStatus) 1 else -1
            val updated = existing.copy(
                tasksCompleted = (currentCompletedCount + addition).coerceAtLeast(0),
                streakCount = if (currentCompletedCount + addition > 0) 1 else 0
            )
            repository.insertStreak(updated)
            refreshAllSubtasks()
        }
    }

    fun toggleTaskPinned(task: Task) {
        viewModelScope.launch {
            repository.updateTaskPinned(task.id, !task.isPinned)
        }
    }

    fun archiveTask(taskId: Int) {
        viewModelScope.launch {
            repository.archiveTask(taskId)
        }
    }

    // --- SUBTASK UTILITIES ---
    fun addSubTaskDirect(taskId: Int, title: String) {
        viewModelScope.launch {
            repository.insertSubTask(SubTask(taskId = taskId, title = title))
            refreshAllSubtasks()
        }
    }

    fun toggleSubTaskCompletion(subTask: SubTask) {
        viewModelScope.launch {
            repository.updateSubTask(subTask.copy(isCompleted = !subTask.isCompleted))
            refreshAllSubtasks()
        }
    }

    fun deleteSubTaskDirect(subTask: SubTask) {
        viewModelScope.launch {
            repository.deleteSubTask(subTask)
            refreshAllSubtasks()
        }
    }

    // --- CATEGORY WRITE METHODS ---
    fun addCategory(name: String, colorHex: String, emoji: String) {
        viewModelScope.launch {
            repository.insertCategory(Category(name = name, colorHex = colorHex, emoji = emoji))
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    // --- POMODORO TIMER WORK ---
    fun toggleTimer() {
        if (_timerRunning.value) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    private fun startTimer() {
        _timerRunning.value = true
        timerJob = viewModelScope.launch {
            while (_timerRemainingSeconds.value > 0 && _timerRunning.value) {
                delay(1000L)
                _timerRemainingSeconds.value -= 1
            }
            if (_timerRemainingSeconds.value == 0) {
                onTimerComplete()
            }
        }
    }

    private fun pauseTimer() {
        _timerRunning.value = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        pauseTimer()
        _timerRemainingSeconds.value = if (_isBreak.value) breakDurationSeconds else pomodoroDurationSeconds
    }

    private fun onTimerComplete() {
        _timerRunning.value = false
        timerJob?.cancel()

        if (!_isBreak.value) {
            // Task session finished, reward streak focus minutes
            viewModelScope.launch {
                val todayStr = getTodayDateStr()
                val existing = repository.getStreakForDate(todayStr) ?: DailyStreak(todayStr)
                repository.insertStreak(
                    existing.copy(
                        focusMinutes = existing.focusMinutes + 25,
                        streakCount = (existing.streakCount).coerceAtLeast(1)
                    )
                )
            }
            // Switch to Break
            _isBreak.value = true
            _timerRemainingSeconds.value = breakDurationSeconds
            _focusTaskTitle.value = "Mindful Pastel Breather"
        } else {
            // Break finished, back to Focus
            _isBreak.value = false
            _timerRemainingSeconds.value = pomodoroDurationSeconds
            _focusTaskTitle.value = "Pomodoro Focus Deep-Work"
        }
        // Start next phase automatically or wait
        startTimer()
    }

    // --- ALARM UTILITIES ---
    private fun scheduleReminder(context: Context, taskId: Int, title: String, notes: String, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", "Velora Reminder: $title")
            putExtra("TASK_NOTES", notes.ifEmpty { "Time to accomplish your Calming task!" })
            putExtra("SHOULD_SPEAK", isTtsEnabled.value)
            putExtra("CUSTOM_SOUND_URI", customNotificationSoundUri.value)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            // Fallback to standard inexact alarm if schedule_exact_alarm is not approved
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            Log.w("MainViewModel", "Exact alarms security exception, scheduling standard alarm instead")
        }
    }

    private fun cancelReminder(context: Context, taskId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    // Interactive Trigger Simulation: Instantly schedules and pops a mock reminder on user screen
    fun simulateSmartReminder(type: String) {
        val title = when (type) {
            "hydrate" -> "💧 Calming Sip of Water"
            "routine" -> "🧘 Mindfulness Routine Alert"
            "morning" -> "☀️ Velora Morning Productivity Wakeup"
            "quote" -> "✨ Emotional Motivation"
            else -> "🎯 Focus Mode Notification"
        }
        val notes = when (type) {
            "hydrate" -> "Take a 30-second break, breathe, and hydrate. Your brain will love you!"
            "routine" -> "Unwind with your chosen focus routine. Let go of stressful deadlines."
            "morning" -> "Good morning! Focus on 3 key critical items today and let the clutter go."
            "quote" -> "\"Simplicity is the ultimate sophistication.\" Choose calm efficiency."
            else -> "Excellent progress on your deep work sessions! Keep up the daily streak."
        }

        val context = getApplication<Application>()
        val triggerIntent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("TASK_ID", (Math.random() * 5000 + 1000).toInt())
            putExtra("TASK_TITLE", title)
            putExtra("TASK_NOTES", notes)
            putExtra("SHOULD_SPEAK", isTtsEnabled.value)
            putExtra("CUSTOM_SOUND_URI", customNotificationSoundUri.value)
        }
        context.sendBroadcast(triggerIntent)
    }

    // --- TIME COMPARISON HELPERS ---
    private fun getTodayDateStr(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun isToday(millis: Long): Boolean {
        val todayStr = getTodayDateStr()
        val paramStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(millis))
        return todayStr == paramStr
    }

    private fun isThisWeek(millis: Long): Boolean {
        val calTask = Calendar.getInstance().apply { timeInMillis = millis }
        val calNow = Calendar.getInstance()
        return calTask.get(Calendar.YEAR) == calNow.get(Calendar.YEAR) && 
               calTask.get(Calendar.WEEK_OF_YEAR) == calNow.get(Calendar.WEEK_OF_YEAR)
    }

    private fun isThisMonth(millis: Long): Boolean {
        val calTask = Calendar.getInstance().apply { timeInMillis = millis }
        val calNow = Calendar.getInstance()
        return calTask.get(Calendar.YEAR) == calNow.get(Calendar.YEAR) && 
               calTask.get(Calendar.MONTH) == calNow.get(Calendar.MONTH)
    }
}
