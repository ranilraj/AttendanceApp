package com.attendance.app.ui.screens

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.attendance.app.ui.components.PinInput
import kotlinx.coroutines.launch

enum class PinScreenMode {
    SETUP,
    CONFIRM,
    VERIFY
}

@Composable
fun PinScreen(
    mode: PinScreenMode,
    onPinVerified: () -> Unit,
    onPinSet: suspend (String) -> Unit,
    verifyPin: suspend (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var currentMode by remember { mutableStateOf(mode) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    
    val (title, subtitle) = when (currentMode) {
        PinScreenMode.SETUP -> "Create PIN" to "Enter a 4-digit PIN"
        PinScreenMode.CONFIRM -> "Confirm PIN" to "Re-enter your PIN"
        PinScreenMode.VERIFY -> "Enter PIN" to "Enter your PIN to unlock"
    }
    
    PinInput(
        pin = if (currentMode == PinScreenMode.CONFIRM) confirmPin else pin,
        title = title,
        subtitle = subtitle,
        error = error,
        onPinChange = { newPin ->
            error = null
            if (currentMode == PinScreenMode.CONFIRM) {
                confirmPin = newPin
            } else {
                pin = newPin
            }
        },
        onPinComplete = { completedPin ->
            scope.launch {
                when (currentMode) {
                    PinScreenMode.SETUP -> {
                        currentMode = PinScreenMode.CONFIRM
                    }
                    PinScreenMode.CONFIRM -> {
                        if (completedPin == pin) {
                            onPinSet(pin)
                            onPinVerified()
                        } else {
                            error = "PINs don't match. Try again."
                            confirmPin = ""
                            pin = ""
                            currentMode = PinScreenMode.SETUP
                        }
                    }
                    PinScreenMode.VERIFY -> {
                        if (verifyPin(completedPin)) {
                            onPinVerified()
                        } else {
                            error = "Incorrect PIN"
                            pin = ""
                        }
                    }
                }
            }
        },
        modifier = modifier
    )
}
