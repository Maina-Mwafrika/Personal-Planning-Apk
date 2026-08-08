package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceSyncDao {
    @Query("SELECT * FROM device_nodes ORDER BY isCurrentDevice DESC, lastActiveAt DESC")
    fun getAllDevices(): Flow<List<DeviceSyncEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateDevice(device: DeviceSyncEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(devices: List<DeviceSyncEntity>)
}
