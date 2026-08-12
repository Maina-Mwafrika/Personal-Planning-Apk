package com.example

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.util.NotificationHelper
import com.example.util.TaskReminderWorker
import java.util.concurrent.TimeUnit

class AndyCodedApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        scheduleReminderWork()
    }

    private fun scheduleReminderWork() {
        // 30 min is the check cadence; actual OS execution may be delayed by
        // battery optimization/Doze — this is standard WorkManager behavior,
        // not something we can force around.
        val request = PeriodicWorkRequestBuilder<TaskReminderWorker>(30, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            TaskReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}