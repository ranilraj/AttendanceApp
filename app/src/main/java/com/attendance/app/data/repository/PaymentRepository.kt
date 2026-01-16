package com.attendance.app.data.repository

import com.attendance.app.data.database.dao.PaymentDao
import com.attendance.app.data.database.entities.Payment
import com.attendance.app.data.database.entities.PaymentType
import kotlinx.coroutines.flow.Flow

class PaymentRepository(private val paymentDao: PaymentDao) {
    
    val allPayments: Flow<List<Payment>> = paymentDao.getAllPayments()
    
    fun getPaymentsByEmployee(employeeId: Long): Flow<List<Payment>> {
        return paymentDao.getPaymentsByEmployee(employeeId)
    }
    
    fun getAdvancesByEmployee(employeeId: Long): Flow<List<Payment>> {
        return paymentDao.getPaymentsByEmployeeAndType(employeeId, PaymentType.ADVANCE)
    }
    
    fun getSalaryPaymentsByEmployee(employeeId: Long): Flow<List<Payment>> {
        return paymentDao.getPaymentsByEmployeeAndType(employeeId, PaymentType.SALARY)
    }
    
    suspend fun getAdvancesInRange(employeeId: Long, startDate: Long, endDate: Long): List<Payment> {
        return paymentDao.getPaymentsInRange(employeeId, PaymentType.ADVANCE, startDate, endDate)
    }
    
    suspend fun getTotalAdvancesInRange(employeeId: Long, startDate: Long, endDate: Long): Double {
        return paymentDao.getTotalPaymentsInRange(employeeId, PaymentType.ADVANCE, startDate, endDate) ?: 0.0
    }
    
    suspend fun getAllPaymentsList(): List<Payment> {
        return paymentDao.getAllPaymentsList()
    }
    
    suspend fun getPaymentById(id: Long): Payment? {
        return paymentDao.getPaymentById(id)
    }
    
    suspend fun insertPayment(payment: Payment): Long {
        return paymentDao.insertPayment(payment)
    }
    
    suspend fun insertPayments(payments: List<Payment>) {
        paymentDao.insertPayments(payments)
    }
    
    suspend fun updatePayment(payment: Payment) {
        paymentDao.updatePayment(payment)
    }
    
    suspend fun deletePayment(payment: Payment) {
        paymentDao.deletePayment(payment)
    }
    
    suspend fun deleteAllPayments() {
        paymentDao.deleteAllPayments()
    }
}
