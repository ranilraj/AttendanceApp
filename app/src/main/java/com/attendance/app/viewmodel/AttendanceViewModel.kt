package com.attendance.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendance.app.data.database.entities.Attendance
import com.attendance.app.data.database.entities.AttendanceStatus
import com.attendance.app.data.database.entities.Employee
import com.attendance.app.data.repository.AttendanceRepository
import com.attendance.app.data.repository.EmployeeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

data class EmployeeAttendanceState(
    val employee: Employee,
    val attendance: AttendanceStatus?
)

class AttendanceViewModel(
    private val attendanceRepository: AttendanceRepository,
    private val employeeRepository: EmployeeRepository
) : ViewModel() {
    
    private val _selectedDate = MutableStateFlow(getStartOfDay(System.currentTimeMillis()))
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()
    
    private val _attendanceForDate = MutableStateFlow<List<EmployeeAttendanceState>>(emptyList())
    val attendanceForDate: StateFlow<List<EmployeeAttendanceState>> = _attendanceForDate.asStateFlow()
    
    private val _monthlyAttendance = MutableStateFlow<Map<Long, List<Attendance>>>(emptyMap())
    val monthlyAttendance: StateFlow<Map<Long, List<Attendance>>> = _monthlyAttendance.asStateFlow()
    
    val todayAttendanceCount: StateFlow<Int> = attendanceRepository
        .getAttendanceCountForDate(getStartOfDay(System.currentTimeMillis()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    
    fun setSelectedDate(date: Long) {
        _selectedDate.value = getStartOfDay(date)
        loadAttendanceForDate()
    }
    
    fun loadAttendanceForDate() {
        viewModelScope.launch {
            val date = _selectedDate.value
            val employees = employeeRepository.getAllActiveEmployeesList()
            val attendance = attendanceRepository.getAttendanceByDateList(date)
            
            _attendanceForDate.value = employees.map { employee ->
                val status = attendance.find { it.employeeId == employee.id }?.status
                EmployeeAttendanceState(employee, status)
            }
        }
    }
    
    fun markAttendance(employeeId: Long, status: AttendanceStatus) {
        viewModelScope.launch {
            attendanceRepository.markAttendance(employeeId, _selectedDate.value, status)
            loadAttendanceForDate()
        }
    }
    
    fun markBulkAttendance(employeeIds: List<Long>, status: AttendanceStatus) {
        viewModelScope.launch {
            employeeIds.forEach { employeeId ->
                attendanceRepository.markAttendance(employeeId, _selectedDate.value, status)
            }
            loadAttendanceForDate()
        }
    }
    
    fun removeAttendance(employeeId: Long) {
        viewModelScope.launch {
            attendanceRepository.deleteAttendanceForEmployeeOnDate(employeeId, _selectedDate.value)
            loadAttendanceForDate()
        }
    }
    
    fun loadMonthlyAttendance(year: Int, month: Int) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            calendar.set(year, month, 1, 0, 0, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startDate = calendar.timeInMillis
            
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val endDate = calendar.timeInMillis
            
            val attendance = attendanceRepository.getAllAttendanceInRange(startDate, endDate)
            _monthlyAttendance.value = attendance.groupBy { it.date }
        }
    }
    
    suspend fun getAttendanceSummary(employeeId: Long, startDate: Long, endDate: Long): AttendanceSummary {
        val fullDays = attendanceRepository.countFullDays(employeeId, startDate, endDate)
        val halfDays = attendanceRepository.countHalfDays(employeeId, startDate, endDate)
        return AttendanceSummary(fullDays, halfDays)
    }
    
    private fun getStartOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}

data class AttendanceSummary(
    val fullDays: Int,
    val halfDays: Int
) {
    val totalDays: Double get() = fullDays + (halfDays * 0.5)
}
