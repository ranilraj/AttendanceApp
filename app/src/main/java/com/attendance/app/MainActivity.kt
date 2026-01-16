package com.attendance.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.attendance.app.ui.navigation.AppNavigation
import com.attendance.app.ui.theme.AttendanceAppTheme
import com.attendance.app.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val settingsViewModel = SettingsViewModel(this)
        
        setContent {
            val darkMode by settingsViewModel.darkMode.collectAsState(initial = false)
            
            AttendanceAppTheme(darkTheme = darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        settingsViewModel = settingsViewModel,
                        darkMode = darkMode
                    )
                }
            }
        }
    }
}
