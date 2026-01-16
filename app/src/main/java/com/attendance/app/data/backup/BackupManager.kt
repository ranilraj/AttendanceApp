package com.attendance.app.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.attendance.app.data.repository.AttendanceRepository
import com.attendance.app.data.repository.EmployeeRepository
import com.attendance.app.data.repository.PaymentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*

class BackupManager(
    private val context: Context,
    private val employeeRepository: EmployeeRepository,
    private val attendanceRepository: AttendanceRepository,
    private val paymentRepository: PaymentRepository
) {
    private val json = Json { 
        prettyPrint = true
        ignoreUnknownKeys = true
    }
    
    suspend fun createBackup(): File = withContext(Dispatchers.IO) {
        val employees = employeeRepository.getAllEmployeesList()
        val attendance = attendanceRepository.getAllAttendanceList()
        val payments = paymentRepository.getAllPaymentsList()
        
        val backupData = BackupData(
            employees = employees,
            attendance = attendance,
            payments = payments,
            exportDate = System.currentTimeMillis()
        )
        
        val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val fileName = "attendance_backup_${dateFormat.format(Date())}.json"
        
        val backupFile = File(context.cacheDir, fileName)
        backupFile.writeText(json.encodeToString(BackupData.serializer(), backupData))
        
        backupFile
    }
    
    fun getShareIntent(file: File): Intent {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
        
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
    
    suspend fun importBackup(inputStream: InputStream, replaceExisting: Boolean): Result<Int> = 
        withContext(Dispatchers.IO) {
            try {
                val jsonString = inputStream.bufferedReader().use { it.readText() }
                val backupData = json.decodeFromString(BackupData.serializer(), jsonString)
                
                if (replaceExisting) {
                    // Clear existing data
                    paymentRepository.deleteAllPayments()
                    attendanceRepository.deleteAllAttendance()
                    employeeRepository.deleteAllEmployees()
                }
                
                // Import employees first (due to foreign keys)
                employeeRepository.insertEmployees(backupData.employees)
                
                // Import attendance
                attendanceRepository.insertAttendanceList(backupData.attendance)
                
                // Import payments
                paymentRepository.insertPayments(backupData.payments)
                
                val totalRecords = backupData.employees.size + 
                    backupData.attendance.size + 
                    backupData.payments.size
                    
                Result.success(totalRecords)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
