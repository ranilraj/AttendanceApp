package com.attendance.app.data.database.dao

import androidx.room.*
import com.attendance.app.data.database.entities.Employee
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {
    
    @Query("SELECT * FROM employees WHERE isActive = 1 ORDER BY name ASC")
    fun getAllActiveEmployees(): Flow<List<Employee>>
    
    @Query("SELECT * FROM employees ORDER BY name ASC")
    fun getAllEmployees(): Flow<List<Employee>>
    
    @Query("SELECT * FROM employees WHERE isActive = 1 ORDER BY name ASC")
    suspend fun getAllActiveEmployeesList(): List<Employee>
    
    @Query("SELECT * FROM employees ORDER BY name ASC")
    suspend fun getAllEmployeesList(): List<Employee>
    
    @Query("SELECT * FROM employees WHERE id = :id")
    suspend fun getEmployeeById(id: Long): Employee?
    
    @Query("SELECT * FROM employees WHERE isActive = 1 AND name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchEmployees(query: String): Flow<List<Employee>>
    
    @Query("SELECT COUNT(*) FROM employees WHERE isActive = 1")
    fun getActiveEmployeeCount(): Flow<Int>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: Employee): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployees(employees: List<Employee>)
    
    @Update
    suspend fun updateEmployee(employee: Employee)
    
    @Delete
    suspend fun deleteEmployee(employee: Employee)
    
    @Query("UPDATE employees SET isActive = 0 WHERE id = :id")
    suspend fun deactivateEmployee(id: Long)
    
    @Query("DELETE FROM employees")
    suspend fun deleteAllEmployees()
}
