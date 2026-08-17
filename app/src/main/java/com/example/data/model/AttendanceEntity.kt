package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_logs")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeCode: String,
    val employeeName: String,
    val department: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: String, // "CHECK_IN" or "CHECK_OUT"
    val confidenceScore: Float = 0.98f, // Face match score e.g. 0.985
    val livenessScore: Float = 0.99f, // Liveness score e.g. 0.995
    val distanceMeters: Float = 12.5f, // Distance from HQ in meters
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946,
    val isMockLocation: Boolean = false,
    val verificationMethod: String = "FACE_BIOMETRIC_3D", // "FACE_BIOMETRIC_3D", "OFFLINE_LOCAL", "PYTHON_SERVER_FACE_API"
    val status: String = "ON_TIME", // "ON_TIME", "LATE", "OVERTIME", "CHECKED_OUT"
    val anomalyFlags: String = "", // Comma-separated anomaly indicators e.g. "UNUSUAL_ATTENDANCE_TIME"
    val syncStatus: String = "SYNCED", // "PENDING", "SYNCING", "SYNCED", "FAILED"
    val isSyncedToBackend: Boolean = true,
    val shiftId: String = "SHIFT_MORNING",
    val blinkLivenessPass: Boolean = true,
    val embeddingDriftPercent: Float = 0.02f,
    val wifiSsidVerified: Boolean = true,
    val routeDeviationFlagged: Boolean = false
)
