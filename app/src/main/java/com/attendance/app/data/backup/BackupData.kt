package com.attendance.app.data.backup

import com.attendance.app.data.database.entities.Attendance
import com.attendance.app.data.database.entities.Employee
import com.attendance.app.data.database.entities.Payment
import kotlinx.serialization.Serializable

@Serializable
data class BackupData(
    val version: Int = 1,
    val exportDate: Long = System.currentTimeMillis(),
    val employees: List<Employee> = emptyList(),
    val attendance: List<Attendance> = emptyList(),
    val payments: List<Payment> = emptyList()
)
