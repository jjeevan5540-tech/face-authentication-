package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "audit_logs",
    indices = [
        Index(value = ["eventType"]),
        Index(value = ["timestamp"]),
        Index(value = ["employeeCode"])
    ]
)
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventType: String, // e.g. "FACE_AUTH_SUCCESS", "FACE_AUTH_FAILURE", "LIVENESS_FAILURE", "LOCATION_FAILURE", "CHECK_IN", "CHECK_OUT", "EMPLOYEE_ENROLLED", "SYNC_SUCCESS"
    val employeeCode: String = "",
    val employeeName: String = "",
    val details: String = "",
    val severity: String = "INFO", // "INFO", "WARN", "CRITICAL"
    val timestamp: Long = System.currentTimeMillis(),
    val ipOrDevice: String = "ANDROID_SECURE_CLIENT"
)
