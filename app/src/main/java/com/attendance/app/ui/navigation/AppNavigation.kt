package com.attendance.app.ui.navigation

import android.content.Intent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.attendance.app.AttendanceApplication
import com.attendance.app.ui.screens.*
import com.attendance.app.viewmodel.*
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    settingsViewModel: SettingsViewModel,
    darkMode: Boolean
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val application = context.applicationContext as AttendanceApplication
    
    // ViewModels
    val employeeViewModel = remember { EmployeeViewModel(application.employeeRepository) }
    val attendanceViewModel = remember { AttendanceViewModel(application.attendanceRepository, application.employeeRepository) }
    val salaryViewModel = remember { SalaryViewModel(application.employeeRepository, application.attendanceRepository, application.paymentRepository) }
    val backupViewModel = remember { BackupViewModel(application.backupManager, context) }
    
    val pinSetupState by settingsViewModel.pinSetupState.collectAsState()
    var isAuthenticated by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    // Determine start destination
    val startDestination = remember(pinSetupState) {
        when (pinSetupState) {
            is PinSetupState.Loading -> Screen.Pin.route
            is PinSetupState.NoPin -> Screen.Pin.route
            is PinSetupState.HasPin -> Screen.Pin.route
        }
    }
    
    // Show bottom nav only when authenticated and on main screens
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomNav = isAuthenticated && currentRoute in bottomNavItems.map { it.route }
    
    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            // PIN Screen
            composable(Screen.Pin.route) {
                val mode = when (pinSetupState) {
                    is PinSetupState.NoPin -> PinScreenMode.SETUP
                    is PinSetupState.HasPin -> PinScreenMode.VERIFY
                    else -> PinScreenMode.VERIFY
                }
                
                PinScreen(
                    mode = mode,
                    onPinVerified = {
                        isAuthenticated = true
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Pin.route) { inclusive = true }
                        }
                    },
                    onPinSet = { pin -> settingsViewModel.setPin(pin) },
                    verifyPin = { pin -> settingsViewModel.verifyPin(pin) }
                )
            }
            
            // Dashboard
            composable(Screen.Dashboard.route) {
                val employeeCount by employeeViewModel.employeeCount.collectAsState()
                val todayCount by attendanceViewModel.todayAttendanceCount.collectAsState()
                
                DashboardScreen(
                    employeeCount = employeeCount,
                    todayAttendanceCount = todayCount,
                    onMarkAttendance = { navController.navigate(Screen.Attendance.route) },
                    onViewEmployees = { navController.navigate(Screen.Employees.route) },
                    onViewSalary = { navController.navigate(Screen.Salary.route) },
                    onViewBackup = { navController.navigate(Screen.Backup.route) }
                )
            }
            
            // Employees
            composable(Screen.Employees.route) {
                val employees by employeeViewModel.filteredEmployees.collectAsState()
                val searchQuery by employeeViewModel.searchQuery.collectAsState()
                
                EmployeesScreen(
                    employees = employees,
                    searchQuery = searchQuery,
                    onSearchChange = { employeeViewModel.setSearchQuery(it) },
                    onAddEmployee = { navController.navigate(Screen.AddEmployee.route) },
                    onEmployeeClick = { employee ->
                        navController.navigate(Screen.EditEmployee.createRoute(employee.id))
                    },
                    onDeleteEmployee = { employeeViewModel.deleteEmployee(it) }
                )
            }
            
            // Add Employee
            composable(Screen.AddEmployee.route) {
                AddEditEmployeeScreen(
                    employee = null,
                    onSave = { name, phone, dailyRate, halfDayRate, joiningDate ->
                        employeeViewModel.addEmployee(name, phone, dailyRate, halfDayRate, joiningDate)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            
            // Edit Employee
            composable(
                route = Screen.EditEmployee.route,
                arguments = listOf(navArgument("employeeId") { type = NavType.LongType })
            ) { backStackEntry ->
                val employeeId = backStackEntry.arguments?.getLong("employeeId") ?: 0L
                var employee by remember { mutableStateOf<com.attendance.app.data.database.entities.Employee?>(null) }
                
                LaunchedEffect(employeeId) {
                    employee = employeeViewModel.getEmployeeById(employeeId)
                }
                
                if (employee != null) {
                    AddEditEmployeeScreen(
                        employee = employee,
                        onSave = { name, phone, dailyRate, halfDayRate, joiningDate ->
                            employee?.let {
                                employeeViewModel.updateEmployee(
                                    it.copy(
                                        name = name,
                                        phone = phone,
                                        dailyRate = dailyRate,
                                        halfDayRate = halfDayRate,
                                        joiningDate = joiningDate
                                    )
                                )
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            
            // Attendance
            composable(Screen.Attendance.route) {
                val selectedDate by attendanceViewModel.selectedDate.collectAsState()
                val attendanceList by attendanceViewModel.attendanceForDate.collectAsState()
                
                LaunchedEffect(Unit) {
                    attendanceViewModel.loadAttendanceForDate()
                }
                
                AttendanceScreen(
                    selectedDate = selectedDate,
                    attendanceList = attendanceList,
                    onDateChange = { attendanceViewModel.setSelectedDate(it) },
                    onMarkAttendance = { employeeId, status ->
                        attendanceViewModel.markAttendance(employeeId, status)
                    },
                    onRemoveAttendance = { attendanceViewModel.removeAttendance(it) }
                )
            }
            
            // Salary
            composable(Screen.Salary.route) {
                val calendar = remember { Calendar.getInstance() }
                var selectedMonth by remember { mutableStateOf(calendar.get(Calendar.MONTH)) }
                var selectedYear by remember { mutableStateOf(calendar.get(Calendar.YEAR)) }
                val salaryDetails by salaryViewModel.salaryDetails.collectAsState()
                
                var salaryToPay by remember { mutableStateOf<SalaryDetails?>(null) }
                
                LaunchedEffect(selectedMonth, selectedYear) {
                    salaryViewModel.calculateMonthlySalaries(selectedYear, selectedMonth)
                }
                
                SalaryScreen(
                    salaryDetails = salaryDetails,
                    selectedMonth = selectedMonth,
                    selectedYear = selectedYear,
                    onMonthChange = { month, year ->
                        selectedMonth = month
                        selectedYear = year
                    },
                    onEmployeeClick = { employeeId ->
                        navController.navigate(Screen.Payments.createRoute(employeeId))
                    },
                    onAddPayment = { employeeId ->
                        navController.navigate(Screen.AddPayment.createRoute(employeeId))
                    },
                    onMarkPaid = { details ->
                        salaryToPay = details
                    }
                )
                
                // Pay salary dialog
                if (salaryToPay != null) {
                    AlertDialog(
                        onDismissRequest = { salaryToPay = null },
                        title = { Text("Confirm Payment") },
                        text = {
                            Text("Mark ₹${String.format("%.2f", salaryToPay?.netSalary)} as paid to ${salaryToPay?.employee?.name}?")
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                salaryToPay?.let { details ->
                                    salaryViewModel.markSalaryPaid(
                                        details.employee.id,
                                        details.netSalary,
                                        System.currentTimeMillis(),
                                        "Salary for ${selectedMonth + 1}/$selectedYear"
                                    )
                                    salaryViewModel.calculateMonthlySalaries(selectedYear, selectedMonth)
                                }
                                salaryToPay = null
                            }) {
                                Text("Confirm")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { salaryToPay = null }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
            
            // Add Payment
            composable(
                route = Screen.AddPayment.route,
                arguments = listOf(navArgument("employeeId") { type = NavType.LongType })
            ) { backStackEntry ->
                val employeeId = backStackEntry.arguments?.getLong("employeeId") ?: 0L
                var employee by remember { mutableStateOf<com.attendance.app.data.database.entities.Employee?>(null) }
                
                LaunchedEffect(employeeId) {
                    employee = employeeViewModel.getEmployeeById(employeeId)
                }
                
                AddPaymentScreen(
                    employee = employee,
                    onSave = { amount, date, notes ->
                        salaryViewModel.addAdvancePayment(employeeId, amount, date, notes)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            
            // Settings
            composable(Screen.Settings.route) {
                SettingsScreen(
                    isDarkMode = darkMode,
                    onToggleDarkMode = { settingsViewModel.toggleDarkMode() },
                    onBackupClick = { navController.navigate(Screen.Backup.route) },
                    onChangePinClick = { /* TODO: Implement PIN change flow */ }
                )
            }
            
            // Backup
            composable(Screen.Backup.route) {
                val backupState by backupViewModel.backupState.collectAsState()
                
                BackupScreen(
                    backupState = backupState,
                    onCreateBackup = { backupViewModel.createBackup() },
                    onShareBackup = { file ->
                        val intent = backupViewModel.shareBackup(file)
                        context.startActivity(Intent.createChooser(intent, "Share Backup"))
                    },
                    onImportBackup = { uri, replace ->
                        backupViewModel.importBackup(uri, replace)
                    },
                    onResetState = { backupViewModel.resetState() },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
