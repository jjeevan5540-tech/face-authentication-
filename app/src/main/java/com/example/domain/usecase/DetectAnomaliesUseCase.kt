package com.example.domain.usecase

import com.example.data.model.AttendanceEntity

data class AnomalyDetectionResult(
    val hasAnomaly: Boolean,
    val anomalyType: String?, // e.g. "RAPID_ATTEMPT", "OFF_HOURS", "MOCK_LOCATION", "LOW_LIVENESS"
    val severity: String, // "LOW", "MEDIUM", "HIGH"
    val confidence: Float,
    val description: String
)

class DetectAnomaliesUseCase {

    operator fun invoke(
        candidateLog: AttendanceEntity,
        recentLogsForEmployee: List<AttendanceEntity>
    ): AnomalyDetectionResult {
        // 1. Check for mock location
        if (candidateLog.isMockLocation) {
            return AnomalyDetectionResult(
                hasAnomaly = true,
                anomalyType = "MOCK_LOCATION_DETECTED",
                severity = "HIGH",
                confidence = 0.99f,
                description = "Spoofed / Mock GPS provider was detected on client device."
            )
        }

        // 2. Check for low liveness score
        if (candidateLog.livenessScore < 0.70f) {
            return AnomalyDetectionResult(
                hasAnomaly = true,
                anomalyType = "LOW_LIVENESS_SUSPICION",
                severity = "HIGH",
                confidence = 0.92f,
                description = "Liveness score (${(candidateLog.livenessScore * 100).toInt()}%) below anti-spoof threshold."
            )
        }

        // 3. Rapid succession attempts (< 60s)
        val lastLog = recentLogsForEmployee.maxByOrNull { it.timestamp }
        if (lastLog != null) {
            val diffSec = (candidateLog.timestamp - lastLog.timestamp) / 1000
            if (diffSec < 60 && lastLog.type == candidateLog.type) {
                return AnomalyDetectionResult(
                    hasAnomaly = true,
                    anomalyType = "RAPID_SUCCESSION_ATTEMPT",
                    severity = "MEDIUM",
                    confidence = 0.85f,
                    description = "Repeated $candidateLog.type within ${diffSec}s."
                )
            }
        }

        return AnomalyDetectionResult(
            hasAnomaly = false,
            anomalyType = null,
            severity = "LOW",
            confidence = 1.0f,
            description = "Normal biometric attendance signature verified."
        )
    }
}
