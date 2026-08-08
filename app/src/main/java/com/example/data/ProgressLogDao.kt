package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressLogDao {
    @Query("SELECT * FROM progress_logs WHERE taskId = :taskId ORDER BY loggedAt DESC")
    fun getLogsForTask(taskId: Long): Flow<List<ProgressLogEntity>>

    @Query("SELECT * FROM progress_logs ORDER BY loggedAt DESC")
    fun getAllLogs(): Flow<List<ProgressLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ProgressLogEntity): Long
}
