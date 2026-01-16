package com.attendance.app.data.repository

import com.attendance.app.data.database.dao.AttendanceDao
import com.attendance.app.data.database.entities.Attendance
import com.attendance.app.data.database.entities.AttendanceStatus
import kotlinx.coroutines.flow.Flow

class AttendanceRepository(private val attendanceDao: AttendanceDao) {
    
    fun getAttendanceByEmployee(employeeId: Long): Flow<List<Attendance>> {
        return attendanceDao.getAttendanceByEmployee(employeeId)
    }
    
    fun getAttendanceByDate(date: Long): Flow<List<Attendance>> {
        return attendanceDao.getAttendanceByDate(date)
    }
    
    suspend fun getAttendanceByDateList(date: Long): List<Attendance> {
        return attendanceDao.getAttendanceByDateList(date)
    }
    
    suspend fun getAttendanceInRange(employeeId: Long, startDate: Long, endDate: Long): List<Attendance> {
        return attendanceDao.getAttendanceInRange(employeeId, startDate, endDate)
    }
    
    suspend fun getAllAttendanceInRange(startDate: Long, endDate: Long): List<Attendance> {
        return attendanceDao.getAllAttendanceInRange(startDate, endDate)
    }
    
    suspend fun getAllAttendanceList(): List<Attendance> {
        return attendanceDao.getAllAttendanceList()
    }
    
    suspend fun getAttendanceForEmployeeOnDate(employeeId: Long, date: Long): Attendance? {
        return attendanceDao.getAttendanceForEmployeeOnDate(employeeId, date)
    }
    
    suspend fun countFullDays(employeeId: Long, startDate: Long, endDate: Long): Int {
        return attendanceDao.countAttendanceByStatus(employeeId, AttendanceStatus.FULL, startDate, endDate)
    }
    
    suspend fun countHalfDays(employeeId: Long, startDate: Long, endDate: Long): Int {
        return attendanceDao.countAttendanceByStatus(employeeId, AttendanceStatus.HALF, startDate, endDate)
    }
    
    fun getAttendanceCountForDate(date: Long): Flow<Int> {
        return attendanceDao.getAttendanceCountForDate(date)
    }
    
    suspend fun markAttendance(employeeId: Long, date: Long, status: AttendanceStatus) {
        val existing = attendanceDao.getAttendanceForEmployeeOnDate(employeeId, date)
        if (existing != null) {
            attendanceDao.updateAttendance(existing.copy(status = status))
        } else {
            attendanceDao.insertAttendance(Attendance(employeeId = employeeId, date = date, status = status))
        }
    }
    
    suspend fun insertAttendance(attendance: Attendance): Long {
        return attendanceDao.insertAttendance(attendance)
    }
    
    suspend fun insertAttendanceList(attendanceList: List<Attendance>) {
        attendanceDao.insertAttendanceList(attendanceList)
    }
    
    suspend fun deleteAttendance(attendance: Attendance) {
        attendanceDao.deleteAttendance(attendance)
    }
    
    suspend fun deleteAttendanceForEmployeeOnDate(employeeId: Long, date: Long) {
        attendanceDao.deleteAttendanceForEmployeeOnDate(employeeId, date)
    }
    
    suspend fun deleteAllAttendance() {
        attendanceDao.deleteAllAttendance()
    }
}
