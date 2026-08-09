package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class TaskRepository(
    private val taskDao: TaskDao,
    private val progressLogDao: ProgressLogDao,
    private val deviceSyncDao: DeviceSyncDao
) {
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    val allLogs: Flow<List<ProgressLogEntity>> = progressLogDao.getAllLogs()
    val allDevices: Flow<List<DeviceSyncEntity>> = deviceSyncDao.getAllDevices()

    fun getLogsForTask(taskId: Long): Flow<List<ProgressLogEntity>> =
        progressLogDao.getLogsForTask(taskId)

    suspend fun insertTask(task: TaskEntity): Long {
        val calculatedStatus = calculateScheduleStatus(
            targetDate = task.targetDate,
            progress = task.progressPercentage,
            lastLoggedAt = task.lastProgressLoggedAt,
            snoozeIntervalHours = task.snoozeIntervalHours
        )
        return taskDao.insertTask(task.copy(status = calculatedStatus.name))
    }

    suspend fun updateTask(task: TaskEntity) {
        val calculatedStatus = calculateScheduleStatus(
            targetDate = task.targetDate,
            progress = task.progressPercentage,
            lastLoggedAt = task.lastProgressLoggedAt,
            snoozeIntervalHours = task.snoozeIntervalHours
        )
        taskDao.updateTask(task.copy(status = calculatedStatus.name))
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    suspend fun logProgress(
        taskId: Long,
        note: String,
        timeSpentMinutes: Int,
        progressIncrement: Int
    ) {
        val task = taskDao.getTaskById(taskId) ?: return
        val newProgress = (task.progressPercentage + progressIncrement).coerceIn(0, 100)
        val newSpentHours = task.spentHours + (timeSpentMinutes / 60.0f)
        val now = System.currentTimeMillis()

        val newStatus = calculateScheduleStatus(
            targetDate = task.targetDate,
            progress = newProgress,
            lastLoggedAt = now,
            snoozeIntervalHours = task.snoozeIntervalHours
        )

        // Reset snooze when progress is logged!
        val updatedTask = task.copy(
            spentHours = newSpentHours,
            progressPercentage = newProgress,
            lastProgressLoggedAt = now,
            reminderSnoozedUntil = 0L,
            status = newStatus.name
        )
        taskDao.updateTask(updatedTask)

        val log = ProgressLogEntity(
            taskId = taskId,
            note = note.ifBlank { "Logged progress update" },
            timeSpentMinutes = timeSpentMinutes,
            progressIncrement = progressIncrement,
            loggedAt = now
        )
        progressLogDao.insertLog(log)
    }

    suspend fun snoozeTaskReminder(taskId: Long, hours: Int) {
        val task = taskDao.getTaskById(taskId) ?: return
        val snoozeMs = hours * 3600_000L
        val snoozedUntil = System.currentTimeMillis() + snoozeMs

        val updatedTask = task.copy(
            snoozeIntervalHours = hours,
            reminderSnoozedUntil = snoozedUntil
        )
        taskDao.updateTask(updatedTask)
    }

    suspend fun toggleCalendarSync(taskId: Long) {
        val task = taskDao.getTaskById(taskId) ?: return
        val updatedTask = task.copy(isCalendarSynced = !task.isCalendarSynced)
        taskDao.updateTask(updatedTask)
    }

    suspend fun updateDeviceSyncState() {
        val now = System.currentTimeMillis()
        val currentDevice = DeviceSyncEntity(
            deviceId = "dev_phone_01",
            deviceName = "Pixel 8 Pro (Primary)",
            deviceType = "PHONE",
            lastActiveAt = now,
            isCurrentDevice = true,
            syncStatus = "SYNCED"
        )
        deviceSyncDao.insertOrUpdateDevice(currentDevice)
    }

    suspend fun seedSampleDataIfEmpty() {
        val existingTasks = taskDao.getAllTasks().first()
        if (existingTasks.isEmpty()) {
            com.example.util.SampleData.initialTasks.forEach { taskDao.insertTask(it) }
            com.example.util.SampleData.initialLogs.forEach { progressLogDao.insertLog(it) }
            deviceSyncDao.insertAll(com.example.util.SampleData.initialDevices)
        }
    }

    companion object {
        fun calculateScheduleStatus(
            targetDate: Long,
            progress: Int,
            lastLoggedAt: Long,
            snoozeIntervalHours: Int,
            currentTime: Long = System.currentTimeMillis()
        ): ScheduleStatus {
            if (progress >= 100) return ScheduleStatus.COMPLETED

            val snoozeMs = snoozeIntervalHours * 3600_000L
            val isOverdueByDeadline = currentTime > targetDate
            val isUnloggedOverdue = (currentTime - lastLoggedAt) > snoozeMs

            return when {
                isOverdueByDeadline -> ScheduleStatus.BEHIND_SCHEDULE
                isUnloggedOverdue -> ScheduleStatus.AT_RISK
                else -> ScheduleStatus.ON_TRACK
            }
        }
    }
}
