package com.example.util

import com.example.data.DeviceSyncEntity
import com.example.data.ProgressLogEntity
import com.example.data.ScheduleStatus
import com.example.data.TaskCategory
import com.example.data.TaskEntity

object SampleData {
    private val now = System.currentTimeMillis()
    private val HOUR = 3600_000L
    private val DAY = 24 * HOUR

    val initialTasks = listOf(
        TaskEntity(
            id = 1L,
            title = "AndyCoded Android App",
            description = "Build Compose real-time task manager with dual-color branding, calendar sync & customizable snooze intervals.",
            category = TaskCategory.CODING.displayName,
            targetDate = now + 2 * DAY,
            estimatedHours = 18f,
            spentHours = 14f,
            progressPercentage = 80,
            snoozeIntervalHours = 12,
            lastProgressLoggedAt = now - 2 * HOUR,
            reminderSnoozedUntil = 0L,
            isCalendarSynced = true,
            status = ScheduleStatus.ON_TRACK.name
        ),
        TaskEntity(
            id = 2L,
            title = "Hotel California Solo",
            description = "Master Don Felder's dual guitar solo. Focus on 12th fret bends, vibrato, and fast arpeggio transitions.",
            category = TaskCategory.GUITAR.displayName,
            targetDate = now - 1 * DAY, // Past target date -> Behind schedule
            estimatedHours = 15f,
            spentHours = 4.5f,
            progressPercentage = 30,
            snoozeIntervalHours = 6,
            lastProgressLoggedAt = now - 14 * HOUR, // Older than snooze interval (6h)
            reminderSnoozedUntil = now + 4 * HOUR,
            isCalendarSynced = false,
            status = ScheduleStatus.BEHIND_SCHEDULE.name
        ),
        TaskEntity(
            id = 3L,
            title = "Rust Web Backend Microservice",
            description = "Implement Actix-web REST API with Diesel ORM and WebSockets for real-time device sync notifications.",
            category = TaskCategory.CODING.displayName,
            targetDate = now + 5 * DAY,
            estimatedHours = 24f,
            spentHours = 12f,
            progressPercentage = 50,
            snoozeIntervalHours = 24,
            lastProgressLoggedAt = now - 5 * HOUR,
            reminderSnoozedUntil = 0L,
            isCalendarSynced = true,
            status = ScheduleStatus.ON_TRACK.name
        ),
        TaskEntity(
            id = 4L,
            title = "Acoustic Blues Warmup & Scales",
            description = "Daily 45-minute practice: E minor pentatonic scale runs, thumb-thump rhythm, and fingerpicking patterns.",
            category = TaskCategory.GUITAR.displayName,
            targetDate = now + 1 * DAY,
            estimatedHours = 6f,
            spentHours = 6f,
            progressPercentage = 100,
            snoozeIntervalHours = 12,
            lastProgressLoggedAt = now - 1 * HOUR,
            reminderSnoozedUntil = 0L,
            isCalendarSynced = true,
            status = ScheduleStatus.COMPLETED.name
        ),
        TaskEntity(
            id = 5L,
            title = "Home Recording Studio Setup",
            description = "Calibrate studio monitors, route XLR audio cables, and configure DAW buffer size for ultra-low latency guitar recording.",
            category = TaskCategory.OTHER.displayName,
            targetDate = now - 2 * DAY,
            estimatedHours = 8f,
            spentHours = 2f,
            progressPercentage = 25,
            snoozeIntervalHours = 24,
            lastProgressLoggedAt = now - 36 * HOUR,
            reminderSnoozedUntil = now + 12 * HOUR,
            isCalendarSynced = false,
            status = ScheduleStatus.BEHIND_SCHEDULE.name
        )
    )

    val initialLogs = listOf(
        ProgressLogEntity(
            id = 1L,
            taskId = 1L,
            note = "Implemented Room Database and dynamic schedule status calculation.",
            timeSpentMinutes = 120,
            progressIncrement = 25,
            loggedAt = now - 2 * HOUR
        ),
        ProgressLogEntity(
            id = 2L,
            taskId = 2L,
            note = "Practiced first half of solo slowly with metronome at 80 BPM.",
            timeSpentMinutes = 45,
            progressIncrement = 10,
            loggedAt = now - 14 * HOUR
        )
    )

    val initialDevices = listOf(
        DeviceSyncEntity(
            deviceId = "dev_phone_01",
            deviceName = "Pixel 8 Pro (Primary Device)",
            deviceType = "PHONE",
            lastActiveAt = now,
            isCurrentDevice = true,
            syncStatus = "SYNCED"
        ),
        DeviceSyncEntity(
            deviceId = "dev_mac_02",
            deviceName = "MacBook Pro M3 Max",
            deviceType = "LAPTOP",
            lastActiveAt = now - 3 * 60_000L,
            isCurrentDevice = false,
            syncStatus = "SYNCED"
        ),
        DeviceSyncEntity(
            deviceId = "dev_ipad_03",
            deviceName = "iPad Air Guitar Stand",
            deviceType = "TABLET",
            lastActiveAt = now - 12 * 60_000L,
            isCurrentDevice = false,
            syncStatus = "SYNCED"
        )
    )
}
