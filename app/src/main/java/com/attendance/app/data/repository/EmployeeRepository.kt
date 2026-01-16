package com.attendance.app.data.repository

import com.attendance.app.data.database.dao.EmployeeDao
import com.attendance.app.data.database.entities.Employee
import kotlinx.coroutines.flow.Flow

class EmployeeRepository(private val employeeDao: EmployeeDao) {
    
    val allActiveEmployees: Flow<List<Employee>> = employeeDao.getAllActiveEmployees()
    val allEmployees: Flow<List<Employee>> = employeeDao.getAllEmployees()
    val activeEmployeeCount: Flow<Int> = employeeDao.getActiveEmployeeCount()
    
    fun searchEmployees(query: String): Flow<List<Employee>> {
        return employeeDao.searchEmployees(query)
    }
    
    suspend fun getEmployeeById(id: Long): Employee? {
        return employeeDao.getEmployeeById(id)
    }
    
    suspend fun getAllActiveEmployeesList(): List<Employee> {
        return employeeDao.getAllActiveEmployeesList()
    }
    
    suspend fun getAllEmployeesList(): List<Employee> {
        return employeeDao.getAllEmployeesList()
    }
    
    suspend fun insertEmployee(employee: Employee): Long {
        return employeeDao.insertEmployee(employee)
    }
    
    suspend fun insertEmployees(employees: List<Employee>) {
        employeeDao.insertEmployees(employees)
    }
    
    suspend fun updateEmployee(employee: Employee) {
        employeeDao.updateEmployee(employee)
    }
    
    suspend fun deleteEmployee(employee: Employee) {
        employeeDao.deleteEmployee(employee)
    }
    
    suspend fun deactivateEmployee(id: Long) {
        employeeDao.deactivateEmployee(id)
    }
    
    suspend fun deleteAllEmployees() {
        employeeDao.deleteAllEmployees()
    }
}
