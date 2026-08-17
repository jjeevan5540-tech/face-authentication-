package com.example.ui.screens.settings

import java.io.File

/**
 * Face-match strictness. Lower = stricter (fewer false accepts),
 * higher = more lenient (fewer false rejects, more false accepts).
 */
enum class RecognitionStrictness(val label: String, val threshold: Float) {
    STRICT("Strict", 0.85f),
    BALANCED("Balanced", 0.70f),
    LENIENT("Lenient", 0.55f)
}

enum class SyncFrequency(val label: String) {
    WIFI_ONLY("WiFi only"),
    ALWAYS("Always (uses mobile data)"),
    MANUAL("Manual sync only")
}

data class EmployeeProfile(
    val name: String,
    val employeeCode: String,
    val department: String,
    val designation: String
)

data class SettingsUiState(
    // Appearance
    val isDarkTheme: Boolean = true,

    // Profile
    val profile: EmployeeProfile = EmployeeProfile("Rajesh Sharma", "VT-101", "Engineering", "Lead Architect"),

    // Recognition & Attendance
    val recognitionStrictness: RecognitionStrictness = RecognitionStrictness.BALANCED,
    val livenessCheckEnabled: Boolean = true,
    val autoCheckoutEnabled: Boolean = true,
    val autoCheckoutHours: Float = 10f,
    val manualFallbackEnabled: Boolean = true,

    // Notifications
    val checkInRemindersEnabled: Boolean = true,

    // Data & Export
    val syncFrequency: SyncFrequency = SyncFrequency.WIFI_ONLY,
    val offlineCacheDays: Float = 7f,
    val exportInProgress: Boolean = false,
    val csvResult: String? = null,
    val pdfResult: File? = null,
    val exportError: String? = null,

    // Security & Privacy
    val appLockEnabled: Boolean = false,
    val sessionTimeoutMinutes: Float = 15f,
    val dataRetentionDays: Float = 90f
)

sealed class SaveState {
    object Idle : SaveState()
    object Saved : SaveState()
    data class Error(val message: String) : SaveState()
}
