package com.example

import com.example.data.model.AttendanceEntity
import com.example.domain.usecase.DetectAnomaliesUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectAnomaliesUseCaseTest {

    private val useCase = DetectAnomaliesUseCase()

    @Test
    fun `detects mock location anomaly with high severity`() {
        val candidate = AttendanceEntity(
            employeeCode = "VT-101",
            employeeName = "Rajesh Sharma",
            department = "Engineering",
            isMockLocation = true,
            type = "CHECK_IN"
        )

        val result = useCase(candidate, emptyList())
        assertTrue(result.hasAnomaly)
        assertEquals("MOCK_LOCATION_DETECTED", result.anomalyType)
        assertEquals("HIGH", result.severity)
    }

    @Test
    fun `detects low liveness anomaly`() {
        val candidate = AttendanceEntity(
            employeeCode = "VT-101",
            employeeName = "Rajesh Sharma",
            department = "Engineering",
            livenessScore = 0.50f, // Suspicious low score
            type = "CHECK_IN"
        )

        val result = useCase(candidate, emptyList())
        assertTrue(result.hasAnomaly)
        assertEquals("LOW_LIVENESS_SUSPICION", result.anomalyType)
    }

    @Test
    fun `normal biometric attendance passes with no anomaly`() {
        val candidate = AttendanceEntity(
            employeeCode = "VT-101",
            employeeName = "Rajesh Sharma",
            department = "Engineering",
            livenessScore = 0.98f,
            isMockLocation = false,
            type = "CHECK_IN"
        )

        val result = useCase(candidate, emptyList())
        assertFalse(result.hasAnomaly)
    }
}
