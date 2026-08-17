package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.components.BottomNavBar
import com.example.ui.components.HeaderBar
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.EmployeesScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.ShiftManagementScreen
import com.example.ui.theme.DarkCanvasBg
import com.example.ui.theme.VervenestTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.NavigationTab

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            VervenestTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkCanvasBg
                ) {
                    MainAppContent(viewModel = viewModel)
                }
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_RUNNING_LOW || level >= TRIM_MEMORY_MODERATE) {
            System.gc()
        }
    }
}

@Composable
fun MainAppContent(viewModel: MainViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val authType by viewModel.authType.collectAsStateWithLifecycle()
    val authResultState by viewModel.authResultState.collectAsStateWithLifecycle()
    val employees by viewModel.employees.collectAsStateWithLifecycle()
    val recentAttendance by viewModel.attendanceLogs.collectAsStateWithLifecycle()
    val filteredAttendance by viewModel.filteredAttendanceLogs.collectAsStateWithLifecycle()
    val selectedDeptFilter by viewModel.selectedDeptFilter.collectAsStateWithLifecycle()
    val showRegisterDialog by viewModel.showRegisterDialog.collectAsStateWithLifecycle()
    val registrationMessage by viewModel.registrationMessage.collectAsStateWithLifecycle()

    val isLivenessEnabled by viewModel.isLivenessEnabled.collectAsStateWithLifecycle()
    val isGeoFenceEnabled by viewModel.isGeoFenceEnabled.collectAsStateWithLifecycle()
    val activeInOfficeEmployees by viewModel.activeInOfficeEmployees.collectAsStateWithLifecycle()
    val departmentPresence by viewModel.departmentPresence.collectAsStateWithLifecycle()
    val handoverNotes by viewModel.handoverNotes.collectAsStateWithLifecycle()

    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val settingsState by viewModel.settingsUiState.collectAsStateWithLifecycle()
    val shifts by viewModel.shifts.collectAsStateWithLifecycle()
    val geminiInsightText by viewModel.geminiInsightText.collectAsStateWithLifecycle()
    val pinRequired by viewModel.pinVerificationRequired.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            HeaderBar(
                isLivenessActive = isLivenessEnabled,
                isGeoFenceActive = isGeoFenceEnabled
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { viewModel.selectTab(it) }
            )
        },
        containerColor = if (isDarkTheme) DarkCanvasBg else androidx.compose.ui.graphics.Color(0xFFF8FAFC)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(if (isDarkTheme) DarkCanvasBg else androidx.compose.ui.graphics.Color(0xFFF8FAFC))
        ) {
            when (selectedTab) {
                NavigationTab.SCANNER -> {
                    ScannerScreen(
                        authType = authType,
                        onAuthTypeChanged = { viewModel.setAuthType(it) },
                        authResultState = authResultState,
                        employees = employees,
                        recentAttendance = recentAttendance,
                        onTriggerScan = { overrideCode, bitmap ->
                            viewModel.triggerFaceAuthentication(bitmap = bitmap, overrideEmployeeCode = overrideCode)
                        },
                        onResetResult = { viewModel.resetAuthResult() },
                        onOpenEnrolFace = {
                            viewModel.selectTab(NavigationTab.EMPLOYEES)
                            viewModel.setShowRegisterDialog(true)
                        },
                        activeInOfficeCount = activeInOfficeEmployees.size,
                        departmentPresence = departmentPresence,
                        aiBriefingText = geminiInsightText,
                        onRefreshBriefing = { viewModel.requestGeminiInsights() }
                    )
                }

                NavigationTab.EMPLOYEES -> {
                    EmployeesScreen(
                        employees = employees,
                        showRegisterDialog = showRegisterDialog,
                        registrationMessage = registrationMessage,
                        onOpenRegisterDialog = { viewModel.setShowRegisterDialog(true) },
                        onCloseRegisterDialog = { viewModel.setShowRegisterDialog(false) },
                        onRegisterEmployee = { code, name, dept, desig, email, photoBase64, customBitmap ->
                            viewModel.registerNewEmployee(code, name, dept, desig, email, photoBase64, customBitmap)
                        },
                        onImportCsvSubmitted = { csvText ->
                            viewModel.importEmployeesCsv(csvText)
                        },
                        onUpdateEmployee = { updatedEmployee, customBitmap ->
                            viewModel.updateEmployee(updatedEmployee, customBitmap)
                        },
                        onDeleteEmployee = { code ->
                            viewModel.deleteEmployee(code)
                        }
                    )
                }

                NavigationTab.SHIFTS -> {
                    ShiftManagementScreen(
                        shifts = shifts,
                        handoverNotes = handoverNotes,
                        onAddShift = { viewModel.addShift(it) },
                        onDeleteShift = { viewModel.removeShift(it) },
                        onAddHandoverNote = { shift, author, note, prio ->
                            viewModel.addHandoverNote(shift, author, note, prio)
                        }
                    )
                }

                NavigationTab.ANALYTICS -> {
                    AnalyticsScreen(
                        attendanceLogs = filteredAttendance,
                        selectedDeptFilter = selectedDeptFilter,
                        onDeptFilterSelected = { viewModel.setDepartmentFilter(it) },
                        onSyncLogsTriggered = { viewModel.syncOfflineAttendanceLogs() }
                    )
                }

                NavigationTab.SETTINGS -> {
                    com.example.ui.screens.settings.SettingsScreen(
                        state = settingsState,
                        actions = object : com.example.ui.screens.settings.SettingsActions {
                            override fun onToggleTheme() {
                                viewModel.toggleTheme()
                            }
                            override fun onEditProfile() {
                                viewModel.selectTab(NavigationTab.EMPLOYEES)
                            }
                            override fun onSetRecognitionStrictness(value: com.example.ui.screens.settings.RecognitionStrictness) {
                                viewModel.updateSettingsState { it.copy(recognitionStrictness = value) }
                            }
                            override fun onToggleLivenessCheck(enabled: Boolean) {
                                viewModel.setLivenessEnabled(enabled)
                                viewModel.updateSettingsState { it.copy(livenessCheckEnabled = enabled) }
                            }
                            override fun onToggleAutoCheckout(enabled: Boolean) {
                                viewModel.updateSettingsState { it.copy(autoCheckoutEnabled = enabled) }
                            }
                            override fun onAutoCheckoutHoursChange(hours: Float) {
                                viewModel.updateSettingsState { it.copy(autoCheckoutHours = hours) }
                            }
                            override fun onToggleManualFallback(enabled: Boolean) {
                                viewModel.updateSettingsState { it.copy(manualFallbackEnabled = enabled) }
                            }
                            override fun onToggleCheckInReminders(enabled: Boolean) {
                                viewModel.updateSettingsState { it.copy(checkInRemindersEnabled = enabled) }
                            }
                            override fun onSetSyncFrequency(value: com.example.ui.screens.settings.SyncFrequency) {
                                viewModel.updateSettingsState { it.copy(syncFrequency = value) }
                            }
                            override fun onOfflineCacheDaysChange(value: Float) {
                                viewModel.updateSettingsState { it.copy(offlineCacheDays = value) }
                            }
                            override fun onExportCsv() {
                                viewModel.exportAttendanceCsv()
                            }
                            override fun onExportPdf() {
                                viewModel.exportAttendancePdf()
                            }
                            override fun onClearCsvResult() {
                                viewModel.clearCsvExportResult()
                            }
                            override fun onClearPdfResult() {
                                viewModel.updateSettingsState { it.copy(pdfResult = null) }
                            }
                            override fun onClearExportError() {
                                viewModel.updateSettingsState { it.copy(exportError = null) }
                            }
                            override fun onToggleAppLock(enabled: Boolean) {
                                viewModel.updateSettingsState { it.copy(appLockEnabled = enabled) }
                            }
                            override fun onSessionTimeoutChange(value: Float) {
                                viewModel.updateSettingsState { it.copy(sessionTimeoutMinutes = value) }
                            }
                            override fun onDataRetentionChange(value: Float) {
                                viewModel.updateSettingsState { it.copy(dataRetentionDays = value) }
                            }
                            override fun onViewPrivacyPolicy() {
                                // Handled in UI
                            }
                            override fun onClearLocalCache() {
                                viewModel.syncOfflineAttendanceLogs()
                            }
                            override fun onOpenAbout() {
                                // Handled in UI
                            }
                            override fun onOpenHelp() {
                                // Handled in UI
                            }
                        }
                    )
                }
            }

            if (pinRequired) {
                com.example.ui.components.PinVerificationDialog(
                    confidenceScore = 0.82f,
                    onPinSubmitted = { viewModel.verifyPinAndComplete(it) },
                    onDismiss = { viewModel.verifyPinAndComplete("0000") }
                )
            }
        }
    }
}
