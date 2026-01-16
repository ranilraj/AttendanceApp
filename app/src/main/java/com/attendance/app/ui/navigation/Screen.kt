package com.attendance.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Pin : Screen("pin", "PIN")
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object Employees : Screen("employees", "Employees", Icons.Default.People)
    object AddEmployee : Screen("add_employee", "Add Employee")
    object EditEmployee : Screen("edit_employee/{employeeId}", "Edit Employee") {
        fun createRoute(employeeId: Long) = "edit_employee/$employeeId"
    }
    object Attendance : Screen("attendance", "Attendance", Icons.Default.CalendarMonth)
    object MarkAttendance : Screen("mark_attendance/{date}", "Mark Attendance") {
        fun createRoute(date: Long) = "mark_attendance/$date"
    }
    object EmployeeAttendance : Screen("employee_attendance/{employeeId}", "Employee Attendance") {
        fun createRoute(employeeId: Long) = "employee_attendance/$employeeId"
    }
    object Salary : Screen("salary", "Salary", Icons.Default.AttachMoney)
    object EmployeeSalary : Screen("employee_salary/{employeeId}", "Employee Salary") {
        fun createRoute(employeeId: Long) = "employee_salary/$employeeId"
    }
    object Payments : Screen("payments/{employeeId}", "Payments") {
        fun createRoute(employeeId: Long) = "payments/$employeeId"
    }
    object AddPayment : Screen("add_payment/{employeeId}", "Add Payment") {
        fun createRoute(employeeId: Long) = "add_payment/$employeeId"
    }
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object Backup : Screen("backup", "Backup & Restore")
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Employees,
    Screen.Attendance,
    Screen.Salary,
    Screen.Settings
)
