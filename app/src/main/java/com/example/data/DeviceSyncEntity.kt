package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "device_nodes")
data class DeviceSyncEntity(
    @PrimaryKey
    val deviceId: String,
    val deviceName: String,
    val deviceType: String, // "PHONE", "LAPTOP", "TABLET"
    val lastActiveAt: Long,
    val isCurrentDevice: Boolean = false,
    val syncStatus: String = "SYNCED" // "SYNCED", "SYNCING", "PENDING"
)
