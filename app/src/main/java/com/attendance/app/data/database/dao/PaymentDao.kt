package com.attendance.app.data.database.dao

import androidx.room.*
import com.attendance.app.data.database.entities.Payment
import com.attendance.app.data.database.entities.PaymentType
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    
    @Query("SELECT * FROM payments WHERE employeeId = :employeeId ORDER BY date DESC")
    fun getPaymentsByEmployee(employeeId: Long): Flow<List<Payment>>
    
    @Query("SELECT * FROM payments WHERE employeeId = :employeeId AND type = :type ORDER BY date DESC")
    fun getPaymentsByEmployeeAndType(employeeId: Long, type: PaymentType): Flow<List<Payment>>
    
    @Query("SELECT * FROM payments WHERE employeeId = :employeeId AND type = :type AND date BETWEEN :startDate AND :endDate")
    suspend fun getPaymentsInRange(employeeId: Long, type: PaymentType, startDate: Long, endDate: Long): List<Payment>
    
    @Query("SELECT SUM(amount) FROM payments WHERE employeeId = :employeeId AND type = :type AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalPaymentsInRange(employeeId: Long, type: PaymentType, startDate: Long, endDate: Long): Double?
    
    @Query("SELECT * FROM payments ORDER BY date DESC")
    fun getAllPayments(): Flow<List<Payment>>
    
    @Query("SELECT * FROM payments ORDER BY date DESC")
    suspend fun getAllPaymentsList(): List<Payment>
    
    @Query("SELECT * FROM payments WHERE id = :id")
    suspend fun getPaymentById(id: Long): Payment?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(payments: List<Payment>)
    
    @Update
    suspend fun updatePayment(payment: Payment)
    
    @Delete
    suspend fun deletePayment(payment: Payment)
    
    @Query("DELETE FROM payments")
    suspend fun deleteAllPayments()
}
