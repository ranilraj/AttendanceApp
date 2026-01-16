package com.attendance.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendance.app.data.database.entities.Employee
import com.attendance.app.data.database.entities.Payment
import com.attendance.app.data.database.entities.PaymentType
import com.attendance.app.data.repository.AttendanceRepository
import com.attendance.app.data.repository.EmployeeRepository
import com.attendance.app.data.repository.PaymentRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

data class SalaryDetails(
    val employee: Employee,
    val fullDays: Int,
    val halfDays: Int,
    val grossSalary: Double,
    val advancesPaid: Double,
    val netSalary: Double,
    val startDate: Long,
    val endDate: Long
)

class SalaryViewModel(
    private val employeeRepository: EmployeeRepository,
    private val attendanceRepository: AttendanceRepository,
    private val paymentRepository: PaymentRepository
) : ViewModel() {
    
    private val _salaryDetails = MutableStateFlow<List<SalaryDetails>>(emptyList())
    val salaryDetails: StateFlow<List<SalaryDetails>> = _salaryDetails.asStateFlow()
    
    private val _selectedEmployeeSalary = MutableStateFlow<SalaryDetails?>(null)
    val selectedEmployeeSalary: StateFlow<SalaryDetails?> = _selectedEmployeeSalary.asStateFlow()
    
    private val _payments = MutableStateFlow<List<Payment>>(emptyList())
    val payments: StateFlow<List<Payment>> = _payments.asStateFlow()
    
    fun calculateMonthlySalaries(year: Int, month: Int) {
        viewModelScope.launch {
            val (startDate, endDate) = getMonthRange(year, month)
            val employees = employeeRepository.getAllActiveEmployeesList()
            
            _salaryDetails.value = employees.map { employee ->
                calculateSalaryForEmployee(employee, startDate, endDate)
            }
        }
    }
    
    fun calculateSalaryForEmployee(employeeId: Long, startDate: Long, endDate: Long) {
        viewModelScope.launch {
            val employee = employeeRepository.getEmployeeById(employeeId)
            if (employee != null) {
                _selectedEmployeeSalary.value = calculateSalaryForEmployee(employee, startDate, endDate)
            }
        }
    }
    
    private suspend fun calculateSalaryForEmployee(
        employee: Employee,
        startDate: Long,
        endDate: Long
    ): SalaryDetails {
        val fullDays = attendanceRepository.countFullDays(employee.id, startDate, endDate)
        val halfDays = attendanceRepository.countHalfDays(employee.id, startDate, endDate)
        
        // Using configurable half-day rate
        val grossSalary = (fullDays * employee.dailyRate) + (halfDays * employee.halfDayRate)
        val advancesPaid = paymentRepository.getTotalAdvancesInRange(employee.id, startDate, endDate)
        val netSalary = grossSalary - advancesPaid
        
        return SalaryDetails(
            employee = employee,
            fullDays = fullDays,
            halfDays = halfDays,
            grossSalary = grossSalary,
            advancesPaid = advancesPaid,
            netSalary = netSalary,
            startDate = startDate,
            endDate = endDate
        )
    }
    
    fun loadPaymentsForEmployee(employeeId: Long) {
        viewModelScope.launch {
            paymentRepository.getPaymentsByEmployee(employeeId).collect {
                _payments.value = it
            }
        }
    }
    
    fun addAdvancePayment(employeeId: Long, amount: Double, date: Long, notes: String) {
        viewModelScope.launch {
            paymentRepository.insertPayment(
                Payment(
                    employeeId = employeeId,
                    amount = amount,
                    date = date,
                    type = PaymentType.ADVANCE,
                    notes = notes
                )
            )
        }
    }
    
    fun markSalaryPaid(employeeId: Long, amount: Double, date: Long, notes: String) {
        viewModelScope.launch {
            paymentRepository.insertPayment(
                Payment(
                    employeeId = employeeId,
                    amount = amount,
                    date = date,
                    type = PaymentType.SALARY,
                    notes = notes
                )
            )
        }
    }
    
    fun deletePayment(payment: Payment) {
        viewModelScope.launch {
            paymentRepository.deletePayment(payment)
        }
    }
    
    private fun getMonthRange(year: Int, month: Int): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, 1, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startDate = calendar.timeInMillis
        
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endDate = calendar.timeInMillis
        
        return Pair(startDate, endDate)
    }
    
    fun getCurrentMonthRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        return getMonthRange(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH))
    }
}
