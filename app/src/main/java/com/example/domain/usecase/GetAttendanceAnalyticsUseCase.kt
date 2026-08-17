package com.example.domain.usecase

import com.example.data.model.AttendanceEntity
import com.example.data.repository.FaceAuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class AttendanceSummary(
    val totalRecords: Int,
    val onTimeCount: Int,
    val lateCount: Int,
    val checkedOutCount: Int,
    val pendingSyncCount: Int,
    val onTimePercentage: Float,
    val avgLivenessScore: Float,
    val departmentCounts: Map<String, Int>
)

class GetAttendanceAnalyticsUseCase(private val repository: FaceAuthRepository) {

    fun observeAnalytics(): Flow<AttendanceSummary> {
        return repository.allAttendanceLogs.map { logs ->
            calculateSummary(logs)
        }
    }

    fun calculateSummary(logs: List<AttendanceEntity>): AttendanceSummary {
        val total = logs.size
        val onTime = logs.count { it.status == "ON_TIME" }
        val late = logs.count { it.status == "LATE" }
        val checkedOut = logs.count { it.type == "CHECK_OUT" || it.status == "CHECKED_OUT" }
        val pendingSync = logs.count { it.syncStatus == "PENDING" || !it.isSyncedToBackend }
        val onTimePct = if (total > 0) (onTime.toFloat() / total * 100f) else 100f
        val avgLiveness = if (total > 0) logs.map { it.livenessScore }.average().toFloat() else 0.99f
        val deptCounts = logs.groupingBy { it.department.ifBlank { "General" } }.eachCount()

        return AttendanceSummary(
            totalRecords = total,
            onTimeCount = onTime,
            lateCount = late,
            checkedOutCount = checkedOut,
            pendingSyncCount = pendingSync,
            onTimePercentage = onTimePct,
            avgLivenessScore = avgLiveness,
            departmentCounts = deptCounts
        )
    }
}
