package com.example

import com.example.data.model.AttendanceEntity
import com.example.domain.AttendanceStateMachine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AttendanceStateMachineTest {

    @Test
    fun `first time check in is valid and accepted`() {
        val eval = AttendanceStateMachine.evaluateAttendanceAttempt(
            lastAttendance = null,
            requestedType = "CHECK_IN",
            currentTimeMillis = 1722484800000L // 9:20 AM UTC / local
        )

        assertTrue(eval.isValidAttempt)
        assertTrue(eval.calculatedStatus == "ON_TIME" || eval.calculatedStatus == "LATE")
    }

    @Test
    fun `duplicate check in within cooldown period is rejected`() {
        val now = 10000000L
        val lastAttendance = AttendanceEntity(
            employeeCode = "VT-101",
            employeeName = "Rajesh Sharma",
            department = "Engineering",
            timestamp = now - 2000L, // 2 seconds ago
            type = "CHECK_IN"
        )

        val eval = AttendanceStateMachine.evaluateAttendanceAttempt(
            lastAttendance = lastAttendance,
            requestedType = "CHECK_IN",
            currentTimeMillis = now
        )

        assertFalse("Duplicate check-in within cooldown should be rejected", eval.isValidAttempt)
        assertEquals("DEBOUNCED", eval.calculatedStatus)
        assertTrue(eval.anomalyFlags.contains("DEBOUNCE_REPEAT_PREVENTED"))
    }

    @Test
    fun `check out is allowed and produces CHECKED_OUT status`() {
        val now = 10000000L
        val lastAttendance = AttendanceEntity(
            employeeCode = "VT-101",
            employeeName = "Rajesh Sharma",
            department = "Engineering",
            timestamp = now - (4 * 3600 * 1000L), // 4 hours ago
            type = "CHECK_IN"
        )

        val eval = AttendanceStateMachine.evaluateAttendanceAttempt(
            lastAttendance = lastAttendance,
            requestedType = "CHECK_OUT",
            currentTimeMillis = now
        )

        assertTrue(eval.isValidAttempt)
        assertEquals("CHECKED_OUT", eval.calculatedStatus)
    }
}
