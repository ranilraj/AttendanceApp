package com.attendance.app.viewmodel

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.security.MessageDigest

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsViewModel(private val context: Context) : ViewModel() {
    
    companion object {
        private val PIN_HASH_KEY = stringPreferencesKey("pin_hash")
        private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
    }
    
    private val _pinSetupState = MutableStateFlow<PinSetupState>(PinSetupState.Loading)
    val pinSetupState: StateFlow<PinSetupState> = _pinSetupState.asStateFlow()
    
    val darkMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[DARK_MODE_KEY] ?: false
    }
    
    init {
        viewModelScope.launch {
            context.dataStore.data.collect { preferences ->
                val hasPin = preferences[PIN_HASH_KEY] != null
                _pinSetupState.value = if (hasPin) PinSetupState.HasPin else PinSetupState.NoPin
            }
        }
    }
    
    fun isPinSet(): Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PIN_HASH_KEY] != null
    }
    
    suspend fun verifyPin(pin: String): Boolean {
        val storedHash = context.dataStore.data.first()[PIN_HASH_KEY]
        return storedHash == hashPin(pin)
    }
    
    suspend fun setPin(pin: String) {
        context.dataStore.edit { preferences ->
            preferences[PIN_HASH_KEY] = hashPin(pin)
        }
    }
    
    suspend fun changePin(oldPin: String, newPin: String): Boolean {
        if (!verifyPin(oldPin)) return false
        setPin(newPin)
        return true
    }
    
    fun toggleDarkMode() {
        viewModelScope.launch {
            context.dataStore.edit { preferences ->
                val current = preferences[DARK_MODE_KEY] ?: false
                preferences[DARK_MODE_KEY] = !current
            }
        }
    }
    
    private fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

sealed class PinSetupState {
    object Loading : PinSetupState()
    object NoPin : PinSetupState()
    object HasPin : PinSetupState()
}
