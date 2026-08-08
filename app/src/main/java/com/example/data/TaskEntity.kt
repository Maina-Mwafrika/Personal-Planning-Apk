package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskCategory(val displayName: String, val emoji: String) {
    CODING("Coding Apps", "💻"),
    GUITAR("Guitar Practice", "🎸"),
    OTHER("Creative & Other", "🚀");

    companion object {
        fun fromString(value: String): TaskCategory {
            return values().firstOrNull { it.displayName.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true) }
                ?: OTHER
        }
    }
}

enum class ScheduleStatus(val label: String) {
    ON_TRACK("On Track"),
    AT_RISK("At Risk"),
    BEHIND_SCHEDULE("Behind Schedule"),
    COMPLETED("Completed");

    companion object {
        fun fromString(value: String): ScheduleStatus {
            return values().firstOrNull { it.name.equals(value, ignoreCase = true) } ?: ON_TRACK
        }
    }
}

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val category: String, // "Coding Apps", "Guitar Practice", "Creative & Other"
    val targetDate: Long, // Epoch timestamp millis
    val estimatedHours: Float,
    val spentHours: Float = 0f,
    val progressPercentage: Int = 0, // 0 to 100
    val snoozeIntervalHours: Int = 12, // 6, 12, 24
    val lastProgressLoggedAt: Long = System.currentTimeMillis(),
    val reminderSnoozedUntil: Long = 0L,
    val calendarEventId: Long? = null,
    val isCalendarSynced: Boolean = false,
    val status: String = ScheduleStatus.ON_TRACK.name,
    val isSyncedAcrossDevices: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
