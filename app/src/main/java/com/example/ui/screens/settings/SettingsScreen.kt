package com.example.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.VervenestBlue
import com.example.ui.theme.VervenestOrange

/**
 * Callbacks bundled into one interface so the screen signature stays
 * readable as more settings get added — extend this instead of adding
 * more loose lambda parameters to SettingsScreen().
 */
interface SettingsActions {
    fun onToggleTheme()
    fun onEditProfile()
    fun onSetRecognitionStrictness(value: RecognitionStrictness)
    fun onToggleLivenessCheck(enabled: Boolean)
    fun onToggleAutoCheckout(enabled: Boolean)
    fun onAutoCheckoutHoursChange(hours: Float)
    fun onToggleManualFallback(enabled: Boolean)
    fun onToggleCheckInReminders(enabled: Boolean)
    fun onSetSyncFrequency(value: SyncFrequency)
    fun onOfflineCacheDaysChange(value: Float)
    fun onExportCsv()
    fun onExportPdf()
    fun onClearCsvResult()
    fun onClearPdfResult()
    fun onClearExportError()
    fun onToggleAppLock(enabled: Boolean)
    fun onSessionTimeoutChange(value: Float)
    fun onDataRetentionChange(value: Float)
    fun onViewPrivacyPolicy()
    fun onClearLocalCache()
    fun onOpenAbout()
    fun onOpenHelp()
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    actions: SettingsActions,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ---------------- Appearance ----------------
        item {
            SettingsSectionHeader("Appearance")
            SettingsGroupCard {
                SettingsToggleRow(
                    icon = if (state.isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                    iconTint = VervenestBlue,
                    title = "App Appearance Mode",
                    subtitle = if (state.isDarkTheme) "Dark OLED High-Contrast Canvas" else "Light Professional Canvas",
                    checked = state.isDarkTheme,
                    onCheckedChange = { actions.onToggleTheme() }
                )
            }
        }

        // ---------------- Profile ----------------
        item {
            SettingsSectionHeader("Profile")
            SettingsGroupCard {
                SettingsNavRow(
                    icon = Icons.Default.Person,
                    iconTint = VervenestBlue,
                    title = state.profile.name.ifBlank { "Set up profile" },
                    subtitle = listOf(state.profile.employeeCode, state.profile.department, state.profile.designation)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                        .ifBlank { "Employee code, department, designation" },
                    onClick = actions::onEditProfile
                )
            }
        }

        // ---------------- Recognition & Attendance ----------------
        item {
            SettingsSectionHeader("Recognition & Attendance")
            SettingsGroupCard {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Icon(Icons.Default.Face, contentDescription = null, tint = VervenestBlue, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Face Match Strictness", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SingleChoiceSegmented(
                        options = RecognitionStrictness.entries.toList(),
                        selected = state.recognitionStrictness,
                        label = { it.label },
                        onSelect = actions::onSetRecognitionStrictness
                    )
                }
                SettingsDivider()
                SettingsToggleRow(
                    icon = Icons.Default.RemoveRedEye,
                    iconTint = VervenestBlue,
                    title = "Liveness Detection",
                    subtitle = "Require blink / head-turn to prevent photo spoofing",
                    checked = state.livenessCheckEnabled,
                    onCheckedChange = actions::onToggleLivenessCheck
                )
                SettingsDivider()
                SettingsToggleRow(
                    icon = Icons.Default.Timer,
                    iconTint = VervenestOrange,
                    title = "Auto Check-out",
                    subtitle = "Automatically clock out after ${state.autoCheckoutHours.toInt()}h of inactivity",
                    checked = state.autoCheckoutEnabled,
                    onCheckedChange = actions::onToggleAutoCheckout
                )
                if (state.autoCheckoutEnabled) {
                    SettingsSliderRow(
                        icon = Icons.Default.Schedule,
                        iconTint = VervenestOrange,
                        title = "Auto Check-out After",
                        valueLabel = "${state.autoCheckoutHours.toInt()} hrs",
                        value = state.autoCheckoutHours,
                        onValueChange = actions::onAutoCheckoutHoursChange,
                        valueRange = 4f..14f
                    )
                }
                SettingsDivider()
                SettingsToggleRow(
                    icon = Icons.Default.PanTool,
                    iconTint = VervenestBlue,
                    title = "Manual Fallback Check-in",
                    subtitle = "Allow manager override when face auth fails repeatedly",
                    checked = state.manualFallbackEnabled,
                    onCheckedChange = actions::onToggleManualFallback
                )
            }
        }

