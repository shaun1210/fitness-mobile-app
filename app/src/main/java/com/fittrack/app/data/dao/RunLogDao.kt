package com.fittrack.app.data.dao

import androidx.room.*
import com.fittrack.app.data.entity.RunLog
import kotlinx.coroutines.flow.Flow

@Dao
interface RunLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRunLog(runLog: RunLog)

    @Query("SELECT * FROM run_logs ORDER BY dateMillis DESC")
    fun getAllRunLogs(): Flow<List<RunLog>>

    @Query("SELECT * FROM run_logs WHERE dateMillis >= :startMillis AND dateMillis <= :endMillis ORDER BY dateMillis ASC")
    fun getRunsInRange(startMillis: Long, endMillis: Long): Flow<List<RunLog>>
}
