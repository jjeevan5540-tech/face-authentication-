package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceEntity
import com.example.data.model.EmployeeEntity
import com.example.ui.components.AuthResultDialog
import com.example.ui.components.CameraFaceScannerView
import com.example.ui.components.GeminiAiBriefingCard
import com.example.ui.components.LivePresenceRadarCard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.VervenestOrange
import com.example.ui.viewmodel.AuthResultState
import com.example.ui.viewmodel.AuthType
import com.example.util.ImageUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScannerScreen(
    authType: AuthType,
    onAuthTypeChanged: (AuthType) -> Unit,
    authResultState: AuthResultState,
    employees: List<EmployeeEntity>,
    recentAttendance: List<AttendanceEntity>,
    onTriggerScan: (overrideCode: String?, bitmap: Bitmap?) -> Unit,
    onResetResult: () -> Unit,
    onOpenEnrolFace: () -> Unit = {},
    activeInOfficeCount: Int = 0,
    departmentPresence: Map<String, Pair<Int, Int>> = emptyMap(),
    aiBriefingText: String? = null,
    onRefreshBriefing: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedEmployeeOverride by remember { mutableStateOf<EmployeeEntity?>(null) }
    var showDropdownMenu by remember { mutableStateOf(false) }
    var activityFilter by remember { mutableStateOf("ALL") } // "ALL", "IN_OFFICE", "CHECK_OUT"

    val isScanning = authResultState is AuthResultState.Scanning

    // Camera launcher for live snapshot verification
    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            onTriggerScan(selectedEmployeeOverride?.employeeCode, bitmap)
        }
    }

    // Gallery launcher for photo verification
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val bitmap = ImageUtils.uriToBitmap(context, uri)
                if (bitmap != null) {
                    onTriggerScan(selectedEmployeeOverride?.employeeCode, bitmap)
                }
            }
        }
    }

    val filteredLogs = remember(recentAttendance, activityFilter) {
        when (activityFilter) {
            "IN_OFFICE" -> recentAttendance.filter { it.type == "CHECK_IN" }
            "CHECK_OUT" -> recentAttendance.filter { it.type == "CHECK_OUT" }
            else -> recentAttendance
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))

            // Check-in / Check-out Mode Selector Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFF1E293B))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // CHECK IN BUTTON
                Button(
                    onClick = { onAuthTypeChanged(AuthType.CHECK_IN) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("mode_check_in"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (authType == AuthType.CHECK_IN) ElectricCyan else Color.Transparent
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Login,
                            contentDescription = "Check In",
                            tint = if (authType == AuthType.CHECK_IN) Color.Black else Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "OFFICE CHECK-IN",
                            fontWeight = FontWeight.ExtraBold,
                            color = if (authType == AuthType.CHECK_IN) Color.Black else Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }
                }

                // CHECK OUT BUTTON
                Button(
                    onClick = { onAuthTypeChanged(AuthType.CHECK_OUT) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("mode_check_out"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (authType == AuthType.CHECK_OUT) Color(0xFFF59E0B) else Color.Transparent
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Check Out",
                            tint = if (authType == AuthType.CHECK_OUT) Color.Black else Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "OFFICE CHECK-OUT",
                            fontWeight = FontWeight.ExtraBold,
                            color = if (authType == AuthType.CHECK_OUT) Color.Black else Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Camera Scanner Viewport
        item {
            CameraFaceScannerView(
                isScanning = isScanning,
                onScanTriggered = { liveBitmap ->
                    onTriggerScan(selectedEmployeeOverride?.employeeCode, liveBitmap)
                }
            )
        }

        // Live Real-Time Face Snapshot Verify Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { takePhotoLauncher.launch(null) },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("snap_live_verify_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Live Selfie Verify", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                Button(
                    onClick = { pickImageLauncher.launch("image/*") },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("pick_image_verify_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f)),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload Face Image", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        // Face Selector Quick Target Option (For testing specific employee face match)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E293B))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
                    .clickable { showDropdownMenu = true }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("employee_target_selector")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Select Employee",
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "FACE TARGET EMBEDDING",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp
                            )
                            Text(
                                text = selectedEmployeeOverride?.let { "${it.fullName} (${it.employeeCode})" }
                                    ?: "Auto-Detect Match (Any Vervenest Employee)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Select",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp)
                    )
                }

                DropdownMenu(
                    expanded = showDropdownMenu,
                    onDismissRequest = { showDropdownMenu = false },
                    modifier = Modifier.background(Color(0xFF1E293B))
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "✨ Biometric Match Engine (Auto-Identify Enrolled Face)",
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        onClick = {
                            selectedEmployeeOverride = null
                            showDropdownMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "🚫 Unenrolled Person (Simulate Rejection / No Match)",
                                color = Color(0xFFEF4444),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        onClick = {
                            selectedEmployeeOverride = EmployeeEntity(
                                employeeCode = "UNKNOWN_UNENROLLED_GUEST",
                                fullName = "Unenrolled Guest",
                                department = "External / Unknown",
                                designation = "Visitor",
                                email = "guest@unknown.com",
                                faceVectorJson = ""
                            )
                            showDropdownMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "➕ Enrol New Face / Add Real Person",
                                color = EmeraldGreen,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        onClick = {
                            showDropdownMenu = false
                            onOpenEnrolFace()
                        }
                    )
                    employees.forEach { emp ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${emp.fullName} (${emp.employeeCode} - ${emp.department})",
                                    color = Color.White
                                )
                            },
                            onClick = {
                                selectedEmployeeOverride = emp
                                showDropdownMenu = false
                            }
                        )
                    }
                }
            }
        }

        // 1. LIVE FLOOR PRESENCE RADAR & CAPACITY METER (Replaces legacy static stats)
        item {
            LivePresenceRadarCard(
                activeCount = if (activeInOfficeCount > 0) activeInOfficeCount else recentAttendance.count { it.type == "CHECK_IN" },
                totalEmployees = if (employees.isNotEmpty()) employees.size else 5,
                departmentPresence = departmentPresence
            )
        }

        // 2. GEMINI AI SHIFT BRIEFING & INTELLIGENCE CARD
        item {
            GeminiAiBriefingCard(
                aiBriefingText = aiBriefingText,
                onRefreshBriefing = onRefreshBriefing,
                punctualityScore = 98
            )
        }

        // 3. ENROLLED-ONLY PIPELINE BADGE
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldGreen)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AUTONOMOUS BIOMETRIC ADAPTATION",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreen,
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF0F172A))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "AUTO-DRIFT ON",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Face vectors dynamically self-update upon verified scans (>0.90 confidence) to compensate for natural aging, facial hair, and lighting changes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // 4. LIVE ACTIVITY STREAM WITH INTERACTIVE FILTER PILLS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Live Activity Stream",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // All pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activityFilter == "ALL") ElectricCyan.copy(alpha = 0.2f) else Color(0xFF1E293B))
                            .border(1.dp, if (activityFilter == "ALL") ElectricCyan else Color(0xFF334155), RoundedCornerShape(8.dp))
                            .clickable { activityFilter = "ALL" }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("All (${recentAttendance.size})", color = if (activityFilter == "ALL") ElectricCyan else Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    // In-Office pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activityFilter == "IN_OFFICE") EmeraldGreen.copy(alpha = 0.2f) else Color(0xFF1E293B))
                            .border(1.dp, if (activityFilter == "IN_OFFICE") EmeraldGreen else Color(0xFF334155), RoundedCornerShape(8.dp))
                            .clickable { activityFilter = "IN_OFFICE" }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("In-Office", color = if (activityFilter == "IN_OFFICE") EmeraldGreen else Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Recent Activity Feed List
        items(filteredLogs) { log ->
            AttendanceCard(log = log)
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Modal popup dialog when scan result arrives
    if (authResultState is AuthResultState.Success || authResultState is AuthResultState.Error) {
        val successLog = (authResultState as? AuthResultState.Success)?.log
        val errorMsg = (authResultState as? AuthResultState.Error)?.message

        AuthResultDialog(
            attendanceLog = successLog,
            errorMessage = errorMsg,
            onDismiss = onResetResult
        )
    }
}

@Composable
fun AttendanceCard(log: AttendanceEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E293B)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (log.type == "CHECK_IN") EmeraldGreen.copy(alpha = 0.15f)
                            else Color(0xFFF59E0B).copy(alpha = 0.15f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (log.type == "CHECK_IN") Icons.AutoMirrored.Filled.Login else Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = log.type,
                        tint = if (log.type == "CHECK_IN") EmeraldGreen else Color(0xFFF59E0B),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = log.employeeName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${log.department} • ${log.employeeCode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(log.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (log.status == "ON_TIME") EmeraldGreen.copy(alpha = 0.2f)
                                else Color(0xFF334155)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = log.status,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (log.status == "ON_TIME") EmeraldGreen else Color(0xFFCBD5E1),
                            fontSize = 9.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0F172A))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${(log.confidenceScore * 100).toInt()}% match",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}
