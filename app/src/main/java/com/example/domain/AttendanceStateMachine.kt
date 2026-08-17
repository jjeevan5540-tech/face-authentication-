package com.example.domain

import com.example.data.model.AttendanceEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AttendanceStateEvaluation(
    val isValidAttempt: Boolean,
    val calculatedStatus: String, // "ON_TIME", "LATE", "CHECKED_OUT"
    val anomalyFlags: List<String>,
    val reason: String
)

object AttendanceStateMachine {

    const val DEBOUNCE_COOLDOWN_MILLIS = 30 * 60 * 1000L // 30 minutes debounce window
    const val MINIMUM_RETRY_COOLDOWN_MILLIS = 30 * 1000L // 30 seconds minimum between transitions

    /**
     * Validates candidate check-in or check-out attempt against last attendance record.
     */
    fun evaluateAttendanceAttempt(
        lastAttendance: AttendanceEntity?,
        requestedType: String, // "CHECK_IN" or "CHECK_OUT"
        currentTimeMillis: Long = System.currentTimeMillis(),
        customDebounceMillis: Long = DEBOUNCE_COOLDOWN_MILLIS
    ): AttendanceStateEvaluation {
        val anomalyFlags = mutableListOf<String>()

        if (lastAttendance != null) {
            val timeDiff = currentTimeMillis - lastAttendance.timestamp
            // Debounce duplicate attempt of same type within cooldown window
            if (timeDiff < customDebounceMillis && lastAttendance.type == requestedType) {
                anomalyFlags.add("DEBOUNCE_REPEAT_PREVENTED")
                val remainingMin = ((customDebounceMillis - timeDiff) / 60000L).coerceAtLeast(1)
                return AttendanceStateEvaluation(
                    isValidAttempt = false,
                    calculatedStatus = "DEBOUNCED",
                    anomalyFlags = anomalyFlags,
                    reason = "Attendance already marked for $requestedType. Debounce window active (${remainingMin}m remaining)."
                )
            }
            // Debounce rapid switching
            if (timeDiff < MINIMUM_RETRY_COOLDOWN_MILLIS) {
                anomalyFlags.add("RAPID_ATTENDANCE_ATTEMPT")
                return AttendanceStateEvaluation(
                    isValidAttempt = false,
                    calculatedStatus = "REJECTED_COOLDOWN",
                    anomalyFlags = anomalyFlags,
                    reason = "Please wait ${30 - (timeDiff / 1000)}s before logging another attendance transition."
                )
            }
        }

        val hourOfDay = SimpleDateFormat("HH", Locale.getDefault()).format(Date(currentTimeMillis)).toIntOrNull() ?: 9

        // Anomaly check for unusual check-in hours (e.g., before 6 AM or after 10 PM)
        if (hourOfDay < 6 || hourOfDay >= 22) {
            anomalyFlags.add("UNUSUAL_ATTENDANCE_TIME")
        }

        val calculatedStatus = if (requestedType == "CHECK_OUT") {
            "CHECKED_OUT"
        } else {
            if (hourOfDay < 10) "ON_TIME" else "LATE"
        }

        return AttendanceStateEvaluation(
            isValidAttempt = true,
            calculatedStatus = calculatedStatus,
            anomalyFlags = anomalyFlags,
            reason = "Attendance state transition valid: $requestedType ($calculatedStatus)"
        )
    }
}
