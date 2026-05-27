package com.example.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    // Categories
    val allCategories: Flow<List<Category>> = taskDao.getAllCategories()

    suspend fun insertCategory(category: Category): Long {
        return taskDao.insertCategory(category)
    }

    suspend fun deleteCategory(category: Category) {
        taskDao.deleteCategory(category)
    }

    suspend fun getCategoryById(id: Int): Category? {
        return taskDao.getCategoryById(id)
    }

    // Tasks
    val allActiveTasks: Flow<List<Task>> = taskDao.getAllActiveTasks()
    val archivedTasks: Flow<List<Task>> = taskDao.getArchivedTasks()

    suspend fun getTaskById(taskId: Int): Task? {
        return taskDao.getTaskById(taskId)
    }

    suspend fun insertTask(task: Task): Long {
        return taskDao.insertTask(task)
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTask(task: Task) {
        taskDao.deleteSubTasksByTaskId(task.id)
        taskDao.deleteTask(task)
    }

    suspend fun updateTaskStatus(taskId: Int, isCompleted: Boolean) {
        taskDao.updateTaskStatus(taskId, isCompleted)
    }

    suspend fun updateTaskPinned(taskId: Int, isPinned: Boolean) {
        taskDao.updateTaskPinned(taskId, isPinned)
    }

    suspend fun archiveTask(taskId: Int) {
        taskDao.archiveTask(taskId)
    }

    // Subtasks
    fun getSubTasksForTask(taskId: Int): Flow<List<SubTask>> {
        return taskDao.getSubTasksForTask(taskId)
    }

    suspend fun getSubTasksForTaskSync(taskId: Int): List<SubTask> {
        return taskDao.getSubTasksForTaskSync(taskId)
    }

    suspend fun insertSubTask(subTask: SubTask): Long {
        return taskDao.insertSubTask(subTask)
    }

    suspend fun updateSubTask(subTask: SubTask) {
        taskDao.updateSubTask(subTask)
    }

    suspend fun deleteSubTask(subTask: SubTask) {
        taskDao.deleteSubTask(subTask)
    }

    // Focus Sessions
    val allFocusSessions: Flow<List<FocusSession>> = taskDao.getAllFocusSessions()

    suspend fun insertFocusSession(session: FocusSession): Long {
        return taskDao.insertFocusSession(session)
    }

    // Daily Streaks
    val dailyStreaks: Flow<List<DailyStreak>> = taskDao.getDailyStreaksFlow()

    suspend fun getStreakForDate(dateStr: String): DailyStreak? {
        return taskDao.getStreakForDate(dateStr)
    }

    suspend fun insertStreak(streak: DailyStreak) {
        taskDao.insertStreak(streak)
    }
}
