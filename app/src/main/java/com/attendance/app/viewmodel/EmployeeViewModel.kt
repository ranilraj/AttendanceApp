package com.attendance.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendance.app.data.database.entities.Employee
import com.attendance.app.data.repository.EmployeeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EmployeeViewModel(private val repository: EmployeeRepository) : ViewModel() {
    
    val allEmployees: StateFlow<List<Employee>> = repository.allActiveEmployees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val employeeCount: StateFlow<Int> = repository.activeEmployeeCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    val filteredEmployees: StateFlow<List<Employee>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) repository.allActiveEmployees
            else repository.searchEmployees(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    private val _selectedEmployee = MutableStateFlow<Employee?>(null)
    val selectedEmployee: StateFlow<Employee?> = _selectedEmployee.asStateFlow()
    
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    fun loadEmployee(id: Long) {
        viewModelScope.launch {
            _selectedEmployee.value = repository.getEmployeeById(id)
        }
    }
    
    fun addEmployee(
        name: String,
        phone: String,
        dailyRate: Double,
        halfDayRate: Double,
        joiningDate: Long
    ) {
        viewModelScope.launch {
            repository.insertEmployee(
                Employee(
                    name = name,
                    phone = phone,
                    dailyRate = dailyRate,
                    halfDayRate = halfDayRate,
                    joiningDate = joiningDate
                )
            )
        }
    }
    
    fun updateEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.updateEmployee(employee)
        }
    }
    
    fun deleteEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.deactivateEmployee(employee.id)
        }
    }
    
    suspend fun getEmployeeById(id: Long): Employee? {
        return repository.getEmployeeById(id)
    }
}
