package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress_logs")
data class ProgressLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val taskId: Long,
    val note: String,
    val timeSpentMinutes: Int,
    val progressIncrement: Int,
    val loggedAt: Long = System.currentTimeMillis()
)
