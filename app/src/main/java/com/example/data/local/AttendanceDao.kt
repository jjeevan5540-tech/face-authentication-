package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.AttendanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_logs ORDER BY timestamp DESC")
    fun getAllAttendanceLogs(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_logs WHERE employeeCode = :code ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastAttendanceForEmployee(code: String): AttendanceEntity?

    @Query("SELECT * FROM attendance_logs WHERE isSyncedToBackend = 0 OR syncStatus != 'SYNCED'")
    suspend fun getUnsyncedLogs(): List<AttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity): Long

    @Query("UPDATE attendance_logs SET isSyncedToBackend = 1, syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markAsSynced(id: Long)

    @Query("DELETE FROM attendance_logs")
    suspend fun clearAllLogs()

    @Query("SELECT * FROM attendance_logs WHERE anomalyFlags != '' OR isMockLocation = 1 ORDER BY timestamp DESC")
    fun getAnomalyLogsFlow(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_logs ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentLogs(limit: Int = 100): List<AttendanceEntity>
}
