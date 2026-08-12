package com.example.util

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.AppDatabase
import com.example.data.ScheduleStatus
import com.example.data.TaskRepository
import kotlinx.coroutines.flow.first

class TaskReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getDatabase(applicationContext)
        val tasks = db.taskDao().getAllTasks().first()
        val now = System.currentTimeMillis()

        tasks.forEach { task ->
            if (task.progressPercentage >= 100) return@forEach
            if (task.reminderSnoozedUntil > now) return@forEach // still snoozed, don't notify

            val liveStatus = TaskRepository.calculateScheduleStatus(
                targetDate = task.targetDate,
                progress = task.progressPercentage,
                lastLoggedAt = task.lastProgressLoggedAt,
                snoozeIntervalHours = task.snoozeIntervalHours,
                currentTime = now
            )

            when (liveStatus) {
                ScheduleStatus.BEHIND_SCHEDULE -> NotificationHelper.showTaskReminder(
                    applicationContext,
                    task,
                    "This task is behind schedule. Log progress or push the deadline."
                )
                ScheduleStatus.AT_RISK -> NotificationHelper.showTaskReminder(
                    applicationContext,
                    task,
                    "No progress logged in a while — still on track?"
                )
                else -> Unit
            }
        }

        return Result.success()
    }

    companion object {
        const val WORK_NAME = "task_reminder_worker"
    }
}