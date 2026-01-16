package com.attendance.app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendance.app.data.backup.BackupManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed class BackupState {
    object Idle : BackupState()
    object Loading : BackupState()
    data class Success(val message: String) : BackupState()
    data class Error(val message: String) : BackupState()
    data class ShareReady(val file: File) : BackupState()
}

class BackupViewModel(
    private val backupManager: BackupManager,
    private val context: Context
) : ViewModel() {
    
    private val _backupState = MutableStateFlow<BackupState>(BackupState.Idle)
    val backupState: StateFlow<BackupState> = _backupState.asStateFlow()
    
    fun createBackup() {
        viewModelScope.launch {
            _backupState.value = BackupState.Loading
            try {
                val file = backupManager.createBackup()
                _backupState.value = BackupState.ShareReady(file)
            } catch (e: Exception) {
                _backupState.value = BackupState.Error("Failed to create backup: ${e.message}")
            }
        }
    }
    
    fun shareBackup(file: File): android.content.Intent {
        return backupManager.getShareIntent(file)
    }
    
    fun importBackup(uri: Uri, replaceExisting: Boolean) {
        viewModelScope.launch {
            _backupState.value = BackupState.Loading
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    val result = backupManager.importBackup(inputStream, replaceExisting)
                    result.fold(
                        onSuccess = { count ->
                            _backupState.value = BackupState.Success("Imported $count records successfully")
                        },
                        onFailure = { e ->
                            _backupState.value = BackupState.Error("Import failed: ${e.message}")
                        }
                    )
                } else {
                    _backupState.value = BackupState.Error("Could not read file")
                }
            } catch (e: Exception) {
                _backupState.value = BackupState.Error("Import failed: ${e.message}")
            }
        }
    }
    
    fun resetState() {
        _backupState.value = BackupState.Idle
    }
}
