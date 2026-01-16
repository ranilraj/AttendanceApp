package com.attendance.app.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phone: String,
    val dailyRate: Double,
    val halfDayRate: Double,
    val joiningDate: Long, // Timestamp in millis
    val photoUri: String? = null,
    val isActive: Boolean = true
)
