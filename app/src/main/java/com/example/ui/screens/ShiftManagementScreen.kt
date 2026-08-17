package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ShiftEntity
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.VervenestBlue
import com.example.ui.theme.VervenestOrange
import com.example.ui.viewmodel.ShiftHandoverNote
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ShiftManagementScreen(
    shifts: List<ShiftEntity>,
    handoverNotes: List<ShiftHandoverNote> = emptyList(),
    onAddShift: (ShiftEntity) -> Unit,
    onDeleteShift: (String) -> Unit,
    onAddHandoverNote: (shiftName: String, authorName: String, note: String, priority: String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableStateOf("SHIFTS") } // "SHIFTS" or "HANDOVERS"
    var showAddShiftDialog by remember { mutableStateOf(false) }
    var showAddHandoverDialog by remember { mutableStateOf(false) }

    // Add shift inputs
    var shiftIdInput by remember { mutableStateOf("") }
    var shiftNameInput by remember { mutableStateOf("") }
    var startHourInput by remember { mutableStateOf("9") }
    var endHourInput by remember { mutableStateOf("17") }
    var graceMinutesInput by remember { mutableStateOf("15") }

    // Add handover note inputs
    var noteShiftInput by remember { mutableStateOf("Morning Shift") }
    var noteAuthorInput by remember { mutableStateOf("Lead Supervisor") }
    var noteTextInput by remember { mutableStateOf("") }
    var notePriorityInput by remember { mutableStateOf("NORMAL") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))

                // Section Toggle Pill (Shift Rosters vs Digital Handover Logs)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color(0xFF1E293B))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = { selectedSection = "SHIFTS" },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedSection == "SHIFTS") VervenestBlue else Color.Transparent
                        )
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Shift Rosters", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }

                    Button(
                        onClick = { selectedSection = "HANDOVERS" },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedSection == "HANDOVERS") VervenestOrange else Color.Transparent
                        )
                    ) {
                        Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Digital Handover", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }

            if (selectedSection == "SHIFTS") {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Shift Roster Management",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Configure operating hours and late grace windows",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8)
                            )
                        }

                        Button(
                            onClick = { showAddShiftDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = VervenestBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Shift", fontSize = 11.sp)
                        }
                    }
                }

                items(shifts) { shift ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF1E2D4A), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(VervenestBlue.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = VervenestBlue)
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = shift.shiftName,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Hours: ${String.format("%02d:00", shift.startHour)} - ${String.format("%02d:00", shift.endHour)} • Late Grace: ${shift.lateAfterMinutes}m",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }

                            IconButton(onClick = { onDeleteShift(shift.shiftId) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444))
                            }
                        }
                    }
                }
            } else {
                // HANDOVERS SECTION
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Shift Handover Logbook",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Digital operational logs and shift transition notes",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8)
                            )
                        }

                        Button(
                            onClick = { showAddHandoverDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = VervenestOrange),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Note", fontSize = 11.sp)
                        }
                    }
                }

                if (handoverNotes.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                        ) {
                            Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                Text("No handover notes posted yet. Tap 'Add Note' to create one.", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            }
                        }
                    }
                } else {
                    items(handoverNotes) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (note.priority == "URGENT") Color(0xFFEF4444) else ElectricCyan)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = note.shiftName.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (note.priority == "URGENT") Color(0xFFEF4444) else ElectricCyan,
                                            fontSize = 10.sp
                                        )
                                    }

                                    Text(
                                        text = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(note.timestamp)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = note.note,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    lineHeight = 20.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "By: ${note.authorName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Add Shift Dialog
        if (showAddShiftDialog) {
            AlertDialog(
                onDismissRequest = { showAddShiftDialog = false },
                title = { Text("Add Shift Schedule", color = Color.White, fontWeight = FontWeight.Bold) },
                containerColor = Color(0xFF1E293B),
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = shiftIdInput,
                            onValueChange = { shiftIdInput = it },
                            label = { Text("Shift Code (e.g. SHIFT_FLEXI)") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = shiftNameInput,
                            onValueChange = { shiftNameInput = it },
                            label = { Text("Shift Name") },
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = startHourInput,
                                onValueChange = { startHourInput = it },
                                label = { Text("Start (0-23)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = endHourInput,
                                onValueChange = { endHourInput = it },
                                label = { Text("End (0-23)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val startH = startHourInput.toIntOrNull() ?: 9
                            val endH = endHourInput.toIntOrNull() ?: 17
                            val grace = graceMinutesInput.toIntOrNull() ?: 15
                            if (shiftIdInput.isNotBlank() && shiftNameInput.isNotBlank()) {
                                onAddShift(
                                    ShiftEntity(
                                        shiftId = shiftIdInput.trim().uppercase(),
                                        shiftName = shiftNameInput.trim(),
                                        startHour = startH,
                                        endHour = endH,
                                        lateAfterMinutes = grace
                                    )
                                )
                                showAddShiftDialog = false
                                shiftIdInput = ""
                                shiftNameInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VervenestBlue)
                    ) {
                        Text("Save Shift")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddShiftDialog = false }) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                }
            )
        }

        // Add Handover Note Dialog
        if (showAddHandoverDialog) {
            AlertDialog(
                onDismissRequest = { showAddHandoverDialog = false },
                title = { Text("Post Shift Handover Note", color = Color.White, fontWeight = FontWeight.Bold) },
                containerColor = Color(0xFF1E293B),
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = noteShiftInput,
                            onValueChange = { noteShiftInput = it },
                            label = { Text("Shift (e.g. Morning Shift)") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = noteAuthorInput,
                            onValueChange = { noteAuthorInput = it },
                            label = { Text("Author / Supervisor Name") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = noteTextInput,
                            onValueChange = { noteTextInput = it },
                            label = { Text("Handover Remarks / Action Items") },
                            minLines = 3
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (noteTextInput.isNotBlank()) {
                                onAddHandoverNote(noteShiftInput, noteAuthorInput, noteTextInput, notePriorityInput)
                                showAddHandoverDialog = false
                                noteTextInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VervenestOrange)
                    ) {
                        Text("Post Log")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddHandoverDialog = false }) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                }
            )
        }
    }
}
