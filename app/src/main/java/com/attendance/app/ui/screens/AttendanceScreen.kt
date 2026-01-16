package com.attendance.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.attendance.app.data.database.entities.AttendanceStatus
import com.attendance.app.ui.components.AttendanceStatusSelector
import com.attendance.app.ui.components.EmployeeAvatar
import com.attendance.app.viewmodel.EmployeeAttendanceState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    selectedDate: Long,
    attendanceList: List<EmployeeAttendanceState>,
    onDateChange: (Long) -> Unit,
    onMarkAttendance: (Long, AttendanceStatus) -> Unit,
    onRemoveAttendance: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val dayFormat = SimpleDateFormat("EEEE", Locale.getDefault())
    var showDatePicker by remember { mutableStateOf(false) }
    
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate
    )
    
    // Bulk action state
    var showBulkDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance") },
                actions = {
                    IconButton(onClick = { showBulkDialog = true }) {
                        Icon(Icons.Default.Checklist, contentDescription = "Bulk Mark")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Date selector
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                onClick = { showDatePicker = true }
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = dateFormat.format(Date(selectedDate)),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = dayFormat.format(Date(selectedDate)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Change Date",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            // Summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val fullCount = attendanceList.count { it.attendance == AttendanceStatus.FULL }
                val halfCount = attendanceList.count { it.attendance == AttendanceStatus.HALF }
                val absentCount = attendanceList.count { it.attendance == AttendanceStatus.ABSENT }
                val unmarkedCount = attendanceList.count { it.attendance == null }
                
                AttendanceSummaryChip("Full", fullCount, MaterialTheme.colorScheme.primary)
                AttendanceSummaryChip("Half", halfCount, MaterialTheme.colorScheme.secondary)
                AttendanceSummaryChip("Absent", absentCount, MaterialTheme.colorScheme.error)
                AttendanceSummaryChip("Unmarked", unmarkedCount, MaterialTheme.colorScheme.outline)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Employee list
            if (attendanceList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No employees to mark attendance",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(attendanceList, key = { it.employee.id }) { state ->
                        AttendanceEmployeeCard(
                            state = state,
                            onStatusSelected = { status ->
                                onMarkAttendance(state.employee.id, status)
                            },
                            onClear = { onRemoveAttendance(state.employee.id) }
                        )
                    }
                }
            }
        }
    }
    
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { onDateChange(it) }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    
    if (showBulkDialog) {
        BulkAttendanceDialog(
            unmarkedEmployees = attendanceList.filter { it.attendance == null },
            onDismiss = { showBulkDialog = false },
            onBulkMark = { employees, status ->
                employees.forEach { onMarkAttendance(it.employee.id, status) }
                showBulkDialog = false
            }
        )
    }
}

@Composable
fun AttendanceSummaryChip(
    label: String,
    count: Int,
    color: androidx.compose.ui.graphics.Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceEmployeeCard(
    state: EmployeeAttendanceState,
    onStatusSelected: (AttendanceStatus) -> Unit,
    onClear: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmployeeAvatar(name = state.employee.name, size = 40)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = state.employee.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                if (state.attendance != null) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            AttendanceStatusSelector(
                selectedStatus = state.attendance,
                onStatusSelected = onStatusSelected
            )
        }
    }
}

@Composable
fun BulkAttendanceDialog(
    unmarkedEmployees: List<EmployeeAttendanceState>,
    onDismiss: () -> Unit,
    onBulkMark: (List<EmployeeAttendanceState>, AttendanceStatus) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(AttendanceStatus.FULL) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bulk Mark Attendance") },
        text = {
            Column {
                Text("Mark ${unmarkedEmployees.size} unmarked employee(s) as:")
                Spacer(modifier = Modifier.height(16.dp))
                AttendanceStatusSelector(
                    selectedStatus = selectedStatus,
                    onStatusSelected = { selectedStatus = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onBulkMark(unmarkedEmployees, selectedStatus) },
                enabled = unmarkedEmployees.isNotEmpty()
            ) {
                Text("Mark All")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