        // ---------------- Notifications ----------------
        item {
            SettingsSectionHeader("Notifications")
            SettingsGroupCard {
                SettingsToggleRow(Icons.Default.NotificationsActive, VervenestBlue, "Check-in / Check-out Reminders", null, state.checkInRemindersEnabled, actions::onToggleCheckInReminders)
            }
        }

        // ---------------- Data & Export ----------------
        item {
            SettingsSectionHeader("Data & Export")
            SettingsGroupCard {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Icon(Icons.Default.Sync, contentDescription = null, tint = VervenestBlue, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Sync Frequency", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SingleChoiceSegmented(
                        options = SyncFrequency.entries.toList(),
                        selected = state.syncFrequency,
                        label = { it.label },
                        onSelect = actions::onSetSyncFrequency
                    )
                }
                SettingsDivider()
                SettingsSliderRow(
                    icon = Icons.Default.Storage,
                    iconTint = VervenestOrange,
                    title = "Offline Cache Duration",
                    valueLabel = "${state.offlineCacheDays.toInt()} days",
                    value = state.offlineCacheDays,
                    onValueChange = actions::onOfflineCacheDaysChange,
                    valueRange = 1f..30f
                )
                SettingsDivider()
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Export Verified Attendance Ledger", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = actions::onExportCsv,
                            enabled = !state.exportInProgress,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export CSV")
                        }
                        OutlinedButton(
                            onClick = actions::onExportPdf,
                            enabled = !state.exportInProgress,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export PDF")
                        }
                    }
                    if (state.exportInProgress) {
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
                SettingsDivider()
                SettingsNavRow(
                    icon = Icons.Default.DeleteSweep,
                    iconTint = MaterialTheme.colorScheme.error,
                    title = "Clear Local Cache",
                    subtitle = "Removes cached logs not yet synced",
                    onClick = actions::onClearLocalCache
                )
            }
        }

        // ---------------- Security & Privacy ----------------
        item {
            SettingsSectionHeader("Security & Privacy")
            SettingsGroupCard {
                SettingsToggleRow(Icons.Default.Lock, VervenestBlue, "App Lock", "Require PIN/biometric to open the app", state.appLockEnabled, actions::onToggleAppLock)
                SettingsDivider()
                SettingsSliderRow(
                    icon = Icons.Default.HourglassBottom,
                    iconTint = VervenestOrange,
                    title = "Session Timeout",
                    valueLabel = "${state.sessionTimeoutMinutes.toInt()} min",
                    value = state.sessionTimeoutMinutes,
                    onValueChange = actions::onSessionTimeoutChange,
                    valueRange = 1f..60f
                )
                SettingsDivider()
                SettingsSliderRow(
                    icon = Icons.Default.History,
                    iconTint = VervenestOrange,
                    title = "Biometric & Location Data Retention",
                    valueLabel = "${state.dataRetentionDays.toInt()} days",
                    value = state.dataRetentionDays,
                    onValueChange = actions::onDataRetentionChange,
                    valueRange = 30f..365f
                )
                SettingsDivider()
                SettingsNavRow(
                    icon = Icons.Default.PrivacyTip,
                    iconTint = EmeraldGreen,
                    title = "Privacy Policy & Consent",
                    subtitle = "How your face data and location are used",
                    onClick = actions::onViewPrivacyPolicy
                )
            }
        }

        // ---------------- About ----------------
        item {
            SettingsSectionHeader("About & Support")
            SettingsGroupCard {
                SettingsNavRow(Icons.Default.HelpOutline, VervenestBlue, "Help & FAQ", null, actions::onOpenHelp)
                SettingsDivider()
                SettingsNavRow(Icons.Default.Info, VervenestBlue, "About Vervenest", "Version, licenses, terms of service", actions::onOpenAbout)
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun <T> SingleChoiceSegmented(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            OutlinedButton(
                onClick = { onSelect(option) },
                modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                colors = if (isSelected) {
                    ButtonDefaults.outlinedButtonColors(
                        containerColor = VervenestBlue,
                        contentColor = androidx.compose.ui.graphics.Color.White
                    )
                } else {
                    ButtonDefaults.outlinedButtonColors()
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(label(option), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
