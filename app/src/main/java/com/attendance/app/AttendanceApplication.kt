package com.attendance.app

import android.app.Application
import com.attendance.app.data.backup.BackupManager
import com.attendance.app.data.database.AppDatabase
import com.attendance.app.data.repository.AttendanceRepository
import com.attendance.app.data.repository.EmployeeRepository
import com.attendance.app.data.repository.PaymentRepository

class AttendanceApplication : Application() {
    
    val database by lazy { AppDatabase.getDatabase(this) }
    
    val employeeRepository by lazy { EmployeeRepository(database.employeeDao()) }
    val attendanceRepository by lazy { AttendanceRepository(database.attendanceDao()) }
    val paymentRepository by lazy { PaymentRepository(database.paymentDao()) }
    
    val backupManager by lazy { 
        BackupManager(this, employeeRepository, attendanceRepository, paymentRepository) 
    }
}
