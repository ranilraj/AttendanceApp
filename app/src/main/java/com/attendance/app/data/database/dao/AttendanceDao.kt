package com.attendance.app.data.database.dao

import androidx.room.*
import com.attendance.app.data.database.entities.Attendance
import com.attendance.app.data.database.entities.AttendanceStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    
    @Query("SELECT * FROM attendance WHERE employeeId = :employeeId ORDER BY date DESC")
    fun getAttendanceByEmployee(employeeId: Long): Flow<List<Attendance>>
    
    @Query("SELECT * FROM attendance WHERE date = :date ORDER BY employeeId")
    fun getAttendanceByDate(date: Long): Flow<List<Attendance>>
    
    @Query("SELECT * FROM attendance WHERE date = :date")
    suspend fun getAttendanceByDateList(date: Long): List<Attendance>
    
    @Query("SELECT * FROM attendance WHERE employeeId = :employeeId AND date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    suspend fun getAttendanceInRange(employeeId: Long, startDate: Long, endDate: Long): List<Attendance>
    
    @Query("SELECT * FROM attendance WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    suspend fun getAllAttendanceInRange(startDate: Long, endDate: Long): List<Attendance>
    
    @Query("SELECT * FROM attendance ORDER BY date DESC")
    suspend fun getAllAttendanceList(): List<Attendance>
    
    @Query("SELECT * FROM attendance WHERE employeeId = :employeeId AND date = :date LIMIT 1")
    suspend fun getAttendanceForEmployeeOnDate(employeeId: Long, date: Long): Attendance?
    
    @Query("SELECT COUNT(*) FROM attendance WHERE employeeId = :employeeId AND status = :status AND date BETWEEN :startDate AND :endDate")
    suspend fun countAttendanceByStatus(employeeId: Long, status: AttendanceStatus, startDate: Long, endDate: Long): Int
    
    @Query("SELECT COUNT(*) FROM attendance WHERE date = :date")
    fun getAttendanceCountForDate(date: Long): Flow<Int>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceList(attendanceList: List<Attendance>)
    
    @Update
    suspend fun updateAttendance(attendance: Attendance)
    
    @Delete
    suspend fun deleteAttendance(attendance: Attendance)
    
    @Query("DELETE FROM attendance WHERE employeeId = :employeeId AND date = :date")
    suspend fun deleteAttendanceForEmployeeOnDate(employeeId: Long, date: Long)
    
    @Query("DELETE FROM attendance")
    suspend fun deleteAllAttendance()
}
