package com.store.pos

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

// Lives in process memory: a fresh app start always begins locked when a PIN is set.
object LockState {
    var unlocked by mutableStateOf(false)
    private var initialized = false

    fun init(context: Context) {
        if (!initialized) {
            initialized = true
            unlocked = !PinStore(context).hasPin()
        }
    }
}

@Composable
fun PinField(value: String, label: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter { c -> c.isDigit() }.take(8)) },
        label = { Text(label) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun LockScreen(onUnlock: () -> Unit) {
    val context = LocalContext.current
    val pins = remember { PinStore(context) }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    fun tryUnlock() {
        if (pins.checkPin(pin)) {
            pin = ""
            error = ""
            onUnlock()
        } else {
            pin = ""
            error = "Wrong PIN"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Hardware POS", style = MaterialTheme.typography.headlineMedium)
        Text("Enter your PIN to continue")
        PinField(value = pin, label = "PIN", onChange = { pin = it })
        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error)
        }
        Button(onClick = { tryUnlock() }, modifier = Modifier.fillMaxWidth()) {
            Text("Unlock")
        }
    }
}
